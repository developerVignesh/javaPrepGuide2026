package interview_guide.code_samples.patterns;

/**
 * STRATEGY PATTERN: Payment Processing Example
 * Use Case: Supporting multiple payment gateways (Stripe, PayPal) without if-else bloat.
 */

// 1. Strategy Interface
public interface PaymentStrategy {
    void processPayment(double amount);
}

// 2. Concrete Strategy: Stripe
class StripePayment implements PaymentStrategy {
    @Override
    public void processPayment(double amount) {
        System.out.println("Processing $" + amount + " via Stripe SDK...");
    }
}

// 3. Concrete Strategy: PayPal
class PayPalPayment implements PaymentStrategy {
    @Override
    public void processPayment(double amount) {
        System.out.println("Processing $" + amount + " via PayPal API...");
    }
}

// 4. Context: The Checkout Service
class CheckoutService {
    private PaymentStrategy paymentStrategy;

    // Injected at runtime based on user selection
    public void setPaymentStrategy(PaymentStrategy strategy) {
        this.paymentStrategy = strategy;
    }

    public void checkout(double amount) {
        if (paymentStrategy == null) {
            throw new IllegalStateException("Payment method not selected!");
        }
        paymentStrategy.processPayment(amount);
    }
}

// 5. Usage
class Main {
    public static void main(String[] args) {
        CheckoutService checkoutService = new CheckoutService();

        // User chooses PayPal
        checkoutService.setPaymentStrategy(new PayPalPayment());
        checkoutService.checkout(150.00);

        // User switches to Stripe
        checkoutService.setPaymentStrategy(new StripePayment());
        checkoutService.checkout(50.00);
    }
}
