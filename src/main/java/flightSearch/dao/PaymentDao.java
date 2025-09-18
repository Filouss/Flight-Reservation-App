package flightSearch.dao;

import flightSearch.model.Payment;
import flightSearch.model.PaymentStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class PaymentDao extends BaseDao<Payment> {
    public PaymentDao() {
        super(Payment.class);
    }

    public List<Payment> findByReservationId(Integer reservationId) {
        Objects.requireNonNull(reservationId);
        return em.createQuery("SELECT p FROM Payment p WHERE p.reservation.id = :reservationId", Payment.class)
                .setParameter("reservationId", reservationId)
                .getResultList();
    }

    public List<Payment> findByStatus(PaymentStatus status) {
        Objects.requireNonNull(status);
        return em.createQuery("SELECT p FROM Payment p WHERE p.paymentStatus = :status", Payment.class)
                .setParameter("status", status)
                .getResultList();
    }
}
