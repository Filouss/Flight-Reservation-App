package flightSearch.service;

import flightSearch.dao.PaymentDao;
import flightSearch.exception.ResourceNotFoundException;
import flightSearch.model.Payment;
import flightSearch.model.PaymentStatus;
import flightSearch.model.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    @Mock
    private PaymentDao paymentDao;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * @test Verifies that the `createPayment` method persists a new payment with the correct details.
     */
    @Test
    void createPayment_ShouldPersistNewPayment() {
        Reservation reservation = mock(Reservation.class);
        when(reservation.getId()).thenReturn(123);

        Payment payment = paymentService.createPayment(reservation, 250.0);
        assertNotNull(payment);
        assertEquals(PaymentStatus.PENDING, payment.getPaymentStatus());
        assertEquals(250.0, payment.getPrice());
        verify(paymentDao).persist(payment);
    }

    /**
     * @test Ensures that the `processPayment` method updates the payment status to PAID.
     */
    @Test
    void processPayment_ShouldMarkAsPaid() {
        Payment existing = new Payment();
        existing.setId(100);
        existing.setPaymentStatus(PaymentStatus.PENDING);
        when(paymentDao.findById(100)).thenReturn(existing);

        when(paymentDao.update(existing)).thenReturn(existing);

        Payment updated = paymentService.processPayment(100);

        assertNotNull(updated, "Returned Payment object should not be null");
        assertEquals(PaymentStatus.PAID, updated.getPaymentStatus());
        verify(paymentDao).update(existing);
    }

    /**
     * @test Ensures that the `processPayment` method throws a `ResourceNotFoundException`
     * if the payment is not found.
     */
    @Test
    void processPayment_ThrowsIfNotFound() {
        when(paymentDao.findById(999)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () ->
                paymentService.processPayment(999)
        );
        verify(paymentDao, never()).update(any());
    }

    /**
     * @test Verifies that the `refundPayment` method updates the payment status to REFUNDED.
     */
    @Test
    void refundPayment_ShouldMarkAsRefunded() {
        Payment existing = new Payment();
        existing.setPaymentStatus(PaymentStatus.PAID);

        when(paymentDao.findById(10)).thenReturn(existing);

        Payment updated = paymentService.refundPayment(10);
        assertEquals(PaymentStatus.REFUNDED, updated.getPaymentStatus());
        verify(paymentDao).update(existing);
    }

    /**
     * @test Ensures that the `refundPayment` method throws a `ResourceNotFoundException`
     * if the payment is not found.
     */
    @Test
    void refundPayment_ThrowsIfNotFound() {
        when(paymentDao.findById(333)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () ->
                paymentService.refundPayment(333)
        );
        verify(paymentDao, never()).update(any());
    }

    /**
     * @test Verifies that the `updatePaymentPrice` method updates the payment price.
     */
    @Test
    void updatePaymentPrice_ShouldUpdatePrice() {
        Payment existing = new Payment();
        existing.setPrice(100.0);
        when(paymentDao.findById(1)).thenReturn(existing);

        paymentService.updatePaymentPrice(1, 150.0);
        verify(paymentDao).update(existing);
        assertEquals(150.0, existing.getPrice());
    }

    /**
     * @test Ensures that the `updatePaymentPrice` method throws a `ResourceNotFoundException`
     * if the payment is not found.
     */
    @Test
    void updatePaymentPrice_ThrowsIfNotFound() {
        when(paymentDao.findById(99)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () ->
                paymentService.updatePaymentPrice(99, 200.0)
        );
        verify(paymentDao, never()).update(any());
    }

    /**
     * @test Verifies that `adjustPaymentForReschedule` refunds the existing payment
     * if the price difference is negative.
     */
    @Test
    void adjustPaymentForReschedule_ShouldHandleNegativeDifference() {
        Reservation reservation = mock(Reservation.class);
        Payment currentPayment = new Payment();
        currentPayment.setPrice(500.0);
        currentPayment.setPaymentStatus(PaymentStatus.PAID);

        when(reservation.getPayment()).thenReturn(currentPayment);

        paymentService.adjustPaymentForReschedule(reservation, 300.0);
        assertEquals(PaymentStatus.REFUNDED, currentPayment.getPaymentStatus());
        verify(paymentDao).update(currentPayment);
    }

    /**
     * @test Ensures that `adjustPaymentForReschedule` keeps the payment status as PAID
     * if there is no price difference.
     */
    @Test
    void adjustPaymentForReschedule_ShouldKeepPaidIfDifferenceZero() {
        Reservation reservation = mock(Reservation.class);
        Payment currentPayment = new Payment();
        currentPayment.setPrice(300.0);
        currentPayment.setPaymentStatus(PaymentStatus.PAID);

        when(reservation.getPayment()).thenReturn(currentPayment);

        paymentService.adjustPaymentForReschedule(reservation, 300.0);
        assertEquals(PaymentStatus.PAID, currentPayment.getPaymentStatus());
        verify(paymentDao).update(currentPayment);
    }

    /**
     * @test Ensures that the `findById` method throws a `ResourceNotFoundException`
     * if the payment is not found.
     */
    @Test
    void findById_ThrowsIfPaymentNotFound() {
        when(paymentDao.findById(888)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () ->
                paymentService.findById(888)
        );
    }

    /**
     * @test Verifies that the `findById` method returns the payment if it is found.
     */
    @Test
    void findById_ReturnsPaymentIfFound() {
        Payment payment = new Payment();
        payment.setId(77);
        when(paymentDao.findById(77)).thenReturn(payment);

        Payment found = paymentService.findById(77);
        assertEquals(77, found.getId());
    }

}
