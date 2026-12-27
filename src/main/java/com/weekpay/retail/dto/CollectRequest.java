package com.weekpay.retail.dto;

import com.weekpay.retail.entity.PaymentMode;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CollectRequest(
        @NotNull Long saleId,
        @NotNull @DecimalMin("0.00") BigDecimal amountPaid,
        @NotNull PaymentMode paymentMode,
        String note
) {}