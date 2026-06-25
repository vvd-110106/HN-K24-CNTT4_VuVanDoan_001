package re.dgnl.hackthon_it212.src.refactoring.strategy;

import org.springframework.stereotype.Component;

@Component
public class VipVoucherStrategy implements VoucherStrategy {

    @Override
    public boolean supports(String voucherCode) {
        return voucherCode != null && voucherCode.startsWith("VIP");
    }

    @Override
    public double applyDiscount(double subtotal, String voucherCode) {
        return subtotal * 0.8;
    }
}
