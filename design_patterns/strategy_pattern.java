package design_patterns;

public class strategy_pattern {
    public static void main(String[] args) {
        ShoppingCart cart = new ShoppingCart();
        cart.setPaymentStrategy(new CreditCardStrategy("Sahil", "test"));
        cart.checkout(100);
    }
}

// Interface for the strategy
interface PaymentStrategy {
    void pay(int amount);
}

// CreditCardStrategy impl
class CreditCardStrategy implements PaymentStrategy {
    private String cardNumber;
    private String cardHolderName;
    public CreditCardStrategy(String cardNumber, String cardHolderName) {
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
    }

    @Override
    public void pay(int amount) {
        System.out.println("Amount paid using card: " + amount);
    }
}

// ShoppingCart which has strategy
class ShoppingCart {
    private PaymentStrategy paymentStrategy;
    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }
    public void checkout(int amount) {
        if (paymentStrategy == null) {
            System.out.println("Please select a payment method before checkout!");
        } else {
            paymentStrategy.pay(amount);
        }
    }
}