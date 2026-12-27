package com.weekpay.retail.dto;

import jakarta.validation.constraints.*;

public record PasswordChangeRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 6, max = 50) String newPassword
) {}