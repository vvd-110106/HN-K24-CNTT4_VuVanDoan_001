package re.dgnl.hackthon_it212.src.refactoring.strategy;

import org.springframework.stereotype.Component;

@Component
public class VnPayPaymentProcessor implements PaymentProcessor {

    @Override
    public boolean supports(String paymentMethod) {
        return "VNPAY".equals(paymentMethod);
    }

    @Override
    public void process(PaymentRequest request) {
        System.out.println("Connecting to VNPay API for order: " + request.getOrderId());
    }

    @Override
    public String getPaymentStatus() {
        return "SUCCESS";
    }
}
