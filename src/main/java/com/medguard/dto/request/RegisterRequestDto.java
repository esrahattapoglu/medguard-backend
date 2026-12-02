package com.medguard.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// @NotBlank tek başına yeterli: null, boş ("") ve sadece boşluk ("   ") değerleri reddeder.
public record RegisterRequestDto(

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email,

        // BCrypt en fazla 72 byte işler, o yüzden üst sınır 72
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
        String password,

        @NotBlank(message = "Role is required")
        @Size(max = 50)
        String role,

        // Frontend snake_case gönderiyor: first_name, last_name
        @JsonProperty("first_name")
        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must be at most 100 characters")
        String firstName,

        @JsonProperty("last_name")
        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must be at most 100 characters")
        String lastName
) {}