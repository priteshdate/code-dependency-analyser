abstract class BaseService {
    public void startService() {
        System.out.println("Service started");
    }
}

class PaymentService extends BaseService {

    private UserRepository userRepository;

    public UserService getUserService() {
        return null;
    }

    public void processPayment(UserService userService) {
        System.out.println("Payment processed");
    }
}