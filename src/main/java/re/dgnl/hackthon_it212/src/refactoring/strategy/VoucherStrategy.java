package re.dgnl.hackthon_it212.src.refactoring.strategy;

public interface VoucherStrategy {
    boolean supports(String voucherCode);
    double applyDiscount(double subtotal, String voucherCode);
}