package com.tanchinkiat.splitter.trip;

import com.tanchinkiat.splitter.user.User;
import com.tanchinkiat.splitter.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional // undoes each test's database changes when it finishes
class TripRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    @Test
    void findsOnlyTripsTheUserBelongsTo() {
        // Users first, because trip_members needs their IDs
        User alice = userRepository.save(new User("alice", "fake-hash"));
        User bob = userRepository.save(new User("bob", "fake-hash"));

        Trip japan = new Trip("Japan", "SGD");
        japan.addMember(alice);
        japan.addMember(bob);
        tripRepository.save(japan);

        Trip bali = new Trip("Bali", "SGD");
        bali.addMember(alice);
        tripRepository.save(bali);

        List<Trip> aliceTrips = tripRepository.findByMembersId(alice.getId());
        List<Trip> bobTrips = tripRepository.findByMembersId(bob.getId());

        assertEquals(2, aliceTrips.size());
        assertEquals(1, bobTrips.size());
        assertEquals("Japan", bobTrips.get(0).getName());
    }
}
