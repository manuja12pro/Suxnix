package lk.suxnix.gym.service;

import com.google.gson.JsonObject;
import lk.suxnix.gym.dto.AdminDTO;
import lk.suxnix.gym.dto.ProductDTO;
import lk.suxnix.gym.entity.*;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductService {

    public String updateProduct(Product product) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = hibernateSession.beginTransaction();
        try {
            hibernateSession.merge(product);
            transaction.commit();
            status = true;
            message = "Product images uploading successful";
        } catch (HibernateException e) {
            transaction.rollback();
            message = "Product image uploading failed!";
        }
        hibernateSession.close();
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public Product getProductById(int id) {
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        Product product = hibernateSession.find(Product.class, id);
        hibernateSession.close();
        return product;
    }

    public String createProduct(AdminDTO adminDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// new Product Registering code-start
        if (adminDTO.getProductTitle() == null) {
            message = "Product Title is required";
        } else if (adminDTO.getProductTitle().isBlank()) {
            message = "Product Title cannot be empty!";
        } else if (adminDTO.getProductTitle().length() < 3) {
            message = "Product Title length should be at least 3!";
        } else if (adminDTO.getProductTitle().length() > 32) {
            message = "Product Title length should be at most 32!";
        } else if (adminDTO.getDescription() == null) {
            message = "Description is required";
        } else if (adminDTO.getDescription().isBlank()) {
            message = "Description cannot be empty!";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            Product rs = hibernateSession.createQuery("FROM Product p WHERE p.title =:title AND p.description =:description", Product.class)
                    .setParameter("title", adminDTO.getProductTitle())
                    .setParameter("description", adminDTO.getDescription())
                    .getSingleResultOrNull();
            if (rs != null) {
                message = "Product title already exists!";
            } else {
                Product p = new Product();
                p.setTitle(adminDTO.getProductTitle());
                p.setDescription(adminDTO.getDescription());

                Storage rs2 = hibernateSession.createQuery("FROM Storage s WHERE s.id =:id", Storage.class)
                        .setParameter("id", adminDTO.getStorageSelect())
                        .getSingleResultOrNull();
                p.setStorage(rs2);
                if (rs2 != null) {
                    Brand rs3 = hibernateSession.createQuery("FROM Brand b WHERE b.id =:id", Brand.class)
                            .setParameter("id", adminDTO.getBrandSelect())
                            .getSingleResultOrNull();
                    p.setBrand(rs3);

                    Category rs4 = hibernateSession.createQuery("FROM Category c WHERE c.name = :name", Category.class)
                            .setParameter("name", adminDTO.getCategorySelect())
                            .getSingleResultOrNull();
                    p.setCategory(rs4);
                    Transaction transaction = hibernateSession.beginTransaction();
                    try {
                        hibernateSession.persist(p);
                        transaction.commit();
                        status = true;
                        responseObject.addProperty("productId", p.getId());
                        message = "Product has been added successfully!";
                    } catch (HibernateException e) {
                        transaction.rollback();
                        message = "Error occurred while trying to create product!";
                    }
                }
            }
            hibernateSession.close();
        }
        /// new Product Registering code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadProducts() {
        JsonObject responseObject = new JsonObject();
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();

        int totalCount = hibernateSession.createQuery("SELECT COUNT(s) FROM Stock s", Long.class)
                .getSingleResult()
                .intValue();

        List<Stock> stockList = hibernateSession.createQuery(
                        "FROM Stock s JOIN FETCH s.product p WHERE s.status.value = 'APPROVED' ORDER BY s.createdAt DESC", Stock.class)
                .setMaxResults(12)
                .getResultList();

        List<ProductDTO> productDtoList = new ArrayList<>();

        for (Stock s : stockList) {
                ProductDTO productDTO = new ProductDTO();
                productDTO.setStockId(s.getId());
                productDTO.setProductId(s.getProduct().getId());
                productDTO.setProductTitle(s.getProduct().getTitle());
                productDTO.setCategoryName(s.getProduct().getCategory().getName());
                productDTO.setProductImages(s.getProduct().getImages());
                productDTO.setPrice(s.getPrice());
                productDtoList.add(productDTO);
        }

        hibernateSession.close();

        responseObject.addProperty("allProductCount", totalCount);
        responseObject.add("loadProducts", AppUtil.GSON.toJsonTree(productDtoList));

        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadAdminProducts() {
        JsonObject responseObject = new JsonObject();
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();

        List<Stock> stockList = hibernateSession.createQuery(
                        "FROM Stock s JOIN FETCH s.product p ORDER BY s.id DESC", Stock.class)
                .getResultList();

        List<ProductDTO> productDtoList = new ArrayList<>();

        for (Stock s : stockList) {
            ProductDTO productDTO = new ProductDTO();
            productDTO.setStockId(s.getId());
            productDTO.setProductId(s.getProduct().getId());
            productDTO.setProductTitle(s.getProduct().getTitle());
            productDTO.setPrice(s.getPrice());
            productDTO.setCreateAt(s.getCreatedAt().toLocalDate().toString());

            productDtoList.add(productDTO);
        }

        hibernateSession.close();

        responseObject.add("loadProducts", AppUtil.GSON.toJsonTree(productDtoList));

        return AppUtil.GSON.toJson(responseObject);
    }

    public String getBasicSearchData(String title) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        if (!title.isBlank()) {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();

            Status approvedStatus = hibernateSession.createNamedQuery("status.findByStatus", Status.class)
                    .setParameter("value", String.valueOf(Status.Type.APPROVED)).getSingleResult();

            List<Stock> stockList = hibernateSession.createQuery("FROM Stock s WHERE s.product.title LIKE :title AND s.status=:status", Stock.class)
                    .setParameter("title", "%" + title + "%")
                    .setParameter("status", approvedStatus)
                    .getResultList();
            if (stockList.isEmpty()) {
                message = "Product not found!";
            } else {
                List<AdminDTO> searchResponseDTOS = new ArrayList<>();
                for (Stock stock : stockList) {
                    AdminDTO dto = new AdminDTO();
                    dto.setStockId(stock.getId());
                    dto.setProductTitle(stock.getProduct().getTitle());
                    dto.setPrice(stock.getPrice());
                    dto.setCategoryName(stock.getProduct().getCategory().getName());
                    dto.setProductImages(stock.getProduct().getImages());
                    searchResponseDTOS.add(dto);
                }
                responseObject.add("basicSearchData", AppUtil.GSON.toJsonTree(searchResponseDTOS));
                status = true;
            }

            hibernateSession.close();
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadAdvancedSearchData(JsonObject requestObject) {

        JsonObject responseObject = new JsonObject();
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();

        StringBuilder hql = new StringBuilder(
                "SELECT s FROM Stock s " +
                        "JOIN s.product p " +
                        "LEFT JOIN p.category c " +
                        "LEFT JOIN p.brand b " +
                        "LEFT JOIN p.storage st " +
                        "WHERE 1=1 "
        );

        Map<String, Object> params = new HashMap<>();

        if (requestObject.has("priceStart") && requestObject.has("priceEnd")) {
            hql.append(" AND s.price BETWEEN :startPrice AND :endPrice ");
            params.put("startPrice", requestObject.get("priceStart").getAsDouble());
            params.put("endPrice", requestObject.get("priceEnd").getAsDouble());
        }

        hql.append(" AND s.status.value = :approvedStatus ");
        params.put("approvedStatus", Status.Type.APPROVED.toString());

        Query<Stock> query = hibernateSession.createQuery(hql.toString(), Stock.class);
        params.forEach(query::setParameter);

        List<Stock> stockList = query.getResultList();
        List<AdminDTO> productDtoList = new ArrayList<>();
        for (Stock s : stockList) {
            AdminDTO productDTO = new AdminDTO();
            productDTO.setProductId(s.getProduct().getId());
            productDTO.setStockId(s.getId());
            productDTO.setProductTitle(s.getProduct().getTitle());
            productDTO.setProductImages(s.getProduct().getImages());
            productDTO.setCategoryName(s.getProduct().getCategory().getName());
            productDTO.setPrice(s.getPrice());
            productDtoList.add(productDTO);
        }

        responseObject.add("productList", AppUtil.GSON.toJsonTree(productDtoList));

        hibernateSession.close();

        return AppUtil.GSON.toJson(responseObject);
    }

    public String getSingleProduct(int productId) {
        JsonObject responseObject = new JsonObject();
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        Product product = hibernateSession.find(Product.class, productId);
        AdminDTO productDTO = new AdminDTO();
        productDTO.setProductId(product.getId());
        productDTO.setProductTitle(product.getTitle());
        productDTO.setDescription(product.getDescription());
        productDTO.setBrandName(product.getBrand().getName());
        productDTO.setCategoryName(product.getCategory().getName());
        productDTO.setStorageName(product.getStorage().getValue());

        List<AdminDTO> stockDTOList = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd yyyy");
        for (Stock s : product.getStocks()) {
            AdminDTO stockDTO = new AdminDTO();
            stockDTO.setProductId(s.getProduct().getId());
            stockDTO.setStockId(s.getId());
            stockDTO.setQty(s.getQuantity());
            stockDTO.setPrice(s.getPrice());
            stockDTO.setCreatedAt(formatter.format(s.getCreatedAt()));
            stockDTOList.add(stockDTO);
        }
        productDTO.setStockDTOList(stockDTOList);
        productDTO.setProductImages(product.getImages());
        responseObject.add("singleProduct", AppUtil.GSON.toJsonTree(productDTO));
        hibernateSession.close();
        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadAllProductsName() {
        JsonObject responseObject = new JsonObject();

        /// product name loading code-start
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        List<String> productNames = hibernateSession.createQuery("SELECT p.title FROM Product p", String.class)
                .getResultList();

        responseObject.add("productNames", AppUtil.GSON.toJsonTree(productNames));
        hibernateSession.close();
        /// product name loading  code-end
        return AppUtil.GSON.toJson(responseObject);
    }
}
