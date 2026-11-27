package com.khustar.splitwise;

import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import static com.khustar.splitwise.Models.*;
import static com.khustar.splitwise.ApiException.*;

@Service
public class ExpenseService {
    private final LedgerRepository repo;
    private final SplitCalculator splits;
    private final DebtCalculator debts;
    private final Idempotency idem;
    private final ObjectMapper mapper;
    public ExpenseService(LedgerRepository repo,SplitCalculator splits,DebtCalculator debts,Idempotency idem,ObjectMapper mapper) {
        this.repo=repo;this.splits=splits;this.debts=debts;this.idem=idem;this.mapper=mapper;
    }
    private void lock(long group,long actor) {
        if(!repo.lockGroup(group).equals("ACTIVE")) throw missing("Active group not found");
        repo.requireMember(group,actor);
    }
    private void validateMembers(long group,ExpenseRequest r) {
        Set<Long> active=new HashSet<>();
        for(Member m:repo.members(group)) if(m.status().equals("ACTIVE")) active.add(m.userId());
        for(Payer p:r.payers()) if(!active.contains(p.userId())) throw bad("Payer not an active member");
        for(Participant p:r.participants()) if(!active.contains(p.userId())) throw bad("Participant not an active member");
    }
    private void event(long group,long id,long actor,String type) {
        try {
            String snapshot=mapper.writeValueAsString(repo.expense(group,id));
            repo.jdbc.update("INSERT INTO expense_events(expense_id,actor_id,event_type,snapshot) VALUES (?,?,?,CAST(? AS jsonb))",
                id,actor,type,snapshot);
        } catch(com.fasterxml.jackson.core.JsonProcessingException e) { throw new IllegalStateException(e); }
    }
    private void validateEditor(Map<String,Object> expense,long group,long actor) {
        if(((Number)expense.get("created_by")).longValue()!=actor) repo.requireAdmin(group,actor);
    }
    private void requireVersion(Map<String,Object> expense,long version) {
        if(((Number)expense.get("version")).longValue()!=version) throw conflict("Stale expense version; fetch again");
    }
    private void noFormerMemberDebt(long group) {
        Set<Long> left=new HashSet<>();
        for(Member m:repo.members(group)) if(m.status().equals("LEFT")) left.add(m.userId());
        if(repo.balances(group).stream().anyMatch(p->left.contains(p.user1())||left.contains(p.user2())))
            throw conflict("Expense change would reopen debt for a former member; re-add member first");
    }
    @Transactional
    public long create(long group,long actor,String key,ExpenseRequest r) {
        lock(group,actor);
        return idem.execute(actor,group,"CREATE_EXPENSE",key,r,()->{
            List<Split> s=splits.calculate(r);validateMembers(group,r);
            List<Debt> d=debts.calculateDebts(r.payers(),s);
            long id=repo.jdbc.queryForObject("""
                INSERT INTO expenses(group_id,created_by,description,total_amount,split_type)
                VALUES (?,?,?,?,?) RETURNING id
                """,Long.class,group,actor,Objects.requireNonNullElse(r.description(),""),r.amount(),r.splitType().name());
            repo.applyExpense(group,id,r,s,d);
            event(group,id,actor,"CREATE");
            return id;
        });
    }
    @Transactional
    public long update(long group,long actor,long id,long version,String key,ExpenseRequest r) {
        lock(group,actor);
        return idem.execute(actor,group,"UPDATE_EXPENSE",key,List.of(id,version,r),()->{
            var old=repo.expense(group,id);validateEditor(old,group,actor);requireVersion(old,version);
            if(!old.get("status").equals("ACTIVE")) throw conflict("Expense deleted");
            List<Split> s=splits.calculate(r);validateMembers(group,r);
            List<Debt> d=debts.calculateDebts(r.payers(),s);
            // The audit snapshot retains the old breakdown after replacing the current rows.
            repo.reverseExpense(group,id);
            for(String table:List.of("expense_payers","expense_splits","expense_debt_contributions"))
                repo.jdbc.update("DELETE FROM "+table+" WHERE expense_id=?",id);
            repo.jdbc.update("UPDATE expenses SET description=?,total_amount=?,split_type=?,version=version+1 WHERE id=?",
                Objects.requireNonNullElse(r.description(),""),r.amount(),r.splitType().name(),id);
            repo.applyExpense(group,id,r,s,d);
            noFormerMemberDebt(group);
            event(group,id,actor,"UPDATE");return id;
        });
    }
    @Transactional
    public long delete(long group,long actor,long id,long version,String key) {
        lock(group,actor);
        return idem.execute(actor,group,"DELETE_EXPENSE",key,List.of(id,version),()->{
            var old=repo.expense(group,id);validateEditor(old,group,actor);requireVersion(old,version);
            if(!old.get("status").equals("ACTIVE")) throw conflict("Expense already deleted");
            repo.reverseExpense(group,id);
            repo.jdbc.update("UPDATE expenses SET status='DELETED',version=version+1 WHERE id=?",id);
            noFormerMemberDebt(group);event(group,id,actor,"DELETE");return id;
        });
    }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Map<String,Object> get(long group,long actor,long id) {
        repo.activeGroup(group);repo.requireMember(group,actor);return repo.expense(group,id);
    }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public List<Map<String,Object>> list(long group,long actor,long before,int limit) {
        repo.activeGroup(group);repo.requireMember(group,actor);
        if(before<=0 || limit<1 || limit>100) throw bad("Invalid page");
        return repo.jdbc.queryForList("SELECT * FROM expenses WHERE group_id=? AND id<? ORDER BY id DESC LIMIT ?",group,before,limit);
    }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public List<Map<String,Object>> history(long group,long actor,long id) {
        repo.activeGroup(group);repo.requireMember(group,actor);repo.expense(group,id);
        return repo.jdbc.queryForList("SELECT id,actor_id,event_type,snapshot::text AS snapshot,created_at FROM expense_events WHERE expense_id=? ORDER BY id",id);
    }
}
