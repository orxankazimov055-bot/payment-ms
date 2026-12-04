package az.iktex.paymentms.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreatePaymentRequest(
        @NotBlank(message = "Hesab nömrəsi boş ola bilməz")
        String accountNumber,

        @NotNull(message = "Məbləğ boş ola bilməz")
        @DecimalMin(value = "0.01", message = "Məbləğ 0-dan böyük olmalıdır")
        BigDecimal amount,

        @NotBlank(message = "Valyuta boş ola bilməz")
        @Pattern(regexp = "AZN|USD|EUR", message = "Valyuta AZN, USD və ya EUR olmalıdır")
        String currency,

        @Size(max = 255)
        String description
) {}