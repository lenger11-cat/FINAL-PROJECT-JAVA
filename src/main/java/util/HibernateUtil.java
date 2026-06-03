package util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;

import model.*;

public class HibernateUtil {
    private static SessionFactory sessionFactory;

    static {
        try {
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");

            configuration.addAnnotatedClass(ChuDe.class);
            configuration.addAnnotatedClass(TuVung.class);
            configuration.addAnnotatedClass(NguoiDung.class);
            configuration.addAnnotatedClass(NguoiDungTuVung.class);
            configuration.addAnnotatedClass(LichSuLamBai.class);

            ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties()).build();

            sessionFactory = configuration.buildSessionFactory(serviceRegistry);
            System.out.println("====== KẾT NỐI DATABASE THÀNH CÔNG ======");

        } catch (Throwable ex) {
            System.err.println("====== LỖI KẾT NỐI DATABASE: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}