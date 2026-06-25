package re.dgnl.hackthon_it212.src.refactoring.strategy;

import org.springframework.stereotype.Component;

@Component
public class FreeShipVoucherStrategy implements VoucherStrategy {

    @Override
    public boolean supports(String voucherCode) {
        return voucherCode != null && voucherCode.startsWith("FREESHIP");
    }

    @Override
    public double applyDiscount(double subtotal, String voucherCode) {
        return subtotal - 30000;
    }
}