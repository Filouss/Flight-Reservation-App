package flightSearch.rest;

import flightSearch.model.Payment;
import flightSearch.model.User;
import flightSearch.model.UserRole;
import flightSearch.security.model.UserDetails;
import flightSearch.service.PaymentService;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@PreAuthorize("hasRole('ROLE_CUSTOMER')")
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    private boolean isAdminOrOwner(User userPrincipal, User owner) {
        return userPrincipal.getRole() == UserRole.ROLE_ADMIN || userPrincipal.getId().equals(owner.getId());
    }

    @PostMapping("/{paymentId}/process")
    public ResponseEntity<Payment> processPayment(@PathVariable @Min(1) Integer paymentId, @AuthenticationPrincipal UserDetails userPrincipal) {
        Payment payment = paymentService.findById(paymentId);

        if (!isAdminOrOwner(userPrincipal.getUser(), payment.getReservation().getUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Payment processedPayment = paymentService.processPayment(paymentId);
        return ResponseEntity.ok(processedPayment);
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<Payment> refundPayment(@PathVariable @Min(1) Integer paymentId, @AuthenticationPrincipal UserDetails userPrincipal) {
        Payment payment = paymentService.findById(paymentId);

        if (!isAdminOrOwner(userPrincipal.getUser(), payment.getReservation().getUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Payment refundedPayment = paymentService.refundPayment(paymentId);
        return ResponseEntity.ok(refundedPayment);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment> getPayment(@PathVariable @Min(1) Integer paymentId, @AuthenticationPrincipal UserDetails userPrincipal) {
        Payment payment = paymentService.findById(paymentId);
        if (!isAdminOrOwner(userPrincipal.getUser(), payment.getReservation().getUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(payment);
    }


}
