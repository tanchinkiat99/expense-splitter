package com.tanchinkiat.splitter.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional // undoes each test's database changes when it finishes
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesAndFindsUserByUsername() {
        User saved = userRepository.save(new User("alice", "fake-hash"));

        User found = userRepository.findByUsername("alice").orElseThrow();

        assertNotNull(saved.getId());
        assertEquals("alice", found.getUsername());
    }

    @Test
    void returnsEmptyWhenUserDoesNotExist() {
        assertTrue(userRepository.findByUsername("nobody").isEmpty());
    }
}
