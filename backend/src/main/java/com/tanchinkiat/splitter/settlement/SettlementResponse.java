package com.tanchinkiat.splitter.settlement;

import java.math.BigDecimal;

public record SettlementResponse(Long id, String from, String to, BigDecimal amount) {

    public static SettlementResponse from(Settlement settlement) {
        return new SettlementResponse(
                settlement.getId(),
                settlement.getFrom().getUsername(),
                settlement.getTo().getUsername(),
                settlement.getAmount()
        );
    }

}