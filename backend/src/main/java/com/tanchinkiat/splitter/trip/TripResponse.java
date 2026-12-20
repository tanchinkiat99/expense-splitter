package com.tanchinkiat.splitter.trip;

import java.util.List;

public record TripResponse(Long id, String name, String baseCurrency, List<MemberResponse> members) {
    public static TripResponse from(Trip trip) {
        List<MemberResponse> members = trip.getMembers().stream()
                .map(MemberResponse::from)
                .toList();
        return new TripResponse(trip.getId(), trip.getName(), trip.getBaseCurrency(), members);
    }
}