package com.tanchinkiat.splitter;

import com.tanchinkiat.splitter.settlement.Settlement;
import com.tanchinkiat.splitter.settlement.SettlementRepository;
import com.tanchinkiat.splitter.trip.Trip;
import com.tanchinkiat.splitter.trip.TripRepository;
import com.tanchinkiat.splitter.user.User;
import com.tanchinkiat.splitter.user.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional // undoes each test's database changes when it finishes
class SettlementRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private SettlementRepository settlementRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesWhoPaidWhom() {
        User alice = userRepository.save(new User("alice", "fake-hash"));
        User bob = userRepository.save(new User("bob", "fake-hash"));

        Trip japan = new Trip("Japan", "SGD");
        japan.addMember(alice);
        japan.addMember(bob);
        tripRepository.save(japan);

        // Bob pays Alice back
        settlementRepository.save(new Settlement(japan, bob, alice, new BigDecimal("10.00")));

        // Send the SQL now, then forget the objects, so the next query really reads the tables
        entityManager.flush();
        entityManager.clear();

        List<Settlement> found = settlementRepository.findByTripId(japan.getId());

        assertEquals(1, found.size());
        Settlement loaded = found.get(0);
        assertEquals("bob", loaded.getFrom().getUsername());
        assertEquals("alice", loaded.getTo().getUsername());
        assertEquals(new BigDecimal("10.00"), loaded.getAmount());
    }
}
