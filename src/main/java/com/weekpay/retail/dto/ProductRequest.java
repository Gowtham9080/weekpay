package com.weekpay.retail.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank String category,
        @NotNull @DecimalMin("1.00") BigDecimal sellingPrice,
        @NotNull @DecimalMin("0.00") BigDecimal downPayment,
        @NotNull @DecimalMin("1.00") BigDecimal weeklyEmi,
        @NotNull @Min(0) Integer stockQty,
        String imageUrl
) {}