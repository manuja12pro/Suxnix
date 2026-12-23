package lk.suxnix.gym.service;

import com.google.gson.JsonObject;
import lk.suxnix.gym.dto.AdminDTO;
import lk.suxnix.gym.entity.Storage;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class StorageService {
    public String loadAllStorage() {
        JsonObject responseObject = new JsonObject();

        /// storage loading code-start
        Session hibernatesession = HibernateUtil.getSessionFactory().openSession();
        List<Storage> storageList = hibernatesession.createQuery("FROM Storage s", Storage.class)
                .getResultList();
        responseObject.add("storages", AppUtil.GSON.toJsonTree(storageList));
        hibernatesession.close();
        /// storage loading code-end
        return AppUtil.GSON.toJson(responseObject);
    }

    public String addStorage(AdminDTO adminDTO) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// save storage code-start
        if (adminDTO.getStorageName() == null) {
            message = "Storage is required! ";
        } else if (adminDTO.getStorageName().isBlank()) {
            message = "Storage can not be empty!";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            Storage rs = hibernateSession.createQuery("FROM Storage s WHERE s.value =:value", Storage.class)
                    .setParameter("value", adminDTO.getStorageName())
                    .getSingleResultOrNull();
            if (rs != null) {
                message = "There is already exist storage" + " " + adminDTO.getStorageName();
            } else {
                Storage s = new Storage();
                s.setValue(adminDTO.getStorageName());
                Transaction transaction = hibernateSession.beginTransaction();
                try {
                    hibernateSession.persist(s);
                    transaction.commit();
                    status = true;
                    message = "Storage has been successfully added!";
                } catch (HibernateException e) {
                    transaction.rollback();
                    message = "Something went wrong. Adding Storage process failed!";
                }
            }
            hibernateSession.close();
        }
        /// save storage code-end
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }
}
