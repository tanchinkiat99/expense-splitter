package com.tanchinkiat.splitter.expense;

import com.tanchinkiat.splitter.common.BadRequestException;
import com.tanchinkiat.splitter.common.NotFoundException;
import com.tanchinkiat.splitter.trip.Trip;
import com.tanchinkiat.splitter.trip.TripRepository;
import com.tanchinkiat.splitter.user.User;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Service
public class ExpenseService {

    private final TripRepository tripRepository;
    private final ExpenseRepository expenseRepository;

    public ExpenseService(TripRepository tripRepository, ExpenseRepository expenseRepository) {
        this.tripRepository = tripRepository;
        this.expenseRepository = expenseRepository;
    }

    @Transactional
    public ExpenseResponse create(Long tripId, CreateExpenseRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new NotFoundException("Trip " + tripId + " not found"));

        // throw a 400 if the currency isn't the trip's base currency
        if (!trip.getBaseCurrency().equals(request.currencyCode())) {
            throw new BadRequestException("Currency code must be the same as the trip's base currency");
        }

        List<String> names = request.participants().stream().map(ParticipantRequest::username).toList();
        if (new HashSet<>(names).size() != names.size()) {
            throw new BadRequestException("Each participant can only be listed once");
        }

        User paidBy = findMember(trip, request.paidBy());
        List<User> participants = names.stream()
                .map(name -> findMember(trip, name))
                .toList();

        List<BigDecimal> shares = calculateShares(request);

        Expense expense = new Expense(trip, paidBy, request.description(),
                request.amount(), request.currencyCode(), BigDecimal.ONE, request.amount());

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

    private List<BigDecimal> calculateShares(CreateExpenseRequest request) {
        if (request.splitType() == SplitType.EQUAL) {
            return EqualSplitCalculator.split(request.amount(), request.participants().size());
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
                return ExactSplitCalculator.split(request.amount(), values);
            }
            return PercentageSplitCalculator.split(request.amount(), values);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}