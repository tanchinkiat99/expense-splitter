package com.tanchinkiat.splitter.settlement;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/trips/{tripId}/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SettlementResponse create(@PathVariable Long tripId, @Valid @RequestBody CreateSettlementRequest request) {
        return settlementService.create(tripId, request);
    }
}
