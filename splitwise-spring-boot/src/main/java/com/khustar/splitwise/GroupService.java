package com.khustar.splitwise;

import java.util.*;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.khustar.splitwise.Models.*;
import static com.khustar.splitwise.ApiException.*;

@Service
public class GroupService {
    private final LedgerRepository repo;
    private final Idempotency idem;
    private final PasswordEncoder encoder;
    public GroupService(LedgerRepository repo,Idempotency idem,PasswordEncoder encoder) {
        this.repo=repo;this.idem=idem;this.encoder=encoder;
    }
    @Transactional
    public long register(Register r) {
        if(r.password().getBytes(StandardCharsets.UTF_8).length>72) throw bad("Password exceeds BCrypt byte limit");
        return repo.jdbc.queryForObject("INSERT INTO users(name,email,password_hash) VALUES (?,?,?) RETURNING id",
            Long.class,r.name().strip(),r.email().toLowerCase(Locale.ROOT),encoder.encode(r.password()));
    }
    @Transactional
    public long create(long actor,String key,GroupRequest r) {
        repo.lockUser(actor);
        return idem.execute(actor,0,"CREATE_GROUP",key,r,()->{
            long id=repo.jdbc.queryForObject("INSERT INTO groups(name,description,created_by) VALUES (?,?,?) RETURNING id",
                Long.class,r.name(),Objects.requireNonNullElse(r.description(),""),actor);
            repo.jdbc.update("INSERT INTO group_members VALUES (?,?,'ADMIN','ACTIVE')",id,actor);
            return id;
        });
    }
    @Transactional(readOnly=true)
    public List<Map<String,Object>> list(long actor) {
        return repo.jdbc.queryForList("""
            SELECT g.* FROM groups g JOIN group_members m ON g.id=m.group_id
            WHERE m.user_id=? AND m.status='ACTIVE' AND g.status='ACTIVE' ORDER BY g.id DESC
            """,actor);
    }
    @Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Map<String,Object> get(long groupId,long actor) {
        repo.activeGroup(groupId);repo.requireMember(groupId,actor);
        Map<String,Object> out=new LinkedHashMap<>(repo.jdbc.queryForMap("SELECT * FROM groups WHERE id=?",groupId));
        out.put("members",repo.members(groupId).stream().filter(m->m.status().equals("ACTIVE")).toList());
        return out;
    }
    private void lockActive(long groupId) {
        if(!repo.lockGroup(groupId).equals("ACTIVE")) throw missing("Active group not found");
    }
    @Transactional
    public void update(long groupId,long actor,GroupRequest r) {
        lockActive(groupId);repo.requireAdmin(groupId,actor);
        repo.jdbc.update("UPDATE groups SET name=?,description=? WHERE id=?",r.name(),
            Objects.requireNonNullElse(r.description(),""),groupId);
    }
    @Transactional
    public void delete(long groupId,long actor) {
        String status=repo.lockGroup(groupId);repo.requireAdmin(groupId,actor);
        if(status.equals("DELETED")) return;
        if(!repo.balances(groupId).isEmpty()) throw conflict("Settle all pairwise debts before deleting group");
        repo.jdbc.update("UPDATE groups SET status='DELETED' WHERE id=?",groupId);
    }
    @Transactional
    public void addMember(long groupId,long actor,long userId) {
        lockActive(groupId);repo.requireAdmin(groupId,actor);
        if(repo.jdbc.queryForList("SELECT id FROM users WHERE id=?",Long.class,userId).isEmpty()) throw missing("User not found");
        // Rejoining preserves existing role and historical membership.
        repo.jdbc.update("""
            INSERT INTO group_members VALUES (?,?,'MEMBER','ACTIVE')
            ON CONFLICT(group_id,user_id) DO UPDATE SET status='ACTIVE'
            """,groupId,userId);
    }
    @Transactional
    public void removeMember(long groupId,long actor,long userId) {
        lockActive(groupId);repo.requireMember(groupId,actor);
        if(actor!=userId) repo.requireAdmin(groupId,actor);
        Member target=repo.members(groupId).stream().filter(m->m.userId()==userId).findFirst()
            .orElseThrow(()->missing("Member not found"));
        if(target.status().equals("LEFT")) return;
        if(repo.balances(groupId).stream().anyMatch(p->p.user1()==userId || p.user2()==userId))
            throw conflict("Outstanding pairwise obligations");
        if(target.role().equals("ADMIN") && repo.members(groupId).stream()
            .filter(m->m.role().equals("ADMIN") && m.status().equals("ACTIVE")).count()==1)
            throw conflict("Transfer admin role before leaving");
        repo.jdbc.update("UPDATE group_members SET status='LEFT' WHERE group_id=? AND user_id=?",groupId,userId);
    }
    @Transactional
    public void promote(long groupId,long actor,long userId) {
        lockActive(groupId);repo.requireAdmin(groupId,actor);repo.requireMember(groupId,userId);
        repo.jdbc.update("UPDATE group_members SET role='ADMIN' WHERE group_id=? AND user_id=?",groupId,userId);
    }
}
