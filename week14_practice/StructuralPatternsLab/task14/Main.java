package week14_practice.StructuralPatternsLab.task14;

import java.util.*;

class FilterPredicate {
    final String field;
    final String value;

    public FilterPredicate(String field, String value) {
        this.field = field;
        this.value = value;
    }
}

class Product {
    final String id;
    final String name;
    final String category;
    final List<String> tags;

    public Product(String id, String name,
                   String category, List<String> tags) {

        this.id = id;
        this.name = name;
        this.category = category;
        this.tags = tags;
    }

    public String toString() {
        return id + " | " + name + " | " +
               category + " | Tags: " + tags;
    }
}

class QueryResult {
    final List<Product> products;
    final String nextCursor;

    public QueryResult(List<Product> products, String nextCursor) {
        this.products = products;
        this.nextCursor = nextCursor;
    }
}

interface RepositoryQueryInterface {
    QueryResult query(FilterPredicate filter,
                      int pageSize, String cursor);
}

class DocumentPage {
    final List<Map<String, Object>> documents;
    final String nextCursor;

    public DocumentPage(List<Map<String, Object>> documents,
                        String nextCursor) {

        this.documents = documents;
        this.nextCursor = nextCursor;
    }
}

class NoSqlDocumentDriver {

    private final List<Map<String, Object>> documents = List.of(
        Map.of(
            "_id", "P001",
            "name", "Laptop",
            "category", "Electronics",
            "tags", List.of(
                List.of("computer", "portable"),
                List.of("technology")
            )
        ),
        Map.of(
            "_id", "P002",
            "name", "Phone",
            "category", "Electronics",
            "tags", List.of(
                List.of("mobile"),
                List.of("smart", "portable")
            )
        ),
        Map.of(
            "_id", "P003",
            "name", "Keyboard",
            "category", "Electronics",
            "tags", List.of(
                List.of("accessory", "computer")
            )
        ),
        Map.of(
            "_id", "P004",
            "name", "Chair",
            "category", "Furniture",
            "tags", List.of(
                List.of("office", "comfort")
            )
        )
    );

    public DocumentPage find(
            Map<String, String> criteria,
            int limit, String cursor) {

        List<Map<String, Object>> filtered = new ArrayList<>();

        for (Map<String, Object> document : documents) {

            boolean matches = true;

            for (Map.Entry<String, String> entry :
                    criteria.entrySet()) {

                if (!entry.getValue().equals(
                        document.get(entry.getKey()))) {

                    matches = false;
                    break;
                }
            }

            if (matches) {
                filtered.add(document);
            }
        }

        int start = cursor == null
            ? 0
            : Integer.parseInt(cursor);

        if (limit <= 0 || start < 0 || start > filtered.size()) {
            throw new IllegalArgumentException(
                "Invalid pagination parameters"
            );
        }

        int end = start + Math.min(
            limit, filtered.size() - start
        );

        String nextCursor = end < filtered.size()
            ? String.valueOf(end)
            : null;

        return new DocumentPage(
            filtered.subList(start, end),
            nextCursor
        );
    }
}

class NoSqlQueryAdapter implements RepositoryQueryInterface {

    private final NoSqlDocumentDriver driver;

    public NoSqlQueryAdapter(NoSqlDocumentDriver driver) {
        this.driver = driver;
    }

    private void flattenTags(Object value, List<String> result) {

        if (value instanceof List<?> list) {

            for (Object item : list) {
                flattenTags(item, result);
            }

        } else if (value instanceof String tag) {
            result.add(tag);
        }
    }

    private Product convertDocument(Map<String, Object> document) {

        List<String> tags = new ArrayList<>();

        flattenTags(document.get("tags"), tags);

        return new Product(
            (String) document.get("_id"),
            (String) document.get("name"),
            (String) document.get("category"),
            tags
        );
    }

    public QueryResult query(FilterPredicate filter,
                             int pageSize, String cursor) {

        String field = filter.field.equals("id")
            ? "_id"
            : filter.field;

        Map<String, String> criteria = Map.of(
            field, filter.value
        );

        DocumentPage page = driver.find(
            criteria, pageSize, cursor
        );

        List<Product> products = new ArrayList<>();

        for (Map<String, Object> document : page.documents) {
            products.add(convertDocument(document));
        }

        return new QueryResult(
            products, page.nextCursor
        );
    }
}

public class Main {

    public static void printPage(QueryResult result) {

        for (Product product : result.products) {
            System.out.println(product);
        }

        System.out.println(
            "Next cursor: " + result.nextCursor
        );
    }

    public static void main(String[] args) {

        RepositoryQueryInterface repository =
            new NoSqlQueryAdapter(
                new NoSqlDocumentDriver()
            );

        FilterPredicate filter =
            new FilterPredicate("category", "Electronics");

        System.out.println("=== Electronics: Page 1 ===");

        QueryResult page1 = repository.query(
            filter, 2, null
        );

        printPage(page1);

        System.out.println();

        System.out.println("=== Electronics: Page 2 ===");

        QueryResult page2 = repository.query(
            filter, 2, page1.nextCursor
        );

        printPage(page2);

        System.out.println();

        System.out.println("=== Search by ID ===");

        QueryResult search = repository.query(
            new FilterPredicate("id", "P004"),
            2,
            null
        );

        printPage(search);
    }
}