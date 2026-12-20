package com.tanchinkiat.splitter;

import com.tanchinkiat.splitter.expense.ExpenseRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    private Trip trip;

    // Runs before each test: alice, bob and carol are in the trip, dave is not
    @BeforeEach
    void setUp() {
        trip = new Trip("Japan", "SGD");
        trip.addMember(userRepository.save(new User("alice", "example-hash")));
        trip.addMember(userRepository.save(new User("bob", "example-hash")));
        trip.addMember(userRepository.save(new User("carol", "example-hash")));
        tripRepository.save(trip);

        userRepository.save(new User("dave", "example-hash"));
    }

    @Test
    void createsExpenseSplitEqually() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "alice", "participants": ["alice", "bob", "carol"]}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.paidBy").value("alice"))
                .andExpect(jsonPath("$.shares.length()").value(3))
                .andExpect(jsonPath("$.shares[?(@.username == 'alice')].amount").value(33.34))
                .andExpect(jsonPath("$.shares[?(@.username == 'bob')].amount").value(33.33))
                .andExpect(jsonPath("$.shares[?(@.username == 'carol')].amount").value(33.33));

        assertEquals(1, expenseRepository.findByTripId(trip.getId()).size());
    }

    @Test
    void returnsNotFoundWhenTripDoesNotExist() throws Exception {
        postExpense(0L, """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "alice", "participants": ["alice", "bob"]}
                """)
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsPayerWhoIsNotInTrip() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "dave", "participants": ["alice", "bob"]}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("dave is not in this trip"));
    }

    @Test
    void rejectsParticipantWhoIsNotInTrip() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "alice", "participants": ["alice", "dave"]}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("dave is not in this trip"));
    }

    @Test
    void rejectsParticipantListedTwice() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "alice", "participants": ["bob", "bob"]}
                """)
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDifferentCurrency() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 12000, "currencyCode": "JPY",
                 "paidBy": "alice", "participants": ["alice", "bob"]}
                """)
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        postExpense(trip.getId(), """
                {"description": "", "amount": 10.555, "currencyCode": "SGD",
                 "paidBy": "alice", "participants": []}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists())
                .andExpect(jsonPath("$.errors.amount").exists())
                .andExpect(jsonPath("$.errors.participants").exists());
    }

    @Test
    void listsExpensesOfOneTrip() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "alice", "participants": ["alice", "bob", "carol"]}
                """);

        // An expense in another trip, which should not be in the list
        Trip bali = new Trip("Bali", "SGD");
        bali.addMember(userRepository.findByUsername("bob").orElseThrow());
        tripRepository.save(bali);
        postExpense(bali.getId(), """
                {"description": "Surfing", "amount": 50, "currencyCode": "SGD",
                 "paidBy": "bob", "participants": ["bob"]}
                """);

        mockMvc.perform(get("/trips/" + trip.getId() + "/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("Dinner"))
                .andExpect(jsonPath("$[0].shares.length()").value(3));
    }

    @Test
    void returnsNotFoundWhenListingExpensesOfMissingTrip() throws Exception {
        mockMvc.perform(get("/trips/0/expenses"))
                .andExpect(status().isNotFound());
    }

    private ResultActions postExpense(Long tripId, String json) throws Exception {
        return mockMvc.perform(post("/trips/" + tripId + "/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
