package com.khustar.splitwise;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;
import static com.khustar.splitwise.Models.*;

@SpringBootTest
@Testcontainers
class LedgerIntegrationTest {
    @Container static PostgreSQLContainer<?> postgres=new PostgreSQLContainer<>("postgres:16");
    @DynamicPropertySource static void properties(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url",postgres::getJdbcUrl);
        r.add("spring.datasource.username",postgres::getUsername);
        r.add("spring.datasource.password",postgres::getPassword);
    }
    @Autowired GroupService groups;
    @Autowired ExpenseService expenses;
    @Autowired BalanceService balances;
    @Autowired LedgerRepository repo;
    long a,b,c,g;
    @BeforeEach void setup() {
        String suffix=UUID.randomUUID().toString();
        a=groups.register(new Register("A","a"+suffix+"@example.com","password123"));
        b=groups.register(new Register("B","b"+suffix+"@example.com","password123"));
        c=groups.register(new Register("C","c"+suffix+"@example.com","password123"));
        g=groups.create(a,"group",new GroupRequest("Goa",""));
        groups.addMember(g,a,b);groups.addMember(g,a,c);
    }
    ExpenseRequest expense(long payer,long amount) {
        return new ExpenseRequest(amount,SplitType.EQUAL,"Dinner",List.of(new Payer(payer,amount)),
            List.of(new Participant(a,null,null),new Participant(b,null,null),new Participant(c,null,null)));
    }
    long balance(long first,long second) {
        return repo.balances(g).stream().filter(p->p.user1()==first && p.user2()==second)
            .mapToLong(PairwiseBalance::balance).findFirst().orElse(0);
    }
    <T> List<T> race(Callable<T> first,Callable<T> second) throws Exception {
        try(ExecutorService pool=Executors.newFixedThreadPool(2)) {
            CountDownLatch ready=new CountDownLatch(2),start=new CountDownLatch(1);
            Callable<T> wrap1=()->{ready.countDown();start.await();return first.call();};
            Callable<T> wrap2=()->{ready.countDown();start.await();return second.call();};
            Future<T> f=pool.submit(wrap1),h=pool.submit(wrap2);
            try {
                assertTrue(ready.await(10,TimeUnit.SECONDS));
                start.countDown();
                return List.of(f.get(30,TimeUnit.SECONDS),h.get(30,TimeUnit.SECONDS));
            } finally {start.countDown();}
        }
    }
    @Test void sameKeyConcurrentRequestsOnlyApplyOnce() throws Exception {
        var ids=race(()->expenses.create(g,a,"same",expense(a,90000)),()->expenses.create(g,a,"same",expense(a,90000)));
        assertEquals(ids.get(0),ids.get(1));assertEquals(30000,balance(a,b));assertEquals(30000,balance(a,c));
        assertThrows(ApiException.class,()->expenses.create(g,a,"same",expense(a,60000)));
    }
    @Test void concurrentDistinctExpensesBothApply() throws Exception {
        race(()->expenses.create(g,a,"one",expense(a,90000)),()->expenses.create(g,b,"two",expense(b,60000)));
        assertEquals(10000,balance(a,b));assertEquals(30000,balance(a,c));assertEquals(20000,balance(b,c));
        assertEquals(10000,balances.get(g,b).netBalance());
    }
    @Test void concurrentSettlementsCannotOverpay() throws Exception {
        expenses.create(g,a,"expense",expense(a,90000));
        var results=race(()->trySettle("one"),()->trySettle("two"));
        assertEquals(1,results.stream().filter(Boolean::booleanValue).count());
        assertEquals(10000,balance(a,b));
    }
    boolean trySettle(String key) {
        try {balances.settle(g,b,key,new SettlementRequest(b,a,20000));return true;}
        catch(ApiException e) {assertEquals(409,e.status.value());return false;}
    }
    @Test void updateAndDeleteReverseOldContribution() {
        long id=expenses.create(g,a,"create",expense(a,90000));
        expenses.update(g,a,id,1,"update",expense(a,60000));
        assertEquals(20000,balance(a,b));
        assertThrows(ApiException.class,()->expenses.update(g,a,id,1,"stale",expense(a,30000)));
        expenses.delete(g,a,id,2,"delete");
        assertEquals(0,balance(a,b));assertEquals(3,expenses.history(g,a,id).size());
    }
    @Test void deletionAfterSettlementRetainsPaymentHistory() {
        long id=expenses.create(g,a,"create",expense(a,90000));
        balances.settle(g,b,"pay",new SettlementRequest(b,a,10000));
        expenses.delete(g,a,id,1,"delete");
        assertEquals(-10000,balance(a,b));
        assertEquals(1,balances.settlements(g,a,Long.MAX_VALUE,20).size());
    }
    @Test void formerMemberCannotAcquireDebtThroughReversal() {
        long id=expenses.create(g,a,"create",expense(a,90000));
        balances.settle(g,b,"pay",new SettlementRequest(b,a,30000));
        groups.removeMember(g,b,b);
        assertThrows(ApiException.class,()->expenses.delete(g,a,id,1,"delete"));
        assertEquals(30000,balance(a,c));
        assertEquals("ACTIVE",expenses.get(g,a,id).get("status"));
    }
    @Test void unauthorizedAndOutstandingMemberCannotLeave() {
        long outsider=groups.register(new Register("X",UUID.randomUUID()+"@example.com","password123"));
        assertThrows(ApiException.class,()->balances.get(g,outsider));
        expenses.create(g,a,"create",expense(a,90000));
        assertThrows(ApiException.class,()->groups.removeMember(g,b,b));
        assertThrows(ApiException.class,()->groups.delete(g,a));
    }
}
