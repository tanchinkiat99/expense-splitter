package com.tanchinkiat.splitter;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TripService {

    private final TripRepository tripRepository;

    public TripService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    @Transactional
    public TripResponse create(CreateTripRequest request) {
        Trip trip = new Trip(request.name(), request.baseCurrency());
        Trip saved = tripRepository.save(trip);
        return TripResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public TripResponse get(Long id) {
        // find the trip by its id, then return it as a TripResponse
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Trip " + id + " cannot be found"));
        return TripResponse.from(trip);
    }
}