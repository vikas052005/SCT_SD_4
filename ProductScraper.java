import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class ProductScraper {
    public static void main(String[] args) {
        String url = "http://www.example-ecommerce.com/products";
        List<Product> products = new ArrayList<>();
        try {
            Document doc = Jsoup.connect(url)
                                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                                .timeout(10000)
                                .get();
            Elements productCards = doc.select(".product-card");
            if (productCards.isEmpty()) {
                System.out.println("No product containers found. Check the CSS selector '.product-card'.");
            }
            for (Element card : productCards) {
                String name = extractSafeText(card, ".product-name");
                String price = extractSafeText(card, ".product-price");
                String rating = extractSafeText(card, ".product-rating");
                products.add(new Product(name, price, rating));
            }
            saveToCsv(products, "products.csv");
            System.out.println("Data successfully saved to products.csv");
        } catch (IOException e) {
            System.err.println("Error fetching the URL or writing to file: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private static String extractSafeText(Element parent, String selector) {
        Element element = parent.selectFirst(selector);
        return (element != null) ? element.text().trim() : "N/A";
    }
    private static void saveToCsv(List<Product> products, String fileName) throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.append("Name,Price,Rating\n");
            for (Product product : products) {
                String escapedName = product.getName().replace("\"", "\"\"");
                String escapedPrice = product.getPrice().replace("\"", "\"\"");
                String escapedRating = product.getRating().replace("\"", "\"\"");
                writer.append(String.format("\"%s\",\"%s\",\"%s\"\n",
                    escapedName, escapedPrice, escapedRating));
            }
        }
    }
}
class Product {
    private final String name;
    private final String price;
    private final String rating;
    public Product(String name, String price, String rating) {
        this.name = name;
        this.price = price;
        this.rating = rating;
    }
    public String getName() { return name; }
    public String getPrice() { return price; }
    public String getRating() { return rating; }
}