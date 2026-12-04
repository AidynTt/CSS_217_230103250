package week14_practice.StructuralPatternsLab.task10;

interface PaymentGateway {
    String charge(String accountId, int amountCents);
    boolean refund(String transactionId);
}

class PaymentException extends RuntimeException {
    public PaymentException(String message) {
        super(message);
    }
}

class StripeSdk {

    public String createPayment(String accountId, int cents) {

        if (cents <= 0) {
            throw new IllegalArgumentException("Invalid Stripe amount");
        }

        System.out.println("Stripe account: " + accountId);
        System.out.println("Stripe amount: " + cents + " cents");

        return "STRIPE-001";
    }

    public int refundPayment(String transactionId) {
        System.out.println("Stripe refund: " + transactionId);

        return 200;
    }
}

class PayPalLegacy {

    public String makePayment(String accountId, double dollars) {

        if (dollars <= 0) {
            throw new IllegalStateException("Invalid PayPal amount");
        }

        System.out.println("PayPal account: " + accountId);
        System.out.printf("PayPal amount: $%.2f%n", dollars);

        return "PAYPAL-001";
    }

    public String cancelPayment(String transactionId) {
        System.out.println("PayPal refund: " + transactionId);

        return "SUCCESS";
    }
}

class StripeSdkAdapter implements PaymentGateway {
    private final StripeSdk stripe;

    public StripeSdkAdapter(StripeSdk stripe) {
        this.stripe = stripe;
    }

    public String charge(String accountId, int amountCents) {
        try {
            return stripe.createPayment(accountId, amountCents);

        } catch (IllegalArgumentException e) {
            throw new PaymentException(e.getMessage());
        }
    }

    public boolean refund(String transactionId) {
        try {
            return stripe.refundPayment(transactionId) == 200;

        } catch (IllegalArgumentException e) {
            throw new PaymentException(e.getMessage());
        }
    }
}

class PayPalLegacyAdapter implements PaymentGateway {
    private final PayPalLegacy paypal;

    public PayPalLegacyAdapter(PayPalLegacy paypal) {
        this.paypal = paypal;
    }

    public String charge(String accountId, int amountCents) {
        try {
            double dollars = amountCents / 100.0;

            return paypal.makePayment(accountId, dollars);

        } catch (IllegalStateException e) {
            throw new PaymentException(e.getMessage());
        }
    }

    public boolean refund(String transactionId) {
        try {
            return "SUCCESS".equals(
                paypal.cancelPayment(transactionId)
            );

        } catch (IllegalStateException e) {
            throw new PaymentException(e.getMessage());
        }
    }
}

public class Main {

    public static void processPayment(
            PaymentGateway gateway, String accountId, int amount) {

        try {
            String transactionId = gateway.charge(accountId, amount);

            System.out.println("Transaction ID: " + transactionId);
            System.out.println("Payment successful");

            boolean refunded = gateway.refund(transactionId);

            System.out.println("Refund successful: " + refunded);

        } catch (PaymentException e) {
            System.out.println("Payment error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        PaymentGateway stripe =
            new StripeSdkAdapter(new StripeSdk());

        PaymentGateway paypal =
            new PayPalLegacyAdapter(new PayPalLegacy());

        System.out.println("=== Stripe Payment ===");
        processPayment(stripe, "USER-101", 5000);

        System.out.println();

        System.out.println("=== PayPal Payment ===");
        processPayment(paypal, "USER-102", 5000);

        System.out.println();

        System.out.println("=== Invalid Payment Test ===");
        processPayment(stripe, "USER-103", -100);
        processPayment(paypal, "USER-104", -100);
    }
}