package com.tanchinkiat.splitter.expense;

import com.tanchinkiat.splitter.common.BadRequestException;
import com.tanchinkiat.splitter.common.NotFoundException;
import com.tanchinkiat.splitter.trip.Trip;
import com.tanchinkiat.splitter.trip.TripRepository;
import com.tanchinkiat.splitter.user.User;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
public class ExpenseService {

    private final TripRepository tripRepository;
    private final ExpenseRepository expenseRepository;
    private final ExchangeRateClient exchangeRateClient;

    public ExpenseService(
            TripRepository tripRepository,
            ExpenseRepository expenseRepository,
            ExchangeRateClient exchangeRateClient
    ) {
        this.tripRepository = tripRepository;
        this.expenseRepository = expenseRepository;
        this.exchangeRateClient = exchangeRateClient;
    }

    @Transactional
    public ExpenseResponse create(Long tripId, CreateExpenseRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new NotFoundException("Trip " + tripId + " not found"));

        List<String> names = request.participants().stream().map(ParticipantRequest::username).toList();
        if (new HashSet<>(names).size() != names.size()) {
            throw new BadRequestException("Each participant can only be listed once");
        }

        User paidBy = findMember(trip, request.paidBy());
        List<User> participants = names.stream()
                .map(name -> findMember(trip, name))
                .toList();

        BigDecimal rate = getRate(request.currencyCode(), trip.getBaseCurrency());
        BigDecimal baseAmount = request.amount().multiply(rate).setScale(2, RoundingMode.HALF_UP);
        if (baseAmount.signum() <= 0) {
            throw new BadRequestException("Amount is too small to convert into " + trip.getBaseCurrency());
        }

        List<BigDecimal> shares = calculateShares(request, baseAmount, rate);

        Expense expense = new Expense(trip, paidBy, request.description(),
                request.amount(), request.currencyCode(), rate, baseAmount);

        for (int i = 0; i < participants.size(); i++) {
            expense.addShare(participants.get(i), shares.get(i));
        }

        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    private User findMember(Trip trip, String username) {
        return trip.findMember(username)
                .orElseThrow(() -> new BadRequestException(username + " is not in this trip"));
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> list(Long tripId) {
        tripRepository.findById(tripId)
                .orElseThrow(() -> new NotFoundException("Trip " + tripId + " does not exist"));
        return expenseRepository.findByTripId(tripId).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    private List<BigDecimal> calculateShares(CreateExpenseRequest request, BigDecimal baseAmount, BigDecimal rate) {
        if (request.splitType() == SplitType.EQUAL) {
            return EqualSplitCalculator.split(baseAmount, request.participants().size());
        }

        List<BigDecimal> values = new ArrayList<>();
        for (ParticipantRequest participant : request.participants()) {
            if (participant.value() == null) {
                throw new BadRequestException(participant.username() + " needs a value");
            }
            values.add(participant.value());
        }

        try {
            if (request.splitType() == SplitType.EXACT) {
                ExactSplitCalculator.split(request.amount(), values);
                return ConvertedSplitCalculator.split(baseAmount, values, rate);
            }
            return PercentageSplitCalculator.split(baseAmount, values);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    private BigDecimal getRate(String from, String to) {
        if (from.equals(to)) {
            return BigDecimal.ONE;
        }
        return exchangeRateClient.getRate(from, to).setScale(8, RoundingMode.HALF_UP);
    }
}