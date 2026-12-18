package com.medicare.store.service;

import com.medicare.store.model.Payment;
import com.medicare.store.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId).orElse(null);
    }

    public Payment savePayment(Payment payment) {
        payment.setPaymentDate(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    public void updatePaymentStatus(Long paymentId, String status) {
        paymentRepository.findById(paymentId).ifPresent(p -> {
            p.setStatus(status);
            paymentRepository.save(p);
        });
    }

    public void deletePayment(Long id) {
        paymentRepository.deleteById(id);
    }
}
