package re.dgnl.hackthon_it212.src.security;

package re.dgnl.hackthon_it212.src.refactoring;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import re.dgnl.hackthon_it212.src.refactoring.dto.PaymentRequest;
import re.dgnl.hackthon_it212.src.refactoring.strategy.*;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final List<VoucherStrategy> voucherStrategies;
    private final List<PaymentProcessor> paymentProcessors;
    private final NotificationService notificationService;

    public Order checkout(Cart cart, User user, String paymentMethod, String voucherCode) {
        // Validate user
        if (user.getStatus() != 1) {
            throw new RuntimeException("User locked");
        }

        // Tính tổng tiền
        double subtotal = calculateSubtotal(cart);

        // Áp dụng voucher
        double finalTotal = applyVoucher(subtotal, voucherCode);

        // Xử lý thanh toán
        PaymentProcessor paymentProcessor = findPaymentProcessor(paymentMethod);
        paymentProcessor.process(new PaymentRequest(cart, user, finalTotal));

        // Tạo Order
        Order order = new Order(user, finalTotal, paymentProcessor.getPaymentStatus());

        // Gửi thông báo
        notificationService.sendOrderConfirmation(user, order);

        return order;
    }

    private double calculateSubtotal(Cart cart) {
        double total = 0;
        for (Item i : cart.getItems()) {
            total += i.getPrice() * i.getQuantity();
        }
        return total;
    }

    private double applyVoucher(double subtotal, String voucherCode) {
        if (voucherCode == null) {
            return subtotal;
        }

        return voucherStrategies.stream()
                .filter(strategy -> strategy.supports(voucherCode))
                .findFirst()
                .map(strategy -> strategy.applyDiscount(subtotal, voucherCode))
                .orElse(subtotal);
    }

    private PaymentProcessor findPaymentProcessor(String paymentMethod) {
        return paymentProcessors.stream()
                .filter(processor -> processor.supports(paymentMethod))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Payment method not supported: " + paymentMethod));
    }
}
