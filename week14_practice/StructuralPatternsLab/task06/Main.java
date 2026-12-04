package week14_practice.StructuralPatternsLab.task06;

import java.util.HashMap;
import java.util.Map;

class Request {
    String url;
    Map<String, String> headers = new HashMap<>();

    public Request(String url) {
        this.url = url;
    }
}

interface HttpClient {
    String execute(Request request);
}

class TransientException extends RuntimeException {
    public TransientException(String message) {
        super(message);
    }
}

class CoreHttpClient implements HttpClient {
    private int attempts = 0;

    public String execute(Request request) {
        attempts++;

        System.out.println("Sending request to: " + request.url);
        System.out.println("Headers: " + request.headers);

        if (attempts <= 2) {
            throw new TransientException("503 Service Unavailable");
        }

        return "200 OK";
    }
}

abstract class HttpClientDecorator implements HttpClient {
    protected final HttpClient client;

    public HttpClientDecorator(HttpClient client) {
        this.client = client;
    }
}

class BearerAuthDecorator extends HttpClientDecorator {
    private final String token;

    public BearerAuthDecorator(HttpClient client, String token) {
        super(client);
        this.token = token;
    }

    public String execute(Request request) {
        request.headers.put("Authorization", "Bearer " + token);

        System.out.println("Authorization added");

        return client.execute(request);
    }
}

class RequestMetricsDecorator extends HttpClientDecorator {

    public RequestMetricsDecorator(HttpClient client) {
        super(client);
    }

    public String execute(Request request) {
        long start = System.nanoTime();

        try {
            return client.execute(request);
        } finally {
            long duration = System.nanoTime() - start;

            System.out.printf(
                "Request latency: %.2f ms%n",
                duration / 1_000_000.0
            );
        }
    }
}

class RetryBackoffDecorator extends HttpClientDecorator {
    private final int maxAttempts;

    public RetryBackoffDecorator(HttpClient client, int maxAttempts) {
        super(client);
        this.maxAttempts = maxAttempts;
    }

    public String execute(Request request) {
        long delay = 500;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            System.out.println("=== Attempt " + attempt + " ===");

            try {
                return client.execute(request);

            } catch (TransientException e) {

                System.out.println("Error: " + e.getMessage());

                if (attempt == maxAttempts) {
                    throw e;
                }

                System.out.println("Retrying in " + delay + " ms");

                try {
                    Thread.sleep(delay);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(ex);
                }

                delay *= 2;

                System.out.println();
            }
        }

        throw new IllegalStateException("No attempts available");
    }
}

public class Main {
    public static void main(String[] args) {

        HttpClient client = new RetryBackoffDecorator(
            new RequestMetricsDecorator(
                new BearerAuthDecorator(
                    new CoreHttpClient(),
                    "demo-token"
                )
            ),
            3
        );

        Request request = new Request(
            "https://api.example.com/users"
        );

        String response = client.execute(request);

        System.out.println();
        System.out.println("Final response: " + response);
    }
}