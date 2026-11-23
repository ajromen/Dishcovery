package rs.ac.uns.ftn.dishcovery.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String login, @NotBlank String password) {}