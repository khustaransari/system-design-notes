package com.khustar.splitwise;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public final class Models {
    private Models() {}
    public static final long MAX_AMOUNT = 1_000_000_000_000L;
    public enum SplitType { EQUAL, EXACT, PERCENTAGE }
    public record Register(@NotBlank @Size(max=100) String name,
                           @NotBlank @Email @Size(max=254) String email,
                           @NotBlank @Size(min=8,max=72) String password) {}
    public record GroupRequest(@NotBlank @Size(max=100) String name,
                               @Size(max=500) String description) {}
    public record MemberRequest(@Positive long userId) {}
    public record Payer(@Positive long userId, @Positive @Max(MAX_AMOUNT) long amount) {}
    // EXACT uses amount; PERCENTAGE uses basis points (10000 = 100%).
    public record Participant(@Positive long userId,
                              @PositiveOrZero @Max(MAX_AMOUNT) Long amount,
                              @PositiveOrZero @Max(10000) Integer percentageBps) {}
    public record ExpenseRequest(@Positive @Max(MAX_AMOUNT) long amount,
                                 @NotNull SplitType splitType,
                                 @Size(max=500) String description,
                                 @NotEmpty @Size(max=1000) List<@NotNull @Valid Payer> payers,
                                 @NotEmpty @Size(max=1000) List<@NotNull @Valid Participant> participants) {}
    public record SettlementRequest(@Positive long fromUserId,
                                    @Positive long toUserId,
                                    @Positive @Max(MAX_AMOUNT) long amount) {}
    public record Split(long userId,long amount) {}
    public record Debt(long debtorId,long creditorId,long amount) {}
    public record PairwiseDelta(long user1,long user2,long delta) {
        public static PairwiseDelta fromDebt(Debt debt) {
            if (debt.debtorId()==debt.creditorId() || debt.amount()<=0)
                throw new IllegalArgumentException("Invalid debt");
            long first=Math.min(debt.debtorId(),debt.creditorId());
            long second=Math.max(debt.debtorId(),debt.creditorId());
            // Always interpret the sign from the smaller user ID.
            return new PairwiseDelta(first,second,
                debt.creditorId()==first ? debt.amount() : -debt.amount());
        }
    }
    public record PairwiseBalance(long user1,long user2,long balance) {}
    public record Member(long userId,String name,String role,String status) {}
    public record MemberBalance(long userId,String name,long netBalance) {}
    public record BalanceResponse(long groupId,long userId,String currency,
                                  long totalOwes,long totalReceivable,long netBalance,
                                  java.util.Map<Long,Long> myBalances,
                                  List<MemberBalance> groupBalances,List<Debt> debts,
                                  List<Debt> simplifiedSuggestion) {}
}
