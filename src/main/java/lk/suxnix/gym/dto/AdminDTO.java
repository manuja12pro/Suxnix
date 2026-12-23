package lk.suxnix.gym.dto;

import java.util.List;

public class AdminDTO {
    private String username;
    private String password;
    private String brandName;
    private String categoryName;
    private String brandSelect;
    private String categorySelect;
    private String storageName;
    private String productTitle;
    private String description;
    private int storageSelect;
    private int productId;
    private List<String> productImages;
    private List<AdminDTO> stockDTOList;
    private double price;
    private int stockId;
    private int qty;
    private String createdAt;

    public AdminDTO() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getBrandSelect() {
        return brandSelect;
    }

    public void setBrandSelect(String brandSelect) {
        this.brandSelect = brandSelect;
    }

    public String getCategorySelect() {
        return categorySelect;
    }

    public void setCategorySelect(String categorySelect) {
        this.categorySelect = categorySelect;
    }

    public String getStorageName() {
        return storageName;
    }

    public void setStorageName(String storageName) {
        this.storageName = storageName;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getStorageSelect() {
        return storageSelect;
    }

    public void setStorageSelect(int storageSelect) {
        this.storageSelect = storageSelect;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public List<String> getProductImages() {
        return productImages;
    }

    public void setProductImages(List<String> productImages) {
        this.productImages = productImages;
    }

    public List<AdminDTO> getStockDTOList() {
        return stockDTOList;
    }

    public void setStockDTOList(List<AdminDTO> stockDTOList) {
        this.stockDTOList = stockDTOList;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStockId() {
        return stockId;
    }

    public void setStockId(int stockId) {
        this.stockId = stockId;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
