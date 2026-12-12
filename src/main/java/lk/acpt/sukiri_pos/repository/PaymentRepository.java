package lk.acpt.sukiri_pos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.acpt.sukiri_pos.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
