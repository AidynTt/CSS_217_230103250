package week14_practice.StructuralPatternsLab.task02;

interface TextComponent {
    String render();
}

class PlainText implements TextComponent {
    private String text;

    public PlainText(String text) {
        this.text = text;
    }

    public String render() {
        return text;
    }
}

class BoldDecorator implements TextComponent {
    private TextComponent component;

    public BoldDecorator(TextComponent component) {
        this.component = component;
    }

    public String render() {
        return "<b>" + component.render() + "</b>";
    }
}

class ItalicDecorator implements TextComponent {
    private TextComponent component;

    public ItalicDecorator(TextComponent component) {
        this.component = component;
    }

    public String render() {
        return "<i>" + component.render() + "</i>";
    }
}

class UpperCaseDecorator implements TextComponent {
    private TextComponent component;

    public UpperCaseDecorator(TextComponent component) {
        this.component = component;
    }

    public String render() {
        return component.render().toUpperCase();
    }
}

public class Main {
    public static void main(String[] args) {

        TextComponent text = new PlainText("Hello World");

        TextComponent formatted1 =
            new BoldDecorator(
                new ItalicDecorator(
                    new UpperCaseDecorator(text)
                )
            );

        TextComponent formatted2 =
            new ItalicDecorator(
                new BoldDecorator(
                    new UpperCaseDecorator(text)
                )
            );

        System.out.println("Original: " + text.render());
        System.out.println("Format 1: " + formatted1.render());
        System.out.println("Format 2: " + formatted2.render());
    }
}