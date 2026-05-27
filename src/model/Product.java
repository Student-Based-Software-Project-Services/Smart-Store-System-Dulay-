package model;

public class Product {

    private int id;
    private String productCode;
    private String name;
    private String category;
    private double price;
    private int stock;
    private int lowStockThreshold;

    public Product() {}

    public Product(int id, String productCode, String name, String category, double price, int stock, int lowStockThreshold) {
        this.id = id;
        this.productCode = productCode;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.lowStockThreshold = lowStockThreshold;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }

    @Override
    public String toString() { return name; }
}