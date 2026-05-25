package com.finance.manager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.manager.dto.request.RegisterRequest;
import com.finance.manager.dto.request.SavingsGoalRequest;
import com.finance.manager.dto.request.UpdateSavingsGoalRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SavingsGoalControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private MockHttpSession session;

    @BeforeEach
    void setUp() throws Exception {
        RegisterRequest reg = new RegisterRequest();
        reg.setUsername("goaltest@example.com");
        reg.setPassword("password123");
        reg.setFullName("Goal Test");
        reg.setPhoneNumber("+1234567890");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reg)));

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"goaltest@example.com\",\"password\":\"password123\"}"))
                .andReturn();
        session = (MockHttpSession) loginResult.getRequest().getSession();
    }

    @Test
    void createGoal_success_returns201() throws Exception {
        SavingsGoalRequest req = new SavingsGoalRequest();
        req.setGoalName("Emergency Fund");
        req.setTargetAmount(new BigDecimal("5000.00"));
        req.setTargetDate(LocalDate.now().plusMonths(6));

        mockMvc.perform(post("/api/goals")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.goalName").value("Emergency Fund"))
                .andExpect(jsonPath("$.targetAmount").value(5000.00))
                .andExpect(jsonPath("$.currentProgress").exists())
                .andExpect(jsonPath("$.progressPercentage").exists())
                .andExpect(jsonPath("$.remainingAmount").exists());
    }

    @Test
    void createGoal_pastTargetDate_returns400() throws Exception {
        SavingsGoalRequest req = new SavingsGoalRequest();
        req.setGoalName("Bad Goal");
        req.setTargetAmount(new BigDecimal("1000.00"));
        req.setTargetDate(LocalDate.now().minusDays(1)); // Past date

        mockMvc.perform(post("/api/goals")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllGoals_returnsGoalList() throws Exception {
        SavingsGoalRequest req = new SavingsGoalRequest();
        req.setGoalName("Vacation");
        req.setTargetAmount(new BigDecimal("2000.00"));
        req.setTargetDate(LocalDate.now().plusMonths(3));

        mockMvc.perform(post("/api/goals")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)));

        mockMvc.perform(get("/api/goals").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goals").isArray());
    }

    @Test
    void getGoalById_success() throws Exception {
        SavingsGoalRequest req = new SavingsGoalRequest();
        req.setGoalName("Laptop");
        req.setTargetAmount(new BigDecimal("1500.00"));
        req.setTargetDate(LocalDate.now().plusMonths(2));

        MvcResult result = mockMvc.perform(post("/api/goals")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/goals/" + id).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void updateGoal_success() throws Exception {
        SavingsGoalRequest req = new SavingsGoalRequest();
        req.setGoalName("Car");
        req.setTargetAmount(new BigDecimal("10000.00"));
        req.setTargetDate(LocalDate.now().plusMonths(12));

        MvcResult result = mockMvc.perform(post("/api/goals")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        UpdateSavingsGoalRequest update = new UpdateSavingsGoalRequest();
        update.setTargetAmount(new BigDecimal("12000.00"));

        mockMvc.perform(put("/api/goals/" + id)
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetAmount").value(12000.00));
    }

    @Test
    void deleteGoal_success() throws Exception {
        SavingsGoalRequest req = new SavingsGoalRequest();
        req.setGoalName("DeleteMe");
        req.setTargetAmount(new BigDecimal("100.00"));
        req.setTargetDate(LocalDate.now().plusDays(30));

        MvcResult result = mockMvc.perform(post("/api/goals")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/goals/" + id).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Goal deleted successfully"));
    }

    @Test
    void getGoal_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/goals/9999").session(session))
                .andExpect(status().isNotFound());
    }
}
