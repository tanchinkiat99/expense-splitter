package com.tanchinkiat.splitter;

import com.tanchinkiat.splitter.expense.Expense;
import com.tanchinkiat.splitter.expense.ExpenseRepository;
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
class ExpenseRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesExpenseWithItsShares() {
        User alice = userRepository.save(new User("alice", "fake-hash"));
        User bob = userRepository.save(new User("bob", "fake-hash"));

        Trip japan = new Trip("Japan", "SGD");
        japan.addMember(alice);
        japan.addMember(bob);
        tripRepository.save(japan);

        Expense dinner = new Expense(japan, alice, "Dinner", new BigDecimal("9000.00"),
                "JPY", new BigDecimal("0.01"), new BigDecimal("90.00"));
        dinner.addShare(alice, new BigDecimal("45.00"));
        dinner.addShare(bob, new BigDecimal("45.00"));
        expenseRepository.save(dinner);

        // Send the SQL now, then forget the objects, so the next query really reads the tables
        entityManager.flush();
        entityManager.clear();

        List<Expense> found = expenseRepository.findByTripId(japan.getId());

        assertEquals(1, found.size());
        Expense loaded = found.get(0);
        assertEquals("alice", loaded.getPaidBy().getUsername());
        assertEquals(new BigDecimal("90.00"), loaded.getBaseAmount());
        assertEquals(2, loaded.getShares().size());
    }
}
