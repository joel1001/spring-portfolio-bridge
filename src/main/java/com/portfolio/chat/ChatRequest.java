package com.portfolio.chat;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record ChatRequest(@NotBlank @JsonProperty("message") String message) {}
