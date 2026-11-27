package com.khustar.splitwise;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import static com.khustar.splitwise.Models.*;
import static com.khustar.splitwise.ApiException.*;

@Service
public class BalanceService {
    private final LedgerRepository repo;
    private final DebtCalculator calculator;
    private final Idempotency idem;
    public BalanceService(LedgerRepository repo,DebtCalculator calculator,Idempotency idem) {
        this.repo=repo;this.calculator=calculator;this.idem=idem;
    }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public BalanceResponse get(long group,long actor) {
        repo.activeGroup(group);repo.requireMember(group,actor);
        Map<Long,Long> net=new TreeMap<>(), mine=new TreeMap<>();
        List<Member> members=repo.members(group).stream().filter(m->m.status().equals("ACTIVE")).toList();
        for(Member m:members) net.put(m.userId(),0L);
        List<Debt> actual=new ArrayList<>();
        long owes=0,receivable=0;
        for(PairwiseBalance p:repo.balances(group)) {
            net.merge(p.user1(),p.balance(),Math::addExact);
            net.merge(p.user2(),Math.negateExact(p.balance()),Math::addExact);
            if(p.balance()>0) actual.add(new Debt(p.user2(),p.user1(),p.balance()));
            else actual.add(new Debt(p.user1(),p.user2(),Math.negateExact(p.balance())));
            if(actor==p.user1()) mine.put(p.user2(),p.balance());
            else if(actor==p.user2()) mine.put(p.user1(),Math.negateExact(p.balance()));
        }
        for(long value:mine.values()) {
            if(value>0) receivable=Math.addExact(receivable,value);
            else owes=Math.addExact(owes,Math.negateExact(value));
        }
        List<MemberBalance> balances=members.stream().map(m->new MemberBalance(m.userId(),m.name(),net.get(m.userId()))).toList();
        return new BalanceResponse(group,actor,"INR",owes,receivable,Math.subtractExact(receivable,owes),
            mine,balances,actual,calculator.match(net));
    }
    @Transactional
    public long settle(long group,long actor,String key,SettlementRequest r) {
        if(!repo.lockGroup(group).equals("ACTIVE")) throw missing("Active group not found");
        repo.requireMember(group,actor);
        return idem.execute(actor,group,"SETTLEMENT",key,r,()->{
            if(r.amount()<=0 || r.amount()>MAX_AMOUNT || r.fromUserId()==r.toUserId()) throw bad("Invalid settlement");
            if(actor!=r.fromUserId()) throw forbidden("Only sender can record settlement");
            repo.requireMember(group,r.toUserId());
            long first=Math.min(r.fromUserId(),r.toUserId()), second=Math.max(r.fromUserId(),r.toUserId());
            long existing=repo.jdbc.query("""
                SELECT balance FROM pairwise_balances WHERE group_id=? AND user_id_1=? AND user_id_2=?
                """,(rs,n)->rs.getLong(1),group,first,second).stream().findFirst().orElse(0L);
            long owed=r.fromUserId()==first?Math.negateExact(existing):existing;
            if(owed<r.amount()) throw conflict("Settlement exceeds actual debt");
            long id=repo.jdbc.queryForObject("""
                INSERT INTO settlements(group_id,from_user_id,to_user_id,amount) VALUES (?,?,?,?) RETURNING id
                """,Long.class,group,r.fromUserId(),r.toUserId(),r.amount());
            // Reversing debt direction represents payment, not a new expense.
            repo.upsert(group,PairwiseDelta.fromDebt(new Debt(r.toUserId(),r.fromUserId(),r.amount())));
            return id;
        });
    }
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public List<Map<String,Object>> settlements(long group,long actor,long before,int limit) {
        repo.activeGroup(group);repo.requireMember(group,actor);
        if(before<=0 || limit<1 || limit>100) throw bad("Invalid page");
        return repo.jdbc.queryForList("SELECT * FROM settlements WHERE group_id=? AND id<? ORDER BY id DESC LIMIT ?",group,before,limit);
    }
}
