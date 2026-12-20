package com.tanchinkiat.splitter.balance;

import com.tanchinkiat.splitter.common.NotFoundException;
import com.tanchinkiat.splitter.expense.Expense;
import com.tanchinkiat.splitter.expense.ExpenseRepository;
import com.tanchinkiat.splitter.settlement.Settlement;
import com.tanchinkiat.splitter.settlement.SettlementRepository;
import com.tanchinkiat.splitter.trip.Trip;
import com.tanchinkiat.splitter.trip.TripRepository;
import com.tanchinkiat.splitter.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BalanceService {

    private final TripRepository tripRepository;
    private final ExpenseRepository expenseRepository;
    private final SettlementRepository settlementRepository;

    public BalanceService(
            TripRepository tripRepository,
            ExpenseRepository expenseRepository,
            SettlementRepository settlementRepository
    ) {
        this.tripRepository = tripRepository;
        this.expenseRepository = expenseRepository;
        this.settlementRepository = settlementRepository;
    }

    @Transactional(readOnly = true)
    public BalancesResponse get(Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new NotFoundException("Trip " + tripId + " does not exist"));

        List<ExpenseShares> entries = new ArrayList<>();
        for (Expense expense : expenseRepository.findByTripId(tripId)) {
            entries.add(toExpenseShares(expense));
        }
        for (Settlement settlement : settlementRepository.findByTripId(tripId)) {
            entries.add(toExpenseShares(settlement));
        }

        Map<String, BigDecimal> nets = BalanceCalculator.calculate(entries);

        List<MemberBalance> balances = trip.getMembers().stream()
                .map(member -> new MemberBalance(member.getUsername(),
                        nets.getOrDefault(member.getUsername(), BigDecimal.ZERO)))
                .toList();

        List<Transfer> transfers = DebtSimplifier.simplify(nets);

        return new BalancesResponse(balances, transfers);
    }

    private ExpenseShares toExpenseShares(Expense expense) {
        Map<String, BigDecimal> shares = new HashMap<>();
        for (Map.Entry<User, BigDecimal> share : expense.getShares().entrySet()) {
            shares.put(share.getKey().getUsername(), share.getValue());
        }
        return new ExpenseShares(expense.getPaidBy().getUsername(), expense.getBaseAmount(), shares);
    }

    private ExpenseShares toExpenseShares(Settlement settlement) {
        Map<String, BigDecimal> shares = Map.of(settlement.getTo().getUsername(), settlement.getAmount());
        return new ExpenseShares(settlement.getFrom().getUsername(), settlement.getAmount(), shares);
    }
}