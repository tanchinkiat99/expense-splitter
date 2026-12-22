package com.tanchinkiat.splitter.expense;

import com.tanchinkiat.splitter.common.ServiceUnavailableException;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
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

    @MockitoBean
    private ExchangeRateClient exchangeRateClient;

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
                 "paidBy": "alice", "splitType": "EQUAL", "participants": [
                    { "username": "alice" },
                    { "username": "bob" },
                    { "username": "carol" }
                ]}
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
                 "paidBy": "alice", "splitType": "EQUAL", "participants": [
                    { "username": "alice" },
                    { "username": "bob" }
                ]}
                """)
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsPayerWhoIsNotInTrip() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "dave", "splitType": "EQUAL", "participants": [
                    { "username": "alice" },
                    { "username": "bob" }
                ]}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("dave is not in this trip"));
    }

    @Test
    void rejectsParticipantWhoIsNotInTrip() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "alice", "splitType": "EQUAL", "participants": [
                    { "username": "alice" },
                    { "username": "dave" }
                ]}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("dave is not in this trip"));
    }

    @Test
    void rejectsParticipantListedTwice() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "alice", "splitType": "EQUAL", "participants": [
                    { "username": "bob" },
                    { "username": "bob" }
                ]}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Each participant can only be listed once"));
    }

    @Test
    void convertsExpenseInOtherCurrency() throws Exception {
        when(exchangeRateClient.getRate("JPY", "SGD")).thenReturn(new BigDecimal("0.0088"));

        postExpense(trip.getId(), """
            {"description": "Ramen", "amount": 1000, "currencyCode": "JPY",
             "paidBy": "alice", "splitType": "EQUAL", "participants": [
                { "username": "alice" },
                { "username": "bob" },
                { "username": "carol" }
            ]}
            """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(1000))
                .andExpect(jsonPath("$.baseAmount").value(8.80))
                .andExpect(jsonPath("$.shares[?(@.username == 'alice')].amount").value(2.94))
                .andExpect(jsonPath("$.shares[?(@.username == 'bob')].amount").value(2.93))
                .andExpect(jsonPath("$.shares[?(@.username == 'carol')].amount").value(2.93));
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
                .andExpect(jsonPath("$.errors.participants").exists())
                .andExpect(jsonPath("$.errors.splitType").exists());
    }

    @Test
    void listsExpensesOfOneTrip() throws Exception {
        postExpense(trip.getId(), """
                {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
                 "paidBy": "alice", "splitType": "EQUAL", "participants": [
                    { "username": "alice" },
                    { "username": "bob" },
                    { "username": "carol" }
                ]}
                """);

        // An expense in another trip, which should not be in the list
        Trip bali = new Trip("Bali", "SGD");
        bali.addMember(userRepository.findByUsername("bob").orElseThrow());
        tripRepository.save(bali);
        postExpense(bali.getId(), """
                {"description": "Surfing", "amount": 50, "currencyCode": "SGD",
                 "paidBy": "bob", "splitType": "EQUAL", "participants": [{ "username": "bob" }]}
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

    @Test
    void createsExpenseWithExactSplit() throws Exception {
        postExpense(trip.getId(), """
            {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
             "paidBy": "alice", "splitType": "EXACT", "participants": [
                { "username": "alice", "value": 70 },
                { "username": "bob", "value": 30 }
            ]}
            """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shares[?(@.username == 'alice')].amount").value(70.0))
                .andExpect(jsonPath("$.shares[?(@.username == 'bob')].amount").value(30.0));
    }

    @Test
    void rejectsExactSplitThatDoesNotAddUp() throws Exception {
        postExpense(trip.getId(), """
            {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
             "paidBy": "alice", "splitType": "EXACT", "participants": [
                { "username": "alice", "value": 70 },
                { "username": "bob", "value": 20 }
            ]}
            """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("amounts must add up to total"));
    }

    @Test
    void rejectsExactSplitWithMissingValue() throws Exception {
        postExpense(trip.getId(), """
            {"description": "Dinner", "amount": 100, "currencyCode": "SGD",
             "paidBy": "alice", "splitType": "EXACT", "participants": [
                { "username": "alice", "value": 70 },
                { "username": "bob" }
            ]}
            """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("bob needs a value"));
    }

    @Test
    void createsExpenseWithPercentageSplit() throws Exception{
        postExpense(trip.getId(), """
            {"description": "Dinner", "amount": 200, "currencyCode": "SGD",
             "paidBy": "alice", "splitType": "PERCENTAGE", "participants": [
                { "username": "alice", "value": 60 },
                { "username": "bob", "value": 40 }
            ]}
            """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shares[?(@.username == 'alice')].amount").value(120.00))
                .andExpect(jsonPath("$.shares[?(@.username == 'bob')].amount").value(80.00));
    }

    @Test
    void rejectsPercentageSplitThatDoesNotAddUp() throws Exception {
        postExpense(trip.getId(), """
            {"description": "Dinner", "amount": 200, "currencyCode": "SGD",
             "paidBy": "alice", "splitType": "PERCENTAGE", "participants": [
                { "username": "alice", "value": 60 },
                { "username": "bob", "value": 30 }
            ]}
            """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("percentages must add up to 100"));
    }

    @Test
    void rejectsPercentageSplitWithMissingValue() throws Exception {
        postExpense(trip.getId(), """
            {"description": "Dinner", "amount": 200, "currencyCode": "SGD",
             "paidBy": "alice", "splitType": "PERCENTAGE", "participants": [
                { "username": "alice", "value": 60 },
                { "username": "bob" }
            ]}
            """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("bob needs a value"));
    }

    @Test
    void convertsExactSplitInOtherCurrency() throws Exception {
        when(exchangeRateClient.getRate("JPY", "SGD")).thenReturn(new BigDecimal("0.0088"));

        postExpense(trip.getId(), """
            {"description": "Ramen", "amount": 1000, "currencyCode": "JPY",
             "paidBy": "alice", "splitType": "EXACT", "participants": [
                { "username": "alice", "value": 334 },
                { "username": "bob", "value": 333 },
                { "username": "carol", "value": 333 }
            ]}
            """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(1000))
                .andExpect(jsonPath("$.baseAmount").value(8.80))
                .andExpect(jsonPath("$.shares[?(@.username == 'alice')].amount").value(2.94))
                .andExpect(jsonPath("$.shares[?(@.username == 'bob')].amount").value(2.93))
                .andExpect(jsonPath("$.shares[?(@.username == 'carol')].amount").value(2.93));
    }

    @Test
    void returnsServiceUnavailableWhenRatesAreDown() throws Exception {
        when(exchangeRateClient.getRate("JPY", "SGD"))
                .thenThrow(new ServiceUnavailableException("Exchange rates are unavailable"));

        postExpense(trip.getId(), """
            {"description": "Ramen", "amount": 1000, "currencyCode": "JPY",
             "paidBy": "alice", "splitType": "EXACT", "participants": [
                { "username": "alice", "value": 334 },
                { "username": "bob", "value": 333 },
                { "username": "carol", "value": 333 }
            ]}
            """)
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value("Exchange rates are unavailable"));
        assertEquals(0, expenseRepository.findByTripId(trip.getId()).size());
    }
}
