interface NotificationService {
    void sendNotification(String message);
}

class UserService implements NotificationService {

    private UserRepository userRepository;
    private PaymentService paymentService;

    public PaymentService makePayment(
            UserRepository repository,
            PaymentService payment
    ) {
        return payment;
    }

    public void sendNotification(String message) {
        System.out.println(message);
    }
}