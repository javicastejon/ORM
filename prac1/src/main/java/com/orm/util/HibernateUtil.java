package com.orm.util;

import java.util.Properties;

import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;
import org.hibernate.service.ServiceRegistry;

import com.orm.entity.Course;
import com.orm.entity.Student;
import com.orm.entity.Tuition;
import com.orm.entity.University;

public class HibernateUtil {
    private static SessionFactory sessionFactory;
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            Configuration configuration = new Configuration();
            Properties settings = new Properties();
            settings.put(Environment.DRIVER, "com.mysql.cj.jdbc.Driver");
            settings.put(Environment.URL, System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/hibernate_db"));
            settings.put(Environment.USER, System.getenv().getOrDefault("DB_USER", "root"));
            settings.put(Environment.PASS, System.getenv().getOrDefault("DB_PASSWORD", "root"));
            settings.put(Environment.SHOW_SQL, System.getenv().getOrDefault("SHOW_SQL", "true"));
            settings.put(Environment.FORMAT_SQL, "true");
            settings.put(Environment.HBM2DDL_AUTO, "update");
            configuration.setProperties(settings);
            configuration.addAnnotatedClass(Student.class);
            configuration.addAnnotatedClass(Tuition.class);
            configuration.addAnnotatedClass(University.class);
            configuration.addAnnotatedClass(Course.class);
            ServiceRegistry registry = new StandardServiceRegistryBuilder().applySettings(settings).build();
            try { sessionFactory = configuration.buildSessionFactory(registry); }
            catch (RuntimeException e) { StandardServiceRegistryBuilder.destroy(registry); throw e; }
        }
        return sessionFactory;
    }
    public static void close() { if (sessionFactory != null) { sessionFactory.close(); sessionFactory = null; } }
}
