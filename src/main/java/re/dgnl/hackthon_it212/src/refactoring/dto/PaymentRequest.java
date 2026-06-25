package re.dgnl.hackthon_it212.src.refactoring.dto;

import re.dgnl.hackthon_it212.src.refactoring.Cart;
import re.dgnl.hackthon_it212.src.refactoring.User;

public class PaymentRequest {
    private final Cart cart;
    private final User user;
    private final double amount;

    public PaymentRequest(Cart cart, User user, double amount) {
        this.cart = cart;
        this.user = user;
        this.amount = amount;
    }

    public String getOrderId() {
        return "ORDER-" + System.currentTimeMillis();
    }

    public Cart getCart() { return cart; }
    public User getUser() { return user; }
    public double getAmount() { return amount; }
}
