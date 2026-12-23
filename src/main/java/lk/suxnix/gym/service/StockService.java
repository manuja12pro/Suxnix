package lk.suxnix.gym.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lk.suxnix.gym.dto.AdminDTO;
import lk.suxnix.gym.entity.Product;
import lk.suxnix.gym.entity.Status;
import lk.suxnix.gym.entity.Stock;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class StockService {
    public String updateStock(AdminDTO adminDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// update stock code-start
        if (adminDTO.getProductTitle() == null || adminDTO.getProductTitle().trim().isEmpty() || adminDTO.getProductTitle().equals("0")) {
            message = "Please Select the Product Name!";
        } else if (adminDTO.getPrice() <= 0) {
            message = "Please enter a valid Price!";
        } else if (adminDTO.getQty() <= 0) {
            message = "Please enter a valid Quantity!";
        } else {
            try(Session hibernateSession = HibernateUtil.getSessionFactory().openSession()){
                Product rs1 = hibernateSession.createQuery("FROM Product p WHERE p.title = :name", Product.class)
                        .setParameter("name", adminDTO.getProductTitle())
                        .getSingleResultOrNull();

                if (rs1 != null) {
                    Stock existingStock = hibernateSession.createQuery(
                                    "FROM Stock s WHERE s.product.id = :productId AND s.price = :price", Stock.class)
                            .setParameter("productId", rs1.getId())
                            .setParameter("price", adminDTO.getPrice())
                            .getSingleResultOrNull();

                    Status approvedStatus = hibernateSession.createNamedQuery("status.findByStatus", Status.class)
                            .setParameter("value", String.valueOf(Status.Type.APPROVED))
                            .getSingleResult();

                    Transaction transaction = hibernateSession.beginTransaction();

                    try {
                        if (existingStock != null) {
                            int newQuantity = existingStock.getQuantity() + adminDTO.getQty();
                            existingStock.setQuantity(newQuantity);
                            existingStock.setStatus(approvedStatus);

                            hibernateSession.merge(existingStock);
                            message = "Existing stock quantity updated successfully!";

                        } else {
                            Stock s = new Stock();
                            s.setPrice(adminDTO.getPrice());
                            s.setQuantity(adminDTO.getQty());
                            s.setProduct(rs1);
                            s.setStatus(approvedStatus);

                            hibernateSession.persist(s);
                            message = "New stock added successfully!";
                        }

                        transaction.commit();
                        status = true;

                    } catch (HibernateException e) {
                        if (transaction != null) {
                            transaction.rollback();
                        }
                        e.printStackTrace();
                        message = "Something went wrong. Update Stock process failed!";
                    }
                } else {
                    message = "Selected Product was not found!";
                }

            } catch (Exception e) {
                e.printStackTrace();
                message = "An error occurred while processing your request.";
            }
        }
        /// update stock code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadStocks() {
        JsonObject responseObject = new JsonObject();
        boolean success = false;

        try(Session hibernateSession = HibernateUtil.getSessionFactory().openSession()) {
            List<Stock> stockList = hibernateSession.createQuery("FROM Stock s ORDER BY s.id ASC", Stock.class).getResultList();
            JsonArray stockArray = new JsonArray();

            for (Stock stock : stockList) {
                JsonObject stockObj = new JsonObject();

                stockObj.addProperty("id", stock.getId());
                stockObj.addProperty("price", stock.getPrice());
                stockObj.addProperty("qty", stock.getQuantity());
                stockObj.addProperty("create", stock.getCreatedAt().toLocalDate().toString());
                stockObj.addProperty("update", stock.getUpdatedAt().toLocalDate().toString());
                stockObj.addProperty("product", stock.getProduct().getTitle());
                stockObj.addProperty("status", stock.getStatus().getValue());

                stockArray.add(stockObj);
            }

            responseObject.add("stocks", stockArray);
            success = true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        responseObject.addProperty("status", success);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String deleteStock(AdminDTO adminDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        if (adminDTO.getStockId() <= 0) {
            message = "Invalid Stock ID!";
        } else {
            try (Session hibernateSession = HibernateUtil.getSessionFactory().openSession()) {

                Stock stock = hibernateSession.get(Stock.class, adminDTO.getStockId());

                if (stock != null) {
                    Long orderCount = hibernateSession.createQuery(
                                    "SELECT COUNT(oi.id) FROM OrderItems oi WHERE oi.stock.id = :stockId", Long.class)
                            .setParameter("stockId", adminDTO.getStockId())
                            .getSingleResult();

                    if (orderCount > 0) {
                        message = "Cannot delete this stock! It is linked to existing orders.";
                    } else {
                        Transaction transaction = hibernateSession.beginTransaction();

                        try {
                            hibernateSession.remove(stock);
                            transaction.commit();

                            status = true;
                            message = "Stock deleted successfully!";

                        } catch (HibernateException e) {
                            if (transaction != null) {
                                transaction.rollback();
                            }
                            e.printStackTrace();
                            message = "Failed to delete stock due to a database error!";
                        }
                    }

                } else {
                    message = "Stock not found or already deleted!";
                }

            } catch (Exception e) {
                e.printStackTrace();
                message = "An error occurred while processing your request.";
            }
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }
}
