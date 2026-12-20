package com.tanchinkiat.splitter.settlement;

import com.tanchinkiat.splitter.common.BadRequestException;
import com.tanchinkiat.splitter.common.NotFoundException;
import com.tanchinkiat.splitter.trip.Trip;
import com.tanchinkiat.splitter.trip.TripRepository;
import com.tanchinkiat.splitter.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettlementService {

    private final TripRepository tripRepository;
    private final SettlementRepository settlementRepository;

    public SettlementService(TripRepository tripRepository, SettlementRepository settlementRepository) {
        this.tripRepository = tripRepository;
        this.settlementRepository = settlementRepository;
    }

    @Transactional
    public SettlementResponse create(Long tripId, CreateSettlementRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new NotFoundException("Trip " + tripId + " does not exist"));
        if (request.from().equals(request.to())) {
            throw new BadRequestException("From and to cannot be the same user");
        }
        User from = trip.findMember(request.from())
                .orElseThrow(() -> new BadRequestException(request.from() + " is not in this trip"));
        User to = trip.findMember(request.to())
                .orElseThrow(() -> new BadRequestException(request.to() + " is not in this trip"));
        Settlement settlement = settlementRepository.save(new Settlement(trip, from, to, request.amount()));
        return SettlementResponse.from(settlement);
    }
}