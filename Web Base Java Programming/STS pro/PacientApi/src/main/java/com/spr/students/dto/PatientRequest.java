package com.spr.students.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record PatientRequest(
        @Schema(example = "Aarav")
        @NotBlank(message = "First name is required")
        String firstName,

        @Schema(example = "Sharma")
        @NotBlank(message = "Last name is required")
        String lastName,

        @Schema(example = "1995-04-12")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @Schema(example = "Male")
        @NotBlank(message = "Gender is required")
        String gender,

        @Schema(example = "9876543210")
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
        String phone,

        @Schema(example = "aarav.sharma@example.com")
        @Email(message = "Email must be a valid email address")
        String email,

        @Schema(example = "12 MG Road, Pune")
        String address,

        @Schema(example = "O+")
        String bloodGroup
) {
}
