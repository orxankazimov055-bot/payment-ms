package az.iktex.paymentms.service;

import az.iktex.paymentms.client.AccountClient;
import az.iktex.paymentms.dto.AccountDto;
import az.iktex.paymentms.dto.CreatePaymentRequest;
import az.iktex.paymentms.dto.PaymentDto;
import az.iktex.paymentms.entity.Payment;
import az.iktex.paymentms.entity.PaymentStatus;
import az.iktex.paymentms.exception.AccountNotFoundException;
import az.iktex.paymentms.exception.BadRequestException;
import az.iktex.paymentms.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AccountClient accountClient;

    @Transactional
    public PaymentDto createPayment(CreatePaymentRequest request) {
        AccountDto account = accountClient.getByAccountNumber(request.accountNumber());

        if (!"ACTIVE".equalsIgnoreCase(account.status())) {
            throw new BadRequestException("Hesab aktiv deyil. Cari status: " + account.status());
        }

        if (!account.currency().equalsIgnoreCase(request.currency())) {
            throw new BadRequestException(
                    "Valyuta uyğun gəlmir. Hesab valyutası: " + account.currency() + ", sorğu valyutası: " + request.currency()
            );
        }

        Payment payment = Payment.builder()
                .accountId(account.id())
                .accountNumber(account.accountNumber())
                .amount(request.amount())
                .currency(request.currency().toUpperCase())
                .description(request.description())
                .status(PaymentStatus.COMPLETED)
                .build();

        return toDto(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentDto getById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Ödəniş tapılmadı: " + id));
        return toDto(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> getByAccountNumber(String accountNumber) {
        return paymentRepository.findAllByAccountNumber(accountNumber).stream()
                .map(PaymentService::toDto)
                .toList();
    }

    private static PaymentDto toDto(Payment payment) {
        return new PaymentDto(
                payment.getId(),
                payment.getAccountId(),
                payment.getAccountNumber(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getDescription(),
                payment.getStatus(),
                payment.getCreatedAt()
        );
    }
}