package com.tanchinkiat.splitter.trip;

import com.tanchinkiat.splitter.user.User;

public record MemberResponse(Long id, String username) {

    public static MemberResponse from(User user) {
        return new MemberResponse(user.getId(), user.getUsername());
    }
}