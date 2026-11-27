package com.khustar.splitwise;

import java.security.Principal;
import java.util.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import static com.khustar.splitwise.Models.*;

@RestController
@RequestMapping("/api/v1")
public class ApiController {
    private final LedgerRepository repo;
    private final GroupService groups;
    private final ExpenseService expenses;
    private final BalanceService balances;
    public ApiController(LedgerRepository repo,GroupService groups,ExpenseService expenses,BalanceService balances) {
        this.repo=repo;this.groups=groups;this.expenses=expenses;this.balances=balances;
    }
    private long actor(Principal p) { return repo.actor(p.getName()); }
    private ResponseEntity<Map<String,Long>> created(String key,long id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(key,id));
    }
    @PostMapping("/users") public ResponseEntity<?> register(@Valid @RequestBody Register r) {
        return created("userId",groups.register(r));
    }
    @PostMapping("/groups") public ResponseEntity<?> createGroup(Principal p,@RequestHeader("Idempotency-Key") String key,@Valid @RequestBody GroupRequest r) {
        return created("groupId",groups.create(actor(p),key,r));
    }
    @GetMapping("/groups") public Object listGroups(Principal p) { return groups.list(actor(p)); }
    @GetMapping("/groups/{g}") public Object group(Principal p,@PathVariable long g) { return groups.get(g,actor(p)); }
    @PutMapping("/groups/{g}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateGroup(Principal p,@PathVariable long g,@Valid @RequestBody GroupRequest r) { groups.update(g,actor(p),r); }
    @DeleteMapping("/groups/{g}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroup(Principal p,@PathVariable long g) { groups.delete(g,actor(p)); }
    @PostMapping("/groups/{g}/members") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(Principal p,@PathVariable long g,@Valid @RequestBody MemberRequest r) { groups.addMember(g,actor(p),r.userId()); }
    @DeleteMapping("/groups/{g}/members/{u}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Principal p,@PathVariable long g,@PathVariable long u) { groups.removeMember(g,actor(p),u); }
    @PutMapping("/groups/{g}/members/{u}/admin") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void promote(Principal p,@PathVariable long g,@PathVariable long u) { groups.promote(g,actor(p),u); }
    @PostMapping("/groups/{g}/expenses") public ResponseEntity<?> addExpense(Principal p,@PathVariable long g,
        @RequestHeader("Idempotency-Key") String key,@Valid @RequestBody ExpenseRequest r) {
        return created("expenseId",expenses.create(g,actor(p),key,r));
    }
    @PutMapping("/groups/{g}/expenses/{e}") public Object updateExpense(Principal p,@PathVariable long g,@PathVariable long e,
        @RequestHeader("Idempotency-Key") String key,@RequestParam long version,@Valid @RequestBody ExpenseRequest r) {
        return Map.of("expenseId",expenses.update(g,actor(p),e,version,key,r));
    }
    @DeleteMapping("/groups/{g}/expenses/{e}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpense(Principal p,@PathVariable long g,@PathVariable long e,
        @RequestHeader("Idempotency-Key") String key,@RequestParam long version) { expenses.delete(g,actor(p),e,version,key); }
    @GetMapping("/groups/{g}/expenses/{e}") public Object expense(Principal p,@PathVariable long g,@PathVariable long e) {
        return expenses.get(g,actor(p),e);
    }
    @GetMapping("/groups/{g}/expenses") public Object expenses(Principal p,@PathVariable long g,
        @RequestParam(defaultValue="9223372036854775807") long before,@RequestParam(defaultValue="20") int limit) {
        return expenses.list(g,actor(p),before,limit);
    }
    @GetMapping("/groups/{g}/expenses/{e}/history") public Object history(Principal p,@PathVariable long g,@PathVariable long e) {
        return expenses.history(g,actor(p),e);
    }
    @GetMapping("/groups/{g}/balances") public Object balances(Principal p,@PathVariable long g) { return balances.get(g,actor(p)); }
    @PostMapping("/groups/{g}/settlements") public ResponseEntity<?> settle(Principal p,@PathVariable long g,
        @RequestHeader("Idempotency-Key") String key,@Valid @RequestBody SettlementRequest r) {
        return created("settlementId",balances.settle(g,actor(p),key,r));
    }
    @GetMapping("/groups/{g}/settlements") public Object settlements(Principal p,@PathVariable long g,
        @RequestParam(defaultValue="9223372036854775807") long before,@RequestParam(defaultValue="20") int limit) {
        return balances.settlements(g,actor(p),before,limit);
    }
}
