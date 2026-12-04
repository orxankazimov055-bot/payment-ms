package az.iktex.paymentms.repository;

import az.iktex.paymentms.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findAllByAccountNumber(String accountNumber);
}