package lk.suxnix.gym.service;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.core.Context;
import lk.suxnix.gym.dto.*;
import lk.suxnix.gym.entity.*;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.Env;
import lk.suxnix.gym.util.HibernateUtil;
import lk.suxnix.gym.util.PayHereUtil;
import lk.suxnix.gym.validation.Validator;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.DecimalFormat;
import java.util.List;

public class CheckoutService {

    public String loadBillingData(@Context HttpServletRequest request) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// billing data loading code-start
        HttpSession httpSession = request.getSession(false);

        if (httpSession != null && httpSession.getAttribute("user") != null) {
            User user = (User) httpSession.getAttribute("user");

            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();

            Address primaryAddress = hibernateSession.createQuery("FROM Address a WHERE a.user = :user", Address.class)
                    .setParameter("user", user)
                    .getSingleResultOrNull();

            if (primaryAddress != null) {
                UserDTO userDTO = new UserDTO();
                userDTO.setLineOne(primaryAddress.getLineOne());
                userDTO.setLineTwo(primaryAddress.getLineTwo());
                userDTO.setPostalCode(primaryAddress.getPostalCode());
                userDTO.setMobile(primaryAddress.getMobile());
                userDTO.setCityId(primaryAddress.getCity().getId());

                responseObject.add("billing", AppUtil.GSON.toJsonTree(userDTO));

                status = true;
                message = "Address found!";
            } else {
                status = false;
                message = "No address found for this user.";
            }

            hibernateSession.close();
        } else {
            message = "User session expired or not logged in!";
        }
        /// billing data loading code-end

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String processCheckout(CheckoutRequestDTO dto, HttpServletRequest request) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            User sessionUser = (User) request.getSession().getAttribute("user");
            if (sessionUser == null) {
                message = "Session expired! Please login again";
            } else {
                User user = hibernateSession.find(User.class, sessionUser.getId());

                // Address Validations
                if (!dto.getCitySelect().matches(Validator.IS_INTEGER)) {
                    message = "Invalid city. Please select correct city!";
                } else if (Integer.parseInt(dto.getCitySelect()) == AppUtil.DEFAULT_SELECTOR_VALUE) {
                    message = "Invalid city. Please select correct city!";
                } else if (dto.getLineOne().isBlank()) {
                    message = "Address line one is required!";
                } else if (dto.getPostalCode().isBlank()) {
                    message = "Postal code is required!";
                } else if (dto.getMobile().isBlank()) {
                    message = "Mobile number is required!";
                } else if (!dto.getMobile().matches(Validator.MOBILE_VALIDATION)) {
                    message = "Enter valid mobile number!";
                } else {
                    City city = hibernateSession.find(City.class, Integer.parseInt(dto.getCitySelect()));
                    if (city == null) {
                        message = "City not found. Please check correct city!";
                    } else {
                        transaction = hibernateSession.beginTransaction();

                        Address address = hibernateSession.createQuery("FROM Address a WHERE a.user = :user", Address.class)
                                .setParameter("user", user)
                                .getSingleResultOrNull();

                        boolean isNewAddress = false;

                        if (address == null) {
                            address = new Address();
                            address.setUser(user);
                            isNewAddress = true;
                        }

                        address.setLineOne(dto.getLineOne());
                        address.setLineTwo(dto.getLineTwo());
                        address.setPostalCode(dto.getPostalCode());
                        address.setMobile(dto.getMobile());
                        address.setCity(city);

                        if (isNewAddress) {
                            hibernateSession.persist(address);
                        } else {
                            hibernateSession.merge(address);
                        }

                        Orders pendingOrder = createPendingOrder(user, hibernateSession);

                        if (pendingOrder != null) {
                            PayHereDTO paymentDetails = createPaymentDetails(hibernateSession, pendingOrder, address);
                            responseObject.add("PayHere", AppUtil.GSON.toJsonTree(paymentDetails));
                            status = true;
                        } else {
                            message = "Your cart is empty!";
                        }

                        transaction.commit();
                    }
                }
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            message = "An error occurred during checkout: " + e.getMessage();
            status = false;
        } finally {
            hibernateSession.close();
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);

        com.google.gson.Gson customGson = new com.google.gson.GsonBuilder()
                .setFieldNamingPolicy(com.google.gson.FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();

        return customGson.toJson(responseObject);
    }

    private Orders createPendingOrder(User user, Session hiberSession) {
        Status pendingStatus = hiberSession.createQuery("FROM Status s WHERE s.value = :value", Status.class)
                .setParameter("value", "PENDING")
                .getSingleResult();

        List<Cart> cartList = hiberSession.createQuery("FROM Cart c WHERE c.user = :user", Cart.class)
                .setParameter("user", user)
                .getResultList();

        if (cartList.isEmpty()) {
            return null;
        }

        Orders order = new Orders();
        order.setUser(user);
        order.setStatus(pendingStatus);
        hiberSession.persist(order);

        for (Cart cart : cartList) {
            OrderItems orderItem = new OrderItems();
            orderItem.setOrders(order);
            orderItem.setStock(cart.getStock());
            orderItem.setQty(cart.getQuantity());
            hiberSession.persist(orderItem);
        }
        return order;
    }

    private PayHereDTO createPaymentDetails(Session hibernateSession, Orders order, Address address) {
        String order_id = "ORD_" + order.getId();
        String baseUrl = Env.get("app.public.url");

        String return_url = baseUrl + "/api/payments/return";
        String cancel_url = baseUrl + "/api/payments/cancel";
        String notify_url = baseUrl + "/api/payments/notify";

        User user = order.getUser();

        String userAddress = address.getLineOne();
        if (address.getLineTwo() != null && !address.getLineTwo().isBlank()) {
            userAddress += ", " + address.getLineTwo();
        }

        StringBuilder stringBuilder = new StringBuilder();
        double amount = 0;

        List<OrderItems> orderItemList = hibernateSession.createQuery("FROM OrderItems oi WHERE oi.orders = :order", OrderItems.class)
                .setParameter("order", order)
                .getResultList();

        for (OrderItems oi : orderItemList) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(", ");
            }
            stringBuilder.append(oi.getStock().getProduct().getTitle())
                    .append(" x ")
                    .append(oi.getQty());

            amount += oi.getQty() * oi.getStock().getPrice();
        }

        String formattedAmount = new DecimalFormat("0.00").format(amount);
        String hash = PayHereUtil.generateHash(order_id, amount, AppUtil.MAIN_APP_CURRENCY);

        PayHereDTO payHereDTO = new PayHereDTO();
        payHereDTO.setSandbox(true);
        payHereDTO.setMerchantId(PayHereUtil.getMerchantId());
        payHereDTO.setReturnURL(return_url);
        payHereDTO.setCancelURL(cancel_url);
        payHereDTO.setNotifyURL(notify_url);
        payHereDTO.setOrderId(order_id);
        payHereDTO.setItems(stringBuilder.toString());
        payHereDTO.setCurrency(AppUtil.MAIN_APP_CURRENCY);
        payHereDTO.setAmount(formattedAmount);
        payHereDTO.setHash(hash);
        payHereDTO.setFirstName(user.getFirstName());
        payHereDTO.setLastName(user.getLastName());
        payHereDTO.setEmail(user.getEmail());
        payHereDTO.setPhone(address.getMobile());
        payHereDTO.setAddress(userAddress);
        payHereDTO.setCity(address.getCity().getName());
        payHereDTO.setCountry(AppUtil.APP_COUNTRY);

        return payHereDTO;
    }
}