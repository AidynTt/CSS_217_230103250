package week14_practice.StructuralPatternsLab.task11;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

interface JsonAnalyticsConsumer {
    String getJsonEvent();
}

class XmlStockTicker {
    private final String xml;

    public XmlStockTicker(String xml) {
        this.xml = xml;
    }

    public String getXmlFeed() {
        return xml;
    }
}

class XmlFeedAdapter implements JsonAnalyticsConsumer {
    private final XmlStockTicker ticker;

    public XmlFeedAdapter(XmlStockTicker ticker) {
        this.ticker = ticker;
    }

    private String getText(Element element, String tag) {
        NodeList nodes = element.getElementsByTagName(tag);

        if (nodes.getLength() == 0) {
            return "Unknown";
        }

        return nodes.item(0).getTextContent();
    }

    private String quote(String value) {
        return "\"" + value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t") + "\"";
    }

    public String getJsonEvent() {
        try {
            String xml = ticker.getXmlFeed();

            DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

            factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
            );

            Document document = factory.newDocumentBuilder()
                .parse(new ByteArrayInputStream(
                    xml.getBytes(StandardCharsets.UTF_8)
                ));

            Element stock = document.getDocumentElement();

            String symbol = stock.getAttribute("symbol");
            String company = getText(stock, "company");

            Element priceElement = (Element)
                stock.getElementsByTagName("price").item(0);

            double price = Double.parseDouble(
                priceElement.getTextContent()
            );

            String currency =
                priceElement.getAttribute("currency");

            String exchange = getText(stock, "exchange");

            return "{\n" +
                "  \"symbol\": " + quote(symbol) + ",\n" +
                "  \"company\": " + quote(company) + ",\n" +
                "  \"price\": {\n" +
                "    \"value\": " + price + ",\n" +
                "    \"currency\": " + quote(currency) + "\n" +
                "  },\n" +
                "  \"exchange\": " + quote(exchange) + "\n" +
                "}";

        } catch (Exception e) {
            throw new RuntimeException(
                "XML conversion failed", e
            );
        }
    }
}

class AnalyticsDashboard {

    public void display(JsonAnalyticsConsumer consumer) {
        System.out.println(consumer.getJsonEvent());
    }
}

public class Main {
    public static void main(String[] args) {

        String xml1 = """
            <stock symbol="AAPL">
                <company>Apple</company>
                <price currency="USD">195.50</price>
                <exchange>NASDAQ</exchange>
            </stock>
            """;

        String xml2 = """
            <stock symbol="TSLA">
                <company>Tesla</company>
                <price currency="USD">250.75</price>
            </stock>
            """;

        AnalyticsDashboard dashboard =
            new AnalyticsDashboard();

        System.out.println("=== Complete XML Feed ===");

        JsonAnalyticsConsumer adapter1 =
            new XmlFeedAdapter(new XmlStockTicker(xml1));

        dashboard.display(adapter1);

        System.out.println();

        System.out.println("=== Missing Optional Node ===");

        JsonAnalyticsConsumer adapter2 =
            new XmlFeedAdapter(new XmlStockTicker(xml2));

        dashboard.display(adapter2);
    }
}