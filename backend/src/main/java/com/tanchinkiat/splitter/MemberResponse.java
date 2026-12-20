package com.tanchinkiat.splitter;

public record MemberResponse(Long id, String username) {

    public static MemberResponse from(User user) {
        return new MemberResponse(user.getId(), user.getUsername());
    }
}