package flightSearch.service;

import flightSearch.dao.PaymentDao;
import flightSearch.exception.ResourceNotFoundException;
import flightSearch.model.Payment;
import flightSearch.model.PaymentStatus;
import flightSearch.model.Reservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentService {

    private final PaymentDao paymentDao;

    @Autowired
    public PaymentService(PaymentDao paymentDao) {
        this.paymentDao = paymentDao;
    }

    public Payment createPayment(Reservation reservation, double totalPrice) {
        Payment payment = new Payment();
        payment.setReservation(reservation);
        payment.setPrice(totalPrice);
        payment.setPaymentStatus(PaymentStatus.PENDING);
        paymentDao.persist(payment);
        return payment;
    }

    public Payment processPayment(Integer paymentId) {
        Payment payment = paymentDao.findById(paymentId);
        if (payment == null) {
            throw new ResourceNotFoundException("Payment not found: " + paymentId);
        }
        payment.setPaymentStatus(PaymentStatus.PAID);
        return paymentDao.update(payment);
    }

    public Payment refundPayment(Integer paymentId) {
        Payment payment = paymentDao.findById(paymentId);
        if (payment == null) {
            throw new ResourceNotFoundException("Payment not found: " + paymentId);
        }
        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        paymentDao.update(payment);
        return payment;
    }

    public void updatePaymentPrice(Integer paymentId, double newPrice) {
        Payment payment = paymentDao.findById(paymentId);
        if (payment == null) {
            throw new ResourceNotFoundException("Payment not found: " + paymentId);
        }
        payment.setPrice(newPrice);
        paymentDao.update(payment);
    }

    public void adjustPaymentForReschedule(Reservation reservation, double newTotalPrice) {
        Payment currentPayment = reservation.getPayment();
        if (currentPayment == null) {
            throw new IllegalStateException("Reservation has no payment to adjust.");
        }

        double oldTotalPrice = currentPayment.getPrice();
        double difference = newTotalPrice - oldTotalPrice;

        if (difference > 0) {
            currentPayment.setPrice(currentPayment.getPrice() + difference);
            currentPayment.setPaymentStatus(PaymentStatus.PENDING);
            paymentDao.update(currentPayment);

        } else if (difference < 0) {
            currentPayment.setPaymentStatus(PaymentStatus.REFUNDED);
            currentPayment.setPrice(oldTotalPrice);
            paymentDao.update(currentPayment);

        } else {

            currentPayment.setPaymentStatus(PaymentStatus.PAID);
            currentPayment.setPrice(newTotalPrice);
            paymentDao.update(currentPayment);
        }
    }

    /**
     * Find a Payment by its ID.
     *
     * @param paymentId The ID of the payment to retrieve.
     * @return The Payment entity.
     * @throws ResourceNotFoundException If no payment is found with the given ID.
     */
    public Payment findById(Integer paymentId) {
        Payment payment = paymentDao.findById(paymentId);
        if (payment == null) {
            throw new ResourceNotFoundException("Payment not found with ID: " + paymentId);
        }
        return payment;
    }
}
