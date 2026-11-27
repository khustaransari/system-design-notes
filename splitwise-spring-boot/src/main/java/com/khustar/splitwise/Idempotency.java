package com.khustar.splitwise;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.function.LongSupplier;
import org.springframework.stereotype.Component;
import static com.khustar.splitwise.ApiException.*;

@Component
public class Idempotency {
    private final LedgerRepository repo;
    private final ObjectMapper mapper;
    public Idempotency(LedgerRepository repo,ObjectMapper mapper) {this.repo=repo;this.mapper=mapper;}
    // Caller must hold the user lock (group creation) or group lock (other operations).
    // The receipt and the business write commit together; a lost HTTP response is safe to retry.
    public long execute(long actor,long scope,String op,String key,Object body,LongSupplier action) {
        if(key==null || key.isBlank() || key.length()>128) throw bad("Idempotency-Key must contain 1-128 characters");
        String hash;
        try { hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(mapper.writeValueAsBytes(body))); }
        catch(Exception e) { throw new IllegalStateException("Cannot hash request",e); }
        var rows=repo.jdbc.queryForList("""
            SELECT request_hash,resource_id FROM idempotency_requests
            WHERE actor_id=? AND scope_id=? AND operation=? AND request_key=?
            """,actor,scope,op,key);
        if(!rows.isEmpty()) {
            var row=rows.getFirst();
            if(!hash.equals(row.get("request_hash"))) throw conflict("Idempotency key reused for a different request");
            return ((Number)row.get("resource_id")).longValue();
        }
        long id=action.getAsLong();
        repo.jdbc.update("INSERT INTO idempotency_requests VALUES (?,?,?,?,?,?)",actor,scope,op,key,hash,id);
        return id;
    }
}
