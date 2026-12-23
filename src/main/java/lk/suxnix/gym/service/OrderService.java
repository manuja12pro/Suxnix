package lk.suxnix.gym.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lk.suxnix.gym.entity.*;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import lk.suxnix.gym.validation.Validator;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Set;

public class OrderService {
    public void completeOrder(String orderId) {
        int oid = Integer.parseInt(orderId.replaceAll(Validator.NON_DIGIT_PATTERN, ""));

        try (Session hibernateSession = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = hibernateSession.beginTransaction();
            try {
                Orders order = hibernateSession.find(Orders.class, oid);
                if (order == null) {
                    throw new RuntimeException("Order not found for ID: " + oid);
                }

                // Update stock quantities
                Set<OrderItems> orderItems = order.getOrderItemsSet();
                if (orderItems != null) {
                    for (OrderItems orderItem : orderItems) {
                        Stock stock = orderItem.getStock();
                        if (stock != null) {
                            int updatedQty = stock.getQuantity() - orderItem.getQty();
                            if (updatedQty < 0) {
                                throw new RuntimeException("Insufficient stock for product: "
                                        + stock.getProduct().getTitle());
                            }
                            stock.setQuantity(updatedQty);

                            if (updatedQty == 0) {
                                Status pendingStatus = hibernateSession.createNamedQuery("status.findByStatus", Status.class)
                                        .setParameter("value", String.valueOf(Status.Type.PENDING))
                                        .getSingleResult();
                                stock.setStatus(pendingStatus);

                            }

                            hibernateSession.merge(stock);
                        }
                    }
                }

                // Update order status
                Status completedStatus = hibernateSession.createNamedQuery("status.findByStatus", Status.class)
                        .setParameter("value", String.valueOf(Status.Type.COMPLETED))
                        .getSingleResult();
                order.setStatus(completedStatus);
                hibernateSession.merge(order);

                // Remove cart items
                List<Cart> cartList = hibernateSession.createQuery("FROM Cart c WHERE c.user=:user", Cart.class)
                        .setParameter("user", order.getUser())
                        .getResultList();
                for (Cart cart : cartList) {
                    hibernateSession.remove(cart);
                }

                transaction.commit();
            } catch (Exception e) {
                transaction.rollback();
                throw new RuntimeException("Failed to complete order: " + e.getMessage(), e);
            }
        }
    }

    public void failOrder(String orderId) {
        int oid = Integer.parseInt(orderId.replaceAll(Validator.NON_DIGIT_PATTERN, ""));

        try (Session hibernateSession = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = hibernateSession.beginTransaction();
            try {
                Orders order = hibernateSession.find(Orders.class, oid);
                if (order == null) {
                    throw new RuntimeException("Order not found for ID: " + oid);
                }

                Status rejectedStatus = hibernateSession.createNamedQuery("status.findByStatus", Status.class)
                        .setParameter("value", String.valueOf(Status.Type.PENDING))
                        .getSingleResult();
                order.setStatus(rejectedStatus);
                hibernateSession.merge(order);

                transaction.commit();
            } catch (Exception e) {
                transaction.rollback();
                throw new RuntimeException("Failed to reject order: " + e.getMessage(), e);
            }
        }
    }

    public String loadOrders() {
        JsonObject responseObject = new JsonObject();
        boolean success = false;

        try {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            List<Orders> ordersList = hibernateSession.createQuery("FROM Orders o ORDER BY o.id DESC", Orders.class).getResultList();
            JsonArray ordersArray = new JsonArray();

            for (Orders order : ordersList) {
                JsonObject orderObj = new JsonObject();

                orderObj.addProperty("id", order.getId());

                User user = order.getUser();
                String fullName = user.getFirstName() + " " + user.getLastName();
                orderObj.addProperty("customer", fullName);

                Address address = hibernateSession.createQuery("FROM Address a WHERE a.user = :user", Address.class)
                        .setParameter("user", user)
                        .getSingleResultOrNull();

                if (address != null) {
                    orderObj.addProperty("mobile", address.getMobile());
                    orderObj.addProperty("lineOne", address.getLineOne());

                    String lineTwo = address.getLineTwo();
                    orderObj.addProperty("lineTwo", (lineTwo != null) ? lineTwo : "-");
                } else {
                    orderObj.addProperty("mobile", "-");
                    orderObj.addProperty("lineOne", "-");
                    orderObj.addProperty("lineTwo", "-");
                }

                String productNames = "";
                double totalAmount = 0.0;

                for (OrderItems item : order.getOrderItemsSet()) {
                    String title = item.getStock().getProduct().getTitle();
                    int qty = item.getQty();
                    double unitPrice = item.getStock().getPrice();

                    productNames = productNames + title + " (x" + qty + ") ";
                    totalAmount = totalAmount + (unitPrice * qty);
                }

                orderObj.addProperty("product", productNames.trim());
                orderObj.addProperty("total", totalAmount);
                orderObj.addProperty("status", order.getStatus().getValue());

                ordersArray.add(orderObj);
            }

            responseObject.add("orders", ordersArray);
            success = true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        responseObject.addProperty("status", success);
        return AppUtil.GSON.toJson(responseObject);
    }
}
