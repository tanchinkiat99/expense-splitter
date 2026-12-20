package com.tanchinkiat.splitter.balance;

import com.tanchinkiat.splitter.expense.Expense;
import com.tanchinkiat.splitter.expense.ExpenseRepository;
import com.tanchinkiat.splitter.settlement.Settlement;
import com.tanchinkiat.splitter.settlement.SettlementRepository;
import com.tanchinkiat.splitter.trip.Trip;
import com.tanchinkiat.splitter.trip.TripRepository;
import com.tanchinkiat.splitter.user.User;
import com.tanchinkiat.splitter.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BalanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private SettlementRepository settlementRepository;

    private User alice;
    private User bob;
    private Trip trip;

    // Alice paid 12,000 JPY (90 SGD) for dinner, shared equally with Bob
    @BeforeEach
    void setUp() {
        alice = userRepository.save(new User("alice", "example-hash"));
        bob = userRepository.save(new User("bob", "example-hash"));

        trip = new Trip("Japan", "SGD");
        trip.addMember(alice);
        trip.addMember(bob);
        tripRepository.save(trip);

        Expense dinner = new Expense(trip, alice, "Dinner", new BigDecimal("12000"),
                "JPY", new BigDecimal("0.0075"), new BigDecimal("90.00"));
        dinner.addShare(alice, new BigDecimal("45.00"));
        dinner.addShare(bob, new BigDecimal("45.00"));
        expenseRepository.save(dinner);
    }

    @Test
    void showsWhoOwesWhom() throws Exception {
        mockMvc.perform(get("/trips/" + trip.getId() + "/balances"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balances[?(@.username == 'alice')].balance").value(45.00))
                .andExpect(jsonPath("$.balances[?(@.username == 'bob')].balance").value(-45.00))
                .andExpect(jsonPath("$.transfers.length()").value(1))
                .andExpect(jsonPath("$.transfers[0].from").value("bob"))
                .andExpect(jsonPath("$.transfers[0].to").value("alice"))
                .andExpect(jsonPath("$.transfers[0].amount").value(45.00));
    }

    @Test
    void settlementReducesWhatIsOwed() throws Exception {
        // Bob pays back 20 of the 45 he owes
        settlementRepository.save(new Settlement(trip, bob, alice, new BigDecimal("20.00")));

        mockMvc.perform(get("/trips/" + trip.getId() + "/balances"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balances[?(@.username == 'alice')].balance").value(25.00))
                .andExpect(jsonPath("$.balances[?(@.username == 'bob')].balance").value(-25.00))
                .andExpect(jsonPath("$.transfers[0].amount").value(25.00));
    }

    @Test
    void hasNoTransfersWhenEveryoneIsSettled() throws Exception {
        settlementRepository.save(new Settlement(trip, bob, alice, new BigDecimal("45.00")));

        mockMvc.perform(get("/trips/" + trip.getId() + "/balances"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balances[?(@.username == 'alice')].balance").value(0.00))
                .andExpect(jsonPath("$.balances[?(@.username == 'bob')].balance").value(0.00))
                .andExpect(jsonPath("$.transfers.length()").value(0));
    }

    @Test
    void returnsNotFoundWhenTripDoesNotExist() throws Exception {
        mockMvc.perform(get("/trips/0/balances"))
                .andExpect(status().isNotFound());
    }
}
