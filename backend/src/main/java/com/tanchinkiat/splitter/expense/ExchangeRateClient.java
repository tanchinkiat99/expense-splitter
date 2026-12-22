package com.tanchinkiat.splitter.expense;

import java.math.BigDecimal;

public interface ExchangeRateClient {

    // How much 1 unit of "from" is worth in "to"
    BigDecimal getRate(String from, String to);
}