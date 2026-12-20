package com.tanchinkiat.splitter;

import jakarta.validation.constraints.NotBlank;

public record AddMemberRequest(@NotBlank String username) {
}