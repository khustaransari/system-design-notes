package com.khustar.splitwise;

import java.util.*;
import static com.khustar.splitwise.Models.*;
import org.springframework.stereotype.Component;

@Component
public class DebtCalculator {
    public Map<Long,Long> netContributions(List<Payer> payers,List<Split> splits) {
        Map<Long,Long> net=new TreeMap<>();
        for(Payer p:payers) net.merge(p.userId(),p.amount(),Math::addExact);
        for(Split s:splits) net.merge(s.userId(),-s.amount(),Math::addExact);
        return net;
    }
    public List<Debt> calculateDebts(List<Payer> payers,List<Split> splits) {
        return match(netContributions(payers,splits));
    }
    private static class Remaining {
        final long id; long amount;
        Remaining(long id,long amount) { this.id=id; this.amount=amount; }
    }
    public List<Debt> match(Map<Long,Long> net) {
        List<Remaining> debtors=new ArrayList<>(), creditors=new ArrayList<>();
        // Stable ordering matters for reproducible debt allocation.
        new TreeMap<>(net).forEach((id,amount)->{
            if(amount<0) debtors.add(new Remaining(id,Math.negateExact(amount)));
            else if(amount>0) creditors.add(new Remaining(id,amount));
        });
        List<Debt> result=new ArrayList<>();
        int i=0,j=0;
        while(i<debtors.size() && j<creditors.size()) {
            Remaining d=debtors.get(i),c=creditors.get(j);
            long amount=Math.min(d.amount,c.amount);
            result.add(new Debt(d.id,c.id,amount));
            d.amount-=amount; c.amount-=amount;
            if(d.amount==0) i++;
            if(c.amount==0) j++;
        }
        if(i!=debtors.size() || j!=creditors.size())
            throw new IllegalStateException("Debits and credits do not balance");
        return result;
    }
}
