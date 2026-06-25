package re.dgnl.hackthon_it212.src.refactoring.strategy;

public interface PaymentProcessor {
    boolean supports(String paymentMethod);
    void process(PaymentRequest request);
    String getPaymentStatus();
}