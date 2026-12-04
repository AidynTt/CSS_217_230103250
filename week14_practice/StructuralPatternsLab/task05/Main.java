package week14_practice.StructuralPatternsLab.task05;

interface Combatant {
    int getAttackPower();
    int getDefenseRating();
}

class BaseWarrior implements Combatant {

    public int getAttackPower() {
        return 20;
    }

    public int getDefenseRating() {
        return 10;
    }
}

abstract class CombatantDecorator implements Combatant {
    protected final Combatant combatant;

    public CombatantDecorator(Combatant combatant) {
        this.combatant = combatant;
    }
}

class SteelArmorDecorator extends CombatantDecorator {

    public SteelArmorDecorator(Combatant combatant) {
        super(combatant);
    }

    public int getAttackPower() {
        return combatant.getAttackPower();
    }

    public int getDefenseRating() {
        return combatant.getDefenseRating() + 15;
    }
}

class FlamingSwordDecorator extends CombatantDecorator {

    public FlamingSwordDecorator(Combatant combatant) {
        super(combatant);
    }

    public int getAttackPower() {
        return combatant.getAttackPower() + 25;
    }

    public int getDefenseRating() {
        return combatant.getDefenseRating();
    }
}

class TemporaryShieldSpell extends CombatantDecorator {

    public TemporaryShieldSpell(Combatant combatant) {
        super(combatant);
    }

    public int getAttackPower() {
        return combatant.getAttackPower();
    }

    public int getDefenseRating() {
        return combatant.getDefenseRating() + 30;
    }

    public Combatant removeShield() {
        return combatant;
    }
}

public class Main {

    public static void printStats(String title, Combatant warrior) {
        System.out.println("=== " + title + " ===");
        System.out.println("Attack: " + warrior.getAttackPower());
        System.out.println("Defense: " + warrior.getDefenseRating());
        System.out.println();
    }

    public static void main(String[] args) {

        Combatant warrior = new BaseWarrior();
        printStats("Base Warrior", warrior);

        warrior = new SteelArmorDecorator(warrior);
        printStats("Steel Armor Equipped", warrior);

        warrior = new FlamingSwordDecorator(warrior);
        printStats("Flaming Sword Equipped", warrior);

        TemporaryShieldSpell shield =
            new TemporaryShieldSpell(warrior);

        printStats("Temporary Shield Activated", shield);

        warrior = shield.removeShield();

        printStats("Temporary Shield Removed", warrior);
    }
}
