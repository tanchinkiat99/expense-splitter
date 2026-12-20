package com.tanchinkiat.splitter.expense;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trips/{tripId}/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@PathVariable Long tripId, @Valid @RequestBody CreateExpenseRequest request) {
        return expenseService.create(tripId, request);
    }

    @GetMapping
    public List<ExpenseResponse> get(@PathVariable Long tripId) {
        return expenseService.list(tripId);
    }
}