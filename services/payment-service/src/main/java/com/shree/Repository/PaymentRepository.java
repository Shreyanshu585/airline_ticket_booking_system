package com.shree.Repository;

import com.shree.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByPnr(String pnr);
    Optional<Payment> findByProviderReference(String providerReference);
}
