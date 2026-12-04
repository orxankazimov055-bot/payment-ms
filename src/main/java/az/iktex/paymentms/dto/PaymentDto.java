package az.iktex.paymentms.dto;

import az.iktex.paymentms.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDto(
        Long id,
        Long accountId,
        String accountNumber,
        BigDecimal amount,
        String currency,
        String description,
        PaymentStatus status,
        LocalDateTime createdAt
) {}