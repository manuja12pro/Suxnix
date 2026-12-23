package lk.suxnix.gym.service;

import com.google.gson.JsonObject;
import lk.suxnix.gym.dto.AdminDTO;
import lk.suxnix.gym.entity.Category;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CategoryService {
    public String loadAllCategories() {
        JsonObject responseObject = new JsonObject();

        /// category loading-start
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        List<Category> categoryList = hibernateSession.createQuery("SELECT DISTINCT c.name FROM Category c", Category.class)
                .getResultList();
        responseObject.add("categories", AppUtil.GSON.toJsonTree(categoryList));
        hibernateSession.close();
        /// category loading-end
        return AppUtil.GSON.toJson(responseObject);
    }

    public String addCategory(AdminDTO adminDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// save category code-start
        if (adminDTO.getCategoryName() == null) {
            message = "Category name is required!";
        } else if (adminDTO.getCategoryName().isBlank()) {
            message = "Category name can not be empty!";
        } else if (adminDTO.getCategoryName().length() < 2) {
            message = "Category name length should be at least 3 characters!";
        } else if (adminDTO.getCategoryName().length() > 15) {
            message = "Category name length should be at most 15 characters!";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
                Category rs = hibernateSession.createQuery("FROM Category c WHERE c.name =:categoryName", Category.class)
                        .setParameter("categoryName", adminDTO.getCategoryName())
                        .getSingleResultOrNull();
                if (rs != null) {
                    message = "There is already exist Category" + " " + adminDTO.getCategoryName();
                } else {
                    Category c = new Category();
                    c.setName(adminDTO.getCategoryName());
                    Transaction transaction = hibernateSession.beginTransaction();
                    try {
                        hibernateSession.persist(c);
                        transaction.commit();
                        status = true;
                        message = "Category has been added successfully!";
                    } catch (HibernateException e) {
                        transaction.rollback();
                        message = "Something went wrong. Adding Category process failed!";
                    }
                }
                hibernateSession.close();
        }
        /// save category code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }
}
