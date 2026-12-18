package com.tanchinkiat.splitter;

import java.math.BigDecimal;

public record Transfer(String from, String to, BigDecimal amount) {
}