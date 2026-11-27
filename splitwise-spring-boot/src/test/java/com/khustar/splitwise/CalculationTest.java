package com.khustar.splitwise;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.khustar.splitwise.Models.*;

class CalculationTest {
    final SplitCalculator calculator=new SplitCalculator();
    final DebtCalculator debtCalculator=new DebtCalculator();
    ExpenseRequest equal(long amount,List<Payer> payers) {
        return new ExpenseRequest(amount,SplitType.EQUAL,"Dinner",payers,
            List.of(new Participant(1,null,null),new Participant(2,null,null),new Participant(3,null,null)));
    }
    @Test void originalExpense() {
        var r=equal(90000,List.of(new Payer(1,90000)));
        var splits=calculator.calculate(r);
        assertEquals(List.of(new Split(1,30000),new Split(2,30000),new Split(3,30000)),splits);
        assertEquals(List.of(new Debt(2,1,30000),new Debt(3,1,30000)),debtCalculator.calculateDebts(r.payers(),splits));
    }
    @Test void multiplePayersMayStillOwe() {
        var r=equal(120000,List.of(new Payer(1,90000),new Payer(2,30000)));
        assertEquals(List.of(new Debt(2,1,10000),new Debt(3,1,40000)),
            debtCalculator.calculateDebts(r.payers(),calculator.calculate(r)));
    }
    @Test void equalRoundingPreservesEveryPaisa() {
        assertEquals(List.of(new Split(1,3334),new Split(2,3333),new Split(3,3333)),
            calculator.calculate(equal(10000,List.of(new Payer(1,10000)))));
    }
    @Test void exactSplitAndPercentage() {
        var exact=new ExpenseRequest(100,SplitType.EXACT,"",List.of(new Payer(1,100)),
            List.of(new Participant(1,30L,null),new Participant(2,70L,null)));
        assertEquals(List.of(new Split(1,30),new Split(2,70)),calculator.calculate(exact));
        var percent=new ExpenseRequest(101,SplitType.PERCENTAGE,"",List.of(new Payer(1,101)),
            List.of(new Participant(2,null,5000),new Participant(1,null,5000)));
        assertEquals(List.of(new Split(1,51),new Split(2,50)),calculator.calculate(percent));
    }
    @Test void invalidTotalsAndDuplicatePayers() {
        assertThrows(ApiException.class,()->calculator.calculate(equal(100,List.of(new Payer(1,99)))));
        assertThrows(ApiException.class,()->calculator.calculate(equal(100,List.of(new Payer(1,50),new Payer(1,50)))));
        var invalid=new ExpenseRequest(100,SplitType.PERCENTAGE,"",List.of(new Payer(1,100)),
            List.of(new Participant(1,null,9999)));
        assertThrows(ApiException.class,()->calculator.calculate(invalid));
    }
    @Test void canonicalDirection() {
        assertEquals(new PairwiseDelta(1,2,30000),PairwiseDelta.fromDebt(new Debt(2,1,30000)));
        assertEquals(new PairwiseDelta(1,2,-20000),PairwiseDelta.fromDebt(new Debt(1,2,20000)));
    }
    @Test void randomizedInvariant() {
        Random random=new Random(42);
        for(int t=0;t<500;t++) {
            long total=1+random.nextInt(100000);
            long first=random.nextLong(total+1);
            List<Payer> payers=new ArrayList<>();
            if(first>0) payers.add(new Payer(1,first));
            if(total-first>0) payers.add(new Payer(2,total-first));
            var r=equal(total,payers);
            var splits=calculator.calculate(r);
            var net=debtCalculator.netContributions(payers,splits);
            Map<Long,Long> rebuilt=new TreeMap<>();
            net.keySet().forEach(id->rebuilt.put(id,0L));
            for(Debt d:debtCalculator.calculateDebts(payers,splits)) {
                rebuilt.merge(d.creditorId(),d.amount(),Long::sum);
                rebuilt.merge(d.debtorId(),-d.amount(),Long::sum);
            }
            assertEquals(net,rebuilt);
            assertEquals(0,net.values().stream().mapToLong(Long::longValue).sum());
        }
    }
}
