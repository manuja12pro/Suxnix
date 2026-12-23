package lk.suxnix.gym.service;

import com.google.gson.JsonObject;
import lk.suxnix.gym.dto.AdminDTO;
import lk.suxnix.gym.entity.Brand;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class BrandService {
    public String loadAllBrands(){
        JsonObject responseObject = new JsonObject();

        /// brand loading code-start
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        List<Brand> brandList = hibernateSession.createQuery("FROM Brand b", Brand.class)
                .getResultList();
        responseObject.add("brands", AppUtil.GSON.toJsonTree(brandList));
        hibernateSession.close();
        /// brand loading code-end
        return AppUtil.GSON.toJson(responseObject);
    }

    public String addBrand(AdminDTO adminDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        ///save brand code-start
        if (adminDTO.getBrandName() == null) {
            message = "Brand is required!";
        } else if (adminDTO.getBrandName().isBlank()) {
            message = "Brand can not be empty!";
        } else if (adminDTO.getBrandName().length() < 2) {
            message = "Brand length should be at least 3 characters!";
        } else if (adminDTO.getBrandName().length() > 15) {
            message = "Brand length should be at most 15 characters!";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            Brand rs = hibernateSession.createQuery("FROM Brand b WHERE b.name =:brand", Brand.class)
                    .setParameter("brand", adminDTO.getBrandName())
                    .getSingleResultOrNull();
            if (rs != null) {
                message = "There is already exist Brand" +" "+ adminDTO.getBrandName();
            } else {
                Brand b = new Brand();
                b.setName(adminDTO.getBrandName());
                Transaction transaction = hibernateSession.beginTransaction();
                try {
                    hibernateSession.persist(b);
                    transaction.commit();
                    status = true;
                    message = "Brand has been added successfully!!";
                } catch (HibernateException e) {
                    transaction.rollback();
                    message = "Something went wrong. Adding Brand process failed!";
                }
            }
            hibernateSession.close();
        }
        /// save brand code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }
}
