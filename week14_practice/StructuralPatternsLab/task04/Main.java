package week14_practice.StructuralPatternsLab.task04;

interface Notifier {
    void send(String alertMessage);
}

class InAppNotifier implements Notifier {

    public void send(String alertMessage) {
        System.out.println("In-App: " + alertMessage);
    }
}

abstract class NotifierDecorator implements Notifier {
    protected final Notifier notifier;

    public NotifierDecorator(Notifier notifier) {
        this.notifier = notifier;
    }
}

class EmailNotifierDecorator extends NotifierDecorator {

    public EmailNotifierDecorator(Notifier notifier) {
        super(notifier);
    }

    public void send(String alertMessage) {
        notifier.send(alertMessage);
        System.out.println("Email: " + alertMessage);
    }
}

class SmsNotifierDecorator extends NotifierDecorator {

    public SmsNotifierDecorator(Notifier notifier) {
        super(notifier);
    }

    public void send(String alertMessage) {
        notifier.send(alertMessage);
        System.out.println("SMS: " + alertMessage);
    }
}

class SlackWebhookDecorator extends NotifierDecorator {

    public SlackWebhookDecorator(Notifier notifier) {
        super(notifier);
    }

    public void send(String alertMessage) {
        notifier.send(alertMessage);
        System.out.println("Slack: " + alertMessage);
    }
}

public class Main {
    public static void main(String[] args) {

        System.out.println("=== Low Severity ===");

        Notifier low = new InAppNotifier();
        low.send("New system update available");

        System.out.println();

        System.out.println("=== Medium Severity ===");

        Notifier medium = new EmailNotifierDecorator(
            new InAppNotifier()
        );

        medium.send("High CPU usage detected");

        System.out.println();

        System.out.println("=== Critical Severity ===");

        Notifier critical = new SlackWebhookDecorator(
            new SmsNotifierDecorator(
                new EmailNotifierDecorator(
                    new InAppNotifier()
                )
            )
        );

        critical.send("Server is down!");
    }
}
