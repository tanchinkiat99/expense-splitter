package com.tanchinkiat.splitter;

public record TripResponse(Long id, String name, String baseCurrency) {

    public static TripResponse from(Trip trip) {
        return new TripResponse(trip.getId(), trip.getName(), trip.getBaseCurrency());
    }
}