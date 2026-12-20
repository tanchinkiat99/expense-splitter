package com.tanchinkiat.splitter.trip;

import com.tanchinkiat.splitter.user.User;
import com.tanchinkiat.splitter.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TripControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createsTrip() throws Exception {
        mockMvc.perform(post("/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Japan", "baseCurrency": "SGD"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Japan"));
    }

    @Test
    void fetchesTrip() throws Exception {
        Trip trip = tripRepository.save(new Trip("Japan", "JPY"));
        mockMvc.perform(get("/trips/" + trip.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(trip.getId()))
                .andExpect(jsonPath("$.name").value("Japan"));
    }

    @Test
    void returnsNotFoundWhenTripDoesNotExist() throws Exception {
        mockMvc.perform(get("/trips/0"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidTrip() throws Exception {
        mockMvc.perform(post("/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name": "", "baseCurrency": "DOLLARS"}
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.baseCurrency").exists());
    }

    @Test
    void addsMember() throws Exception {
        Trip trip = tripRepository.save(new Trip("Japan", "JPY"));
        userRepository.save(new User("bob", "example-hash"));
        mockMvc.perform(post("/trips/" + trip.getId() + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "bob"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Japan"))
                .andExpect(jsonPath("$.members.length()").value(1))
                .andExpect(jsonPath("$.members[0].username").value("bob"));
    }

    @Test
    void returnsNotFoundWhenUserDoesNotExist() throws Exception {
        Trip trip = tripRepository.save(new Trip("Japan", "JPY"));
        mockMvc.perform(post("/trips/" + trip.getId() + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "bob"}
                                """))
                .andExpect(status().isNotFound());
    }
}