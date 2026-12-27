package com.weekpay.retail.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record SaleRequest(
        @NotNull Long customerId,
        @NotBlank String itemSummary,
        @NotNull @DecimalMin("1.00") BigDecimal totalAmount,
        @NotNull @DecimalMin("0.00") BigDecimal downPayment,
        @NotNull @DecimalMin("1.00") BigDecimal weeklyTarget,
        String imageUrl
) {}