package lk.suxnix.gym.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.core.Context;
import lk.suxnix.gym.dto.UserDTO;
import lk.suxnix.gym.entity.*;
import lk.suxnix.gym.mail.ResetPasswordVerificationMail;
import lk.suxnix.gym.mail.VerificationMail;
import lk.suxnix.gym.provider.MailServiceProvider;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import lk.suxnix.gym.validation.Validator;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class UserService {
    public String userRegistration(UserDTO userDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// user Registration handling code-start
        if (userDTO.getFirstName() == null) {
            message = "First Name is required";
        } else if (userDTO.getFirstName().isBlank()) {
            message = "First Name can not be empty!";
        } else if (userDTO.getFirstName().length() < 3) {
            message = "First Name length should be at least 3!";
        } else if (userDTO.getFirstName().length() > 32) {
            message = "First Name length should be at most 32!";
        } else if (userDTO.getLastName() == null) {
            message = "Last Name is required";
        } else if (userDTO.getLastName().isBlank()) {
            message = "First Name can not be empty!";
        } else if (userDTO.getLastName().length() < 3) {
            message = "First Name length should be at least 3!";
        } else if (userDTO.getLastName().length() > 32) {
            message = "First Name length should be at most 32!";
        } else if (userDTO.getEmail() == null) {
            message = "Email is required!";
        } else if (userDTO.getEmail().isBlank()) {
            message = "Email can not be empty!";
        } else if (!userDTO.getEmail().matches(Validator.EMAIL_VALIDATION)) {
            message = "Email should be valid!";
        } else if (userDTO.getPassword() == null) {
            message = "Password is required!";
        } else if (userDTO.getPassword().isBlank()) {
            message = "Password can not be empty!";
        } else if (!userDTO.getPassword().matches(Validator.PASSWORD_VALIDATION)) {
            message = "Password should be valid!";
        } else if (userDTO.getConfirmPassword() == null) {
            message = "Confirm password is required!";
        } else if (userDTO.getConfirmPassword().isBlank()) {
            message = "Confirm password can not be empty!";
        } else if (!userDTO.getPassword().equals(userDTO.getConfirmPassword())) {
            message = "Passwords do not match!";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            User rs = hibernateSession.createNamedQuery("users.getByEmail", User.class)
                    .setParameter("email", userDTO.getEmail())
                    .getSingleResultOrNull();
            if (rs != null) {
                message = "This email has been registered! Please use another email!";
            } else {
                User u = new User();
                u.setFirstName(userDTO.getFirstName());
                u.setLastName(userDTO.getLastName());
                u.setEmail(userDTO.getEmail());
                u.setPassword(userDTO.getPassword());

                String verificationCode = AppUtil.generateCode();
                u.setVerificationCode(verificationCode);

                Status pendingStatus = hibernateSession.createNamedQuery("status.findByStatus", Status.class)
                        .setParameter("value", String.valueOf(Status.Type.PENDING))
                        .getSingleResult();
                u.setStatus(pendingStatus);
                Transaction transaction = hibernateSession.beginTransaction();

                try {
                    hibernateSession.persist(u);
                    transaction.commit();

                    ///Verification mail sending algorithm start here
                    VerificationMail verificationMail = new VerificationMail(u.getEmail(), verificationCode);
                    MailServiceProvider.getInstance().sendMail(verificationMail);
                    ///verification mail sending algorithm end here

                    status = true;
                    responseObject.addProperty("uId", u.getId());
                    message = "Account created successfully!, Please Check your email & verify your account";

                } catch (HibernateException e) {
                    transaction.rollback();
                    message = "Account creation process is failed, Please try again!";
                }
                hibernateSession.close();
            }
        }
        /// user Registration handling code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);

    }

    public String userLogin(UserDTO userDTO, @Context HttpServletRequest request, @Context HttpServletResponse response) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// user login handling code-start
        if (userDTO.getEmail() == null) {
            message = "Email is required!";
        } else if (userDTO.getEmail().isBlank()) {
            message = "Email can not be empty!";
        } else if (userDTO.getPassword() == null) {
            message = "Password is required!";
        } else if (userDTO.getPassword().isBlank()) {
            message = "Password can not be empty!";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            User rs = hibernateSession.createNamedQuery("users.getByEmail", User.class)
                    .setParameter("email", userDTO.getEmail())
                    .getSingleResultOrNull();
            if (rs == null) {
                message = "Account not found. Please register first!";
            } else {
                if (!rs.getPassword().equals(userDTO.getPassword())) {
                    message = "Something went wrong. Please check you login credentials!";
                } else {
                    Status pendingStatus = hibernateSession.createNamedQuery("status.findByStatus", Status.class)
                            .setParameter("value", String.valueOf(Status.Type.PENDING))
                            .getSingleResult();
                    if (rs.getStatus().equals(pendingStatus)) {
                        message = "Your account is not verified. Please verify first!";
                    } else {
                        Status blockedStatus = hibernateSession.createNamedQuery("status.findByStatus", Status.class)
                                .setParameter("value", String.valueOf(Status.Type.BLOCKED))
                                .getSingleResult();
                        if (rs.getStatus().equals(blockedStatus)) {
                            message = "your account has been blocked. Please contact your administrator!";
                        } else {
                            ///check remember me option code-start
                            if (userDTO.isRemember()) {
                                Cookie c1 = new Cookie("email", userDTO.getEmail());
                                Cookie c2 = new Cookie("password", userDTO.getPassword());

                                c1.setMaxAge(60 * 60 * 24 * 30);
                                c2.setMaxAge(60 * 60 * 24 * 30);

                                c1.setPath("/");
                                c2.setPath("/");

                                response.addCookie(c1);
                                response.addCookie(c2);

                            } else {
                                Cookie c1 = new Cookie("email", userDTO.getEmail());
                                Cookie c2 = new Cookie("password", userDTO.getPassword());

                                c1.setMaxAge(60 * 60 * 24 * 30);
                                c2.setMaxAge(60 * 60 * 24 * 30);

                                c1.setPath("/");
                                c2.setPath("/");

                                response.addCookie(c1);
                                response.addCookie(c2);

                                c1.setMaxAge(0);
                                c2.setMaxAge(0);

                                response.addCookie(c1);
                                response.addCookie(c2);
                            }
                            ///check remember me option code-end

                            HttpSession httpSession = request.getSession();
                            httpSession.setAttribute("user", rs);
                            status = true;
                            message = "Login successful!";
                        }
                    }
                }
                hibernateSession.close();
            }
        }

        /// user login handling code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String verifyUserAccount(UserDTO userDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// verify user Account handling code-start
        if (userDTO.getVerificationCode() == null) {
            message = "Verification code is required!";
        } else if (userDTO.getVerificationCode().isBlank()) {
            message = "Verification code can not be empty!";
        } else if (!userDTO.getVerificationCode().matches(Validator.VERIFICATION_CODE_VALIDATION)) {
            message = "Please provide valid verification code!. Verification code must have a 6 digits";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            User rs = hibernateSession.createQuery("FROM User u WHERE u.email =:email AND u.verificationCode =:verificationCode", User.class)
                    .setParameter("email", userDTO.getEmail())
                    .setParameter("verificationCode", userDTO.getVerificationCode())
                    .getSingleResultOrNull();
            if (rs == null) {
                message = "Account not found. Please register first!";
            } else {
                Status verifiedStatus = hibernateSession.createNamedQuery("status.findByStatus", Status.class)
                        .setParameter("value", String.valueOf(Status.Type.VERIFIED))
                        .getSingleResult();
                if (rs.getStatus().equals(verifiedStatus)) {
                    message = "Account already verified!";
                } else {
                    rs.setStatus(verifiedStatus);
                    rs.setVerificationCode("");
                    Transaction transaction = hibernateSession.beginTransaction();
                    try {
                        hibernateSession.merge(rs);
                        transaction.commit();
                        status = true;
                        message = "Account verification completed!";
                    } catch (HibernateException e) {
                        transaction.rollback();
                        message = "Something went wrong. Verification process failed!";
                    }
                }
                hibernateSession.close();
                /// verify user Account handling code-end
            }
        }
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String resetPassword(UserDTO userDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// reset password handling code-start
        if (userDTO.getEmail() == null) {
            message = "Please enter your email!";
        } else if (userDTO.getEmail().isBlank()) {
            message = "Email cannot be empty!";
        } else if (!userDTO.getEmail().matches(Validator.EMAIL_VALIDATION)) {
            message = "Wrong email!";
        } else {
            Session hinernateSession = HibernateUtil.getSessionFactory().openSession();
            User rs = hinernateSession.createQuery("FROM User u WHERE u.email =:email", User.class)
                    .setParameter("email", userDTO.getEmail())
                    .getSingleResultOrNull();
            if (rs == null) {
                message = "Account not found. Please register first!";
            } else {
                try {
                    ///Verification mail sending algorithm start here
                    ResetPasswordVerificationMail resetPasswordVerificationMail = new ResetPasswordVerificationMail(rs.getEmail());
                    MailServiceProvider.getInstance().sendMail(resetPasswordVerificationMail);
                    ///verification mail sending algorithm end here

                    status = true;
                    responseObject.addProperty("uId", rs.getId());
                    message = "Check Your Email and Enter New Password!";

                } catch (HibernateException e) {
                    message = "Something went wrong. Password Reset process failed!";
                }
                hinernateSession.close();
            }
        }
        /// reset password handling code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String updatePassword(UserDTO userDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// reset password handling code-start
        if (userDTO.getPassword() == null) {
            message = "Password is required!";
        } else if (userDTO.getPassword().isBlank()) {
            message = "Password can not be empty!";
        } else if (!userDTO.getPassword().matches(Validator.PASSWORD_VALIDATION)) {
            message = "Password should be valid!";
        } else if (userDTO.getConfirmPassword() == null) {
            message = "Confirm password is required!";
        } else if (userDTO.getConfirmPassword().isBlank()) {
            message = "Confirm password can not be empty!";
        } else if (!userDTO.getPassword().equals(userDTO.getConfirmPassword())) {
            message = "Passwords do not match!";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            User rs = hibernateSession.createQuery("FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", userDTO.getEmail())
                    .getSingleResultOrNull();
            if (rs == null) {
                message = "Account not found. Please register first!";
            } else {
                Transaction transaction = hibernateSession.beginTransaction();
                rs.setPassword(userDTO.getPassword());
                try {
                    hibernateSession.merge(rs);
                    transaction.commit();
                    message = "Password Reset Successfully!";
                    status = true;
                } catch (HibernateException e) {
                    transaction.rollback();
                    message = "Something went wrong. Password Reset process failed!";
                }
            }
            hibernateSession.close();
        }
        /// reset password handling code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadCustomers() {
        JsonObject responseObject = new JsonObject();
        boolean success = false;

        try {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            List<User> userList = hibernateSession.createQuery("FROM User u ORDER BY u.id ASC", User.class).getResultList();
            JsonArray usersArray = new JsonArray();

            for (User user : userList) {
                JsonObject userObj = new JsonObject();

                userObj.addProperty("id", user.getId());
                userObj.addProperty("fullName", user.getFirstName() + " " + user.getLastName());
                userObj.addProperty("email", user.getEmail());
                userObj.addProperty("create", user.getCreatedAt().toLocalDate().toString());
                userObj.addProperty("update", user.getUpdatedAt().toLocalDate().toString());
                userObj.addProperty("status", user.getStatus().getValue());

                usersArray.add(userObj);
            }

            responseObject.add("customers", usersArray);
            success = true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        responseObject.addProperty("status", success);
        return AppUtil.GSON.toJson(responseObject);
    }
}
