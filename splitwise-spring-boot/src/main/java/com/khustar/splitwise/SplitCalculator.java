package com.khustar.splitwise;

import java.util.*;
import java.math.BigInteger;
import static com.khustar.splitwise.Models.*;
import static com.khustar.splitwise.ApiException.bad;
import org.springframework.stereotype.Component;

@Component
public class SplitCalculator {
    @FunctionalInterface
    interface SplitStrategy { List<Split> calculate(long total,List<Participant> participants); }
    private final Map<SplitType,SplitStrategy> strategies = Map.of(
        SplitType.EQUAL,this::equal, SplitType.EXACT,this::exact,
        SplitType.PERCENTAGE,this::percentage);

    public List<Split> calculate(ExpenseRequest request) {
        if (request==null || request.amount()<=0 || request.amount()>MAX_AMOUNT
            || request.splitType()==null || request.payers()==null || request.participants()==null
            || request.payers().isEmpty() || request.participants().isEmpty()
            || request.payers().size()>1000 || request.participants().size()>1000)
            throw bad("Invalid expense");
        Set<Long> ids=new HashSet<>();
        long paid=0;
        for(Payer p:request.payers()) {
            if(p==null || p.userId()<=0 || p.amount()<=0 || p.amount()>MAX_AMOUNT || !ids.add(p.userId()))
                throw bad("Invalid or duplicate payer");
            paid=Math.addExact(paid,p.amount());
        }
        if(paid!=request.amount()) throw bad("Payer amounts must equal total");
        ids.clear();
        for(Participant p:request.participants())
            if(p==null || p.userId()<=0 || !ids.add(p.userId())) throw bad("Invalid or duplicate participant");
        List<Participant> sorted=request.participants().stream()
            .sorted(Comparator.comparingLong(Participant::userId)).toList();
        List<Split> result=strategies.get(request.splitType()).calculate(request.amount(),sorted);
        if(result.stream().mapToLong(Split::amount).sum()!=request.amount())
            throw bad("Split amounts must equal total");
        return result;
    }
    private List<Split> equal(long total,List<Participant> ps) {
        long share=total/ps.size(), remainder=total%ps.size();
        List<Split> out=new ArrayList<>();
        for(int i=0;i<ps.size();i++) {
            Participant p=ps.get(i);
            if(p.amount()!=null || p.percentageBps()!=null) throw bad("EQUAL takes userId only");
            // Allocate leftover paise by ascending user ID, never using double.
            out.add(new Split(p.userId(),share+(i<remainder?1:0)));
        }
        return out;
    }
    private List<Split> exact(long total,List<Participant> ps) {
        List<Split> out=new ArrayList<>();
        for(Participant p:ps) {
            if(p.amount()==null || p.amount()<0 || p.amount()>MAX_AMOUNT || p.percentageBps()!=null)
                throw bad("EXACT requires amount only");
            out.add(new Split(p.userId(),p.amount()));
        }
        return out;
    }
    private record Portion(long userId,long floor,long remainder) {}
    private List<Split> percentage(long total,List<Participant> ps) {
        int sum=0;
        List<Portion> portions=new ArrayList<>();
        long assigned=0;
        for(Participant p:ps) {
            Integer bps=p.percentageBps();
            if(bps==null || bps<0 || bps>10000 || p.amount()!=null)
                throw bad("PERCENTAGE requires percentageBps only");
            sum+=bps;
            BigInteger[] qr=BigInteger.valueOf(total).multiply(BigInteger.valueOf(bps))
                .divideAndRemainder(BigInteger.valueOf(10000));
            long floor=qr[0].longValueExact();
            portions.add(new Portion(p.userId(),floor,qr[1].longValueExact()));
            assigned+=floor;
        }
        if(sum!=10000) throw bad("Percentages must total 10000 basis points");
        // Largest remainder method; user ID breaks ties deterministically.
        portions.sort(Comparator.comparingLong(Portion::remainder).reversed().thenComparingLong(Portion::userId));
        List<Split> out=new ArrayList<>();
        long left=total-assigned;
        for(int i=0;i<portions.size();i++) {
            Portion p=portions.get(i);
            out.add(new Split(p.userId(),p.floor()+(i<left?1:0)));
        }
        return out.stream().sorted(Comparator.comparingLong(Split::userId)).toList();
    }
}
