package com.weekpay.retail.dto;

import jakarta.validation.constraints.*;

public record SettingsRequest(
        @NotBlank @Size(max = 100) String shopName,
        @NotBlank @Size(max = 200) String tagline,
        @NotBlank @Pattern(regexp = "[0-9]{10,15}") String whatsappPhone,
        String address
) {}