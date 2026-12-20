package com.tanchinkiat.splitter.trip;

import jakarta.validation.constraints.NotBlank;

public record AddMemberRequest(@NotBlank String username) {
}