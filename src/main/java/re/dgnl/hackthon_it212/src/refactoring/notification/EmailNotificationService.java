package re.dgnl.hackthon_it212.src.refactoring.notification;


import org.springframework.stereotype.Component;
import re.dgnl.hackthon_it212.src.refactoring.Order;
import re.dgnl.hackthon_it212.src.refactoring.User;
import re.dgnl.hackthon_it212.src.refactoring.strategy.NotificationService;

@Component
public class EmailNotificationService implements NotificationService {

    @Override
    public void sendOrderConfirmation(User user, Order order) {
        System.out.println("Sending email to " + user.getEmail() + " about order details...");
    }
}