package week14_practice.StructuralPatternsLab.task01;

interface Beverage {
    String getDescription();
    double getCost();
}

class HouseBlend implements Beverage {
    public String getDescription() {
        return "House Blend";
    }

    public double getCost() {
        return 2.00;
    }
}

class DarkRoast implements Beverage {
    public String getDescription() {
        return "Dark Roast";
    }

    public double getCost() {
        return 3.00;
    }
}

abstract class CondimentDecorator implements Beverage {
    protected Beverage beverage;

    public CondimentDecorator(Beverage beverage) {
        this.beverage = beverage;
    }
}

class SteamedMilk extends CondimentDecorator {
    public SteamedMilk(Beverage beverage) {
        super(beverage);
    }

    public String getDescription() {
        return beverage.getDescription() + ", Steamed Milk";
    }

    public double getCost() {
        return beverage.getCost() + 0.50;
    }
}

class CaramelDrizzle extends CondimentDecorator {
    public CaramelDrizzle(Beverage beverage) {
        super(beverage);
    }

    public String getDescription() {
        return beverage.getDescription() + ", Caramel";
    }

    public double getCost() {
        return beverage.getCost() + 0.75;
    }
}

class WhippedCream extends CondimentDecorator {
    public WhippedCream(Beverage beverage) {
        super(beverage);
    }

    public String getDescription() {
        return beverage.getDescription() + ", Whipped Cream";
    }

    public double getCost() {
        return beverage.getCost() + 0.60;
    }
}

public class Main {
    public static void main(String[] args) {

        Beverage order1 = new HouseBlend();
        order1 = new SteamedMilk(order1);
        order1 = new CaramelDrizzle(order1);

        System.out.println("Order 1: " + order1.getDescription());
        System.out.printf("Total: $%.2f%n", order1.getCost());

        System.out.println();

        Beverage order2 = new DarkRoast();
        order2 = new SteamedMilk(order2);
        order2 = new CaramelDrizzle(order2);
        order2 = new WhippedCream(order2);

        System.out.println("Order 2: " + order2.getDescription());
        System.out.printf("Total: $%.2f%n", order2.getCost());
    }
}