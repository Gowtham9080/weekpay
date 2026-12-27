package com.weekpay.retail.dto;

import jakarta.validation.constraints.*;

public record CustomerRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Pattern(regexp = "[0-9]{10,15}") String phone,
        @NotBlank String areaRoute,
        String address,
        @NotBlank String collectionDay
) {}