import java.util.ArrayList;
import java.util.HashMap;

public class Product {
    private String styleKey;
    private String name;
    private ArrayList<String> colors;
    private ArrayList<String> SKUPatterns;
    private ArrayList<Long> ean;
    private ArrayList<String> sizes;
    private String[] prices;
    private HashMap<String, String> productInfo;
    private final Category category;

    public Product(String styleKey, Category category) {
        this.styleKey = styleKey;
        this.category = category;
        productInfo = new HashMap<>();
    }

    public void setProductInfo(String key, String value) {
        productInfo.put(key, value);
    }

    public String getInfo(String key) {
        return productInfo.get(key);
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStyleKey(String styleKey) {
        this.styleKey = styleKey;
    }

    public void setColors(ArrayList<String> colors) {
        this.colors = colors;
    }

    public void setSKUPatterns(ArrayList<String> SKUPatterns) {
        this.SKUPatterns = SKUPatterns;
    }

    public void setEan(ArrayList<Long> ean) {
        this.ean = ean;
    }

    public String getStyleKey() {
        return styleKey;
    }

    public String getName() {
        return name;
    }

    public String[] getColors() {
        String[] returning = new String[colors.size()];
        for (int i = 0; i < colors.size(); i++) {
            returning[i] = colors.get(i);
        }
        return returning;
    }

    public String[] getSKUPatterns() {
        String[] returning = new String[SKUPatterns.size()];
        for (int i = 0; i < SKUPatterns.size(); i++) {
            returning[i] = SKUPatterns.get(i);
        }
        return returning;
    }

    public long[] getEan() {
        long[] returning = new long[ean.size()];
        for (int i = 0; i < ean.size(); i++) {
            returning[i] = ean.get(i);
        }
        return returning;
    }

    public String[] getSizes() {
        String[] returning = new String[sizes.size()];
        for (int i = 0; i < sizes.size(); i++) {
            returning[i] = sizes.get(i);
        }
        return returning;
    }

    public String getImageLink() {
        return "https://cdn.phototourl.com/member/2026-04-17-e0854d9b-e401-4c41-8e48-448b2d199f61.jpg";
    }

    public void setSizes(ArrayList<String> sizes) {
        this.sizes = sizes;
    }

    public void setPrices(String[] prices) {
        this.prices = prices;
    }

    public String[] getPrices() {
        return prices;
    }
}