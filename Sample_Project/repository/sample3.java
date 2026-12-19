class UserRepository {

    private UserService userService;

    public PaymentService getPaymentService() {
        return null;
    }

    public void saveUser(UserService service) {
        System.out.println("User saved");
    }
}