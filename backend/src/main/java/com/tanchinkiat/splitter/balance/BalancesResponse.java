package com.tanchinkiat.splitter.balance;

import java.util.List;

public record BalancesResponse(List<MemberBalance> balances, List<Transfer> transfers) {
}