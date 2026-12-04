package week14_practice.StructuralPatternsLab.task07;

import java.util.List;

class Item {
    String name;
    double price;

    public Item(String name, double price) {
        this.name = name;
        this.price = price;
    }
}

interface CartCalculator {
    double calculateTotal(List<Item> items);
}

class BaseCartCalculator implements CartCalculator {

    public double calculateTotal(List<Item> items) {
        double total = 0;

        for (Item item : items) {
            total += item.price;
        }

        return total;
    }
}

abstract class CartDecorator implements CartCalculator {
    protected final CartCalculator calculator;

    public CartDecorator(CartCalculator calculator) {
        this.calculator = calculator;
    }
}

class PercentageCouponDecorator extends CartDecorator {
    private final double percentage;

    public PercentageCouponDecorator(
            CartCalculator calculator, double percentage) {
        super(calculator);
        this.percentage = percentage;
    }

    public double calculateTotal(List<Item> items) {
        double total = calculator.calculateTotal(items);

        return total * (1 - percentage / 100);
    }
}

class FlatVoucherDecorator extends CartDecorator {
    private final double discount;

    public FlatVoucherDecorator(
            CartCalculator calculator, double discount) {
        super(calculator);
        this.discount = discount;
    }

    public double calculateTotal(List<Item> items) {
        double total = calculator.calculateTotal(items);

        return Math.max(0, total - discount);
    }
}

class RegionalTaxDecorator extends CartDecorator {
    private final double taxRate;

    public RegionalTaxDecorator(
            CartCalculator calculator, double taxRate) {
        super(calculator);
        this.taxRate = taxRate;
    }

    public double calculateTotal(List<Item> items) {
        double total = calculator.calculateTotal(items);

        return total * (1 + taxRate / 100);
    }
}

class FreeShippingThresholdDecorator extends CartDecorator {
    private final CartCalculator discountedCalculator;
    private final double threshold;
    private final double shippingCost;

    public FreeShippingThresholdDecorator(
            CartCalculator calculator,
            CartCalculator discountedCalculator,
            double threshold,
            double shippingCost) {

        super(calculator);
        this.discountedCalculator = discountedCalculator;
        this.threshold = threshold;
        this.shippingCost = shippingCost;
    }

    public double calculateTotal(List<Item> items) {
        double subtotal =
            discountedCalculator.calculateTotal(items);

        double total = calculator.calculateTotal(items);

        if (subtotal >= threshold) {
            System.out.println("Shipping: FREE");
            return total;
        }

        System.out.printf("Shipping: $%.2f%n", shippingCost);

        return total + shippingCost;
    }
}

public class Main {
    public static void main(String[] args) {

        List<Item> items = List.of(
            new Item("Keyboard", 60),
            new Item("Mouse", 40),
            new Item("Headphones", 50)
        );

        CartCalculator base = new BaseCartCalculator();

        CartCalculator percentage =
            new PercentageCouponDecorator(base, 10);

        CartCalculator discounted =
            new FlatVoucherDecorator(percentage, 20);

        CartCalculator taxed =
            new RegionalTaxDecorator(discounted, 12);

        CartCalculator finalCart =
            new FreeShippingThresholdDecorator(
                taxed, discounted, 120, 10
            );

        System.out.println("=== Shopping Cart ===");

        for (Item item : items) {
            System.out.printf(
                "%s: $%.2f%n", item.name, item.price
            );
        }

        System.out.println();

        System.out.printf(
            "Original total: $%.2f%n",
            base.calculateTotal(items)
        );

        System.out.printf(
            "After 10%% coupon: $%.2f%n",
            percentage.calculateTotal(items)
        );

        System.out.printf(
            "After $20 voucher: $%.2f%n",
            discounted.calculateTotal(items)
        );

        System.out.printf(
            "After 12%% tax: $%.2f%n",
            taxed.calculateTotal(items)
        );

        double total = finalCart.calculateTotal(items);

        System.out.printf("Final total: $%.2f%n", total);

        System.out.println();
        System.out.println("=== Free Shipping Test ===");

        List<Item> largerCart = List.of(
            new Item("Monitor", 200)
        );

        System.out.printf(
            "Discounted subtotal: $%.2f%n",
            discounted.calculateTotal(largerCart)
        );

        System.out.printf(
            "Final total: $%.2f%n",
            finalCart.calculateTotal(largerCart)
        );
    }
}