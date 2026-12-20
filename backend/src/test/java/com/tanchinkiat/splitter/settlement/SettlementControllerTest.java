package com.tanchinkiat.splitter.settlement;

import com.tanchinkiat.splitter.trip.Trip;
import com.tanchinkiat.splitter.trip.TripRepository;
import com.tanchinkiat.splitter.user.User;
import com.tanchinkiat.splitter.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SettlementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SettlementRepository settlementRepository;

    private Trip trip;

    // alice and bob are in the trip, dave is not
    @BeforeEach
    void setUp() {
        trip = new Trip("Japan", "SGD");
        trip.addMember(userRepository.save(new User("alice", "example-hash")));
        trip.addMember(userRepository.save(new User("bob", "example-hash")));
        tripRepository.save(trip);

        userRepository.save(new User("dave", "example-hash"));
    }

    @Test
    void createsSettlement() throws Exception {
        postSettlement(trip.getId(), """
                {"from": "bob", "to": "alice", "amount": 33.33}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.from").value("bob"))
                .andExpect(jsonPath("$.to").value("alice"))
                .andExpect(jsonPath("$.amount").value(33.33));

        List<Settlement> saved = settlementRepository.findByTripId(trip.getId());
        assertEquals(1, saved.size());
        assertEquals("bob", saved.getFirst().getFrom().getUsername());
        assertEquals("alice", saved.getFirst().getTo().getUsername());
    }

    @Test
    void rejectsPayingYourself() throws Exception {
        postSettlement(trip.getId(), """
                {"from": "bob", "to": "bob", "amount": 33.33}
                """)
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsPayerWhoIsNotInTrip() throws Exception {
        postSettlement(trip.getId(), """
                {"from": "dave", "to": "alice", "amount": 33.33}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("dave is not in this trip"));
    }

    @Test
    void rejectsReceiverWhoIsNotInTrip() throws Exception {
        postSettlement(trip.getId(), """
                {"from": "bob", "to": "dave", "amount": 33.33}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("dave is not in this trip"));
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        postSettlement(trip.getId(), """
                {"from": "", "to": "alice", "amount": 0}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.from").exists())
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void returnsNotFoundWhenTripDoesNotExist() throws Exception {
        postSettlement(0L, """
                {"from": "bob", "to": "alice", "amount": 33.33}
                """)
                .andExpect(status().isNotFound());
    }

    private ResultActions postSettlement(Long tripId, String json) throws Exception {
        return mockMvc.perform(post("/trips/" + tripId + "/settlements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
