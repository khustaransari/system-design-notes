package com.khustar.splitwise;

import java.util.*;
import static com.khustar.splitwise.Models.*;
import static com.khustar.splitwise.ApiException.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LedgerRepository {
    final JdbcTemplate jdbc;
    public LedgerRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    public long actor(String email) {
        return jdbc.query("SELECT id FROM users WHERE email=?", (rs,n)->rs.getLong(1),
            email.toLowerCase(Locale.ROOT)).stream().findFirst().orElseThrow(()->forbidden("Unknown user"));
    }
    public void lockUser(long actor) {
        jdbc.queryForObject("SELECT id FROM users WHERE id=? FOR UPDATE",Long.class,actor);
    }
    public String lockGroup(long groupId) {
        // Every group mutation takes this same lock, even across different application pods.
        return jdbc.query("SELECT status FROM groups WHERE id=? FOR UPDATE",(rs,n)->rs.getString(1),groupId)
            .stream().findFirst().orElseThrow(()->missing("Group not found"));
    }
    public void activeGroup(long groupId) {
        if(jdbc.queryForList("SELECT id FROM groups WHERE id=? AND status='ACTIVE'",Long.class,groupId).isEmpty())
            throw missing("Active group not found");
    }
    public List<Member> members(long groupId) {
        return jdbc.query("""
            SELECT m.user_id,u.name,m.role,m.status FROM group_members m
            JOIN users u ON u.id=m.user_id WHERE m.group_id=? ORDER BY m.user_id
            """,(rs,n)->new Member(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getString(4)),groupId);
    }
    public Member requireMember(long groupId,long actor) {
        return members(groupId).stream().filter(m->m.userId()==actor && m.status().equals("ACTIVE"))
            .findFirst().orElseThrow(()->forbidden("Active membership required"));
    }
    public void requireAdmin(long groupId,long actor) {
        if(!requireMember(groupId,actor).role().equals("ADMIN")) throw forbidden("Admin required");
    }
    public List<PairwiseBalance> balances(long groupId) {
        return jdbc.query("""
            SELECT user_id_1,user_id_2,balance FROM pairwise_balances
            WHERE group_id=? AND balance<>0 ORDER BY user_id_1,user_id_2
            """,(rs,n)->new PairwiseBalance(rs.getLong(1),rs.getLong(2),rs.getLong(3)),groupId);
    }
    public void upsert(long groupId,PairwiseDelta p) {
        // EXCLUDED.balance is the proposed delta, not the final balance.
        jdbc.update("""
            INSERT INTO pairwise_balances(group_id,user_id_1,user_id_2,balance)
            VALUES (?,?,?,?) ON CONFLICT(group_id,user_id_1,user_id_2)
            DO UPDATE SET balance=pairwise_balances.balance+EXCLUDED.balance
            """,groupId,p.user1(),p.user2(),p.delta());
    }
    public void savePayers(long expenseId,List<Payer> payers) {
        jdbc.batchUpdate("INSERT INTO expense_payers(expense_id,user_id,paid_amount) VALUES (?,?,?)",
            payers.stream().map(p->new Object[]{expenseId,p.userId(),p.amount()}).toList());
    }
    public void saveSplits(long expenseId,List<Split> splits) {
        jdbc.batchUpdate("INSERT INTO expense_splits(expense_id,user_id,owed_amount) VALUES (?,?,?)",
            splits.stream().map(s->new Object[]{expenseId,s.userId(),s.amount()}).toList());
    }
    public List<PairwiseDelta> contributions(long expenseId) {
        return jdbc.query("""
            SELECT user_id_1,user_id_2,balance_delta FROM expense_debt_contributions
            WHERE expense_id=? ORDER BY user_id_1,user_id_2
            """,(rs,n)->new PairwiseDelta(rs.getLong(1),rs.getLong(2),rs.getLong(3)),expenseId);
    }
    public void applyExpense(long groupId,long expenseId,ExpenseRequest request,List<Split> splits,List<Debt> debts) {
        savePayers(expenseId,request.payers());
        saveSplits(expenseId,splits);
        for(Debt debt:debts) {
            PairwiseDelta p=PairwiseDelta.fromDebt(debt);
            jdbc.update("INSERT INTO expense_debt_contributions VALUES (?,?,?,?)",
                expenseId,p.user1(),p.user2(),p.delta());
            upsert(groupId,p);
        }
    }
    public void reverseExpense(long groupId,long expenseId) {
        for(PairwiseDelta p:contributions(expenseId))
            upsert(groupId,new PairwiseDelta(p.user1(),p.user2(),Math.negateExact(p.delta())));
    }
    public Map<String,Object> expense(long groupId,long expenseId) {
        Map<String,Object> out=jdbc.queryForList("SELECT * FROM expenses WHERE group_id=? AND id=?",groupId,expenseId)
            .stream().findFirst().map(LinkedHashMap::new).orElseThrow(()->missing("Expense not found"));
        out.put("payers",jdbc.queryForList("SELECT user_id,paid_amount FROM expense_payers WHERE expense_id=? ORDER BY user_id",expenseId));
        out.put("splits",jdbc.queryForList("SELECT user_id,owed_amount FROM expense_splits WHERE expense_id=? ORDER BY user_id",expenseId));
        out.put("contributions",contributions(expenseId));
        return out;
    }
}
