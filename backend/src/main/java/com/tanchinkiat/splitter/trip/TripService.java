package com.tanchinkiat.splitter.trip;

import com.tanchinkiat.splitter.common.NotFoundException;
import com.tanchinkiat.splitter.user.User;
import com.tanchinkiat.splitter.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;

    public TripService(TripRepository tripRepository, UserRepository userRepository) {
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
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

    @Transactional
    public TripResponse addMember(Long tripId, AddMemberRequest request) {
        // find the trip, or throw NotFoundException (same as in get)
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new NotFoundException("Trip " + tripId + " cannot be found"));

        // find the user by username, or throw NotFoundException
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new NotFoundException("User " + request.username() + " cannot be found"));

        // add the user to the trip
        trip.addMember(user);

        return TripResponse.from(trip);
    }
}