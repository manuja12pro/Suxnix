package lk.suxnix.gym.service;

import com.google.gson.JsonObject;
import lk.suxnix.gym.entity.City;
import lk.suxnix.gym.util.AppUtil;
import lk.suxnix.gym.util.HibernateUtil;
import org.hibernate.Session;

import java.util.List;

public class CityService {
    public String loadAllCities() {
        JsonObject responseObject = new JsonObject();

        /// city loading code-start
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        List<City> cityList = hibernateSession.createQuery("FROM City c", City.class).getResultList();
        responseObject.add("cities", AppUtil.GSON.toJsonTree(cityList));
        hibernateSession.close();
        /// city loading code-end
        return AppUtil.GSON.toJson(responseObject);
    }
}
