import lk.suxnix.gym.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import lk.suxnix.gym.entity.Status;

public class Test {
    public static void main(String[] args) {
        System.out.println("Starting Hibernate...");

        // Build the SessionFactory from hibernate.cfg.xml
        SessionFactory sessionFactory = new Configuration()
                .configure("hibernate.cfg.xml")   // Loads your config file
                .addAnnotatedClass(Status.class)  // Add entity classes
                .buildSessionFactory();

        // Open a session to trigger schema creation
        Session session = sessionFactory.openSession();
        session.beginTransaction();

        System.out.println("Hibernate initialized. Tables should be created.");

        // Commit & close
        session.getTransaction().commit();
        session.close();
        sessionFactory.close();

        System.out.println("Done.");
    }
}
