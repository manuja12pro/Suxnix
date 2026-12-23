package lk.suxnix.gym.service;

import com.google.gson.JsonObject;
import lk.suxnix.gym.dto.AdminDTO;
import lk.suxnix.gym.entity.Admin;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import org.hibernate.Session;

public class AdminService {
    public String adminLogin(AdminDTO adminDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// admin login code-start
        if (adminDTO.getUsername() == null) {
            message = "Username is required!";
        } else if (adminDTO.getUsername().isBlank()) {
            message = "Username can not be empty!";
        } else if (adminDTO.getPassword() == null) {
            message = "Password is required!";
        } else if (adminDTO.getPassword().isBlank()) {
            message = "Password can not be empty!";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            Admin rs = hibernateSession.createQuery("FROM Admin a WHERE a.userName =:username", Admin.class)
                    .setParameter("username", adminDTO.getUsername())
                    .getSingleResultOrNull();
            if (rs == null) {
                message = "Account not found. Please contact your super administrator!";
            } else {
                if (!rs.getPassword().equals(adminDTO.getPassword())) {
                    message = "Something went wrong. Please check you login credentials!";
                } else {
                    status = true;
                    message = "Login successful!";
                }
            }
            hibernateSession.close();
        }
        /// admin login code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }
}
