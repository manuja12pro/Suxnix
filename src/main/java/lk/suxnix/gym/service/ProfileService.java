package lk.suxnix.gym.service;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.core.Context;
import lk.suxnix.gym.dto.UserDTO;
import lk.suxnix.gym.entity.Address;
import lk.suxnix.gym.entity.City;
import lk.suxnix.gym.entity.User;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import lk.suxnix.gym.validation.Validator;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class ProfileService {
    public String userProfile(@Context HttpServletRequest request) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// user profile data loading code-start
        HttpSession httpSession = request.getSession(false);
        User user = (User) httpSession.getAttribute("user");

        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setFirstName(user.getFirstName());
        userDTO.setLastName(user.getLastName());
        userDTO.setEmail(user.getEmail());

        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        List<Address> addressList = hibernateSession.createQuery("FROM Address a WHERE a.user =:user", Address.class)
                .setParameter("user", user)
                .getResultList();

        Address primaryAddress = null;
        for (Address address : addressList) {
            primaryAddress = address;
            break;
        }
        if (primaryAddress != null) {
            userDTO.setLineOne(primaryAddress.getLineOne());
            userDTO.setLineTwo(primaryAddress.getLineTwo());
            userDTO.setPostalCode(primaryAddress.getPostalCode());
            userDTO.setMobile(primaryAddress.getMobile());

            if (primaryAddress.getCity() != null) {
                userDTO.setCityId(primaryAddress.getCity().getId());
                userDTO.setCityName(primaryAddress.getCity().getName());
            }
        }
        status = true;
        responseObject.add("user", AppUtil.GSON.toJsonTree(userDTO));
        hibernateSession.close();
        /// user profile data loading code-end

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String updateUserProfile(UserDTO userDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// user profile update code-start
        if (userDTO.getEmail() == null) {
            message = "Email is null";
        } else if (userDTO.getMobile() == null) {
            message = "Phone number is required";
        } else if (userDTO.getMobile().isBlank()) {
            message = "Phone number can not be empty!";
        } else if (!userDTO.getMobile().trim().matches(Validator.MOBILE_VALIDATION)) {
            message = "Phone number must be valid!";
        } else if (userDTO.getLineOne() == null) {
            message = "Address line one is required";
        } else if (userDTO.getLineOne().isBlank()) {
            message = "Address line can not be empty!";
        } else if (userDTO.getPostalCode() == null) {
            message = "Postal code is required";
        } else if (userDTO.getPostalCode().isBlank()) {
            message = "Postal code can not be empty!";
        } else if (!userDTO.getPostalCode().trim().matches(Validator.POSTAL_CODE_VALIDATION)) {
            message = "Postal code must be valid!";
        } else if (userDTO.getCityId() == 0) {
            message = "Please select a city";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();

            User rs = hibernateSession.createNamedQuery("users.getByEmail", User.class)
                    .setParameter("email", userDTO.getEmail())
                    .getSingleResultOrNull();

            if (rs != null) {
                Address rs1 = hibernateSession.createQuery("FROM Address a WHERE a.user = :user", Address.class)
                        .setParameter("user", rs)
                        .getSingleResultOrNull();

                City rs2 = hibernateSession.createQuery("FROM City c WHERE c.id = :id", City.class)
                        .setParameter("id", userDTO.getCityId())
                        .getSingleResultOrNull();

                if (rs2 == null) {
                    message = "Selected city is invalid!";
                } else {
                    boolean isNew = false;

                    if (rs1 == null) {
                        rs1 = new Address();
                        rs1.setUser(rs);
                        isNew = true;
                    }

                    rs1.setLineOne(userDTO.getLineOne());
                    rs1.setLineTwo(userDTO.getLineTwo());
                    rs1.setPostalCode(userDTO.getPostalCode());
                    rs1.setMobile(userDTO.getMobile());
                    rs1.setCity(rs2);

                    Transaction transaction = hibernateSession.beginTransaction();

                    try {
                        if (isNew) {
                            hibernateSession.persist(rs1);
                        } else {
                            hibernateSession.merge(rs1);
                        }

                        transaction.commit();
                        message = "Successfully updated!";
                        status = true;
                    } catch (HibernateException e) {
                        transaction.rollback();
                        message = "Profile Data Update Failed!";
                    }
                }
            } else {
                message = "Email not found!";
            }
            hibernateSession.close();
        }
        /// user profile update code-end

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }
}
