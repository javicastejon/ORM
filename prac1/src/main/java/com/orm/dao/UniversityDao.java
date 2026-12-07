package com.orm.dao;



import org.hibernate.Session;
import org.hibernate.Transaction;

import com.orm.entity.Student;
import com.orm.entity.University;
import com.orm.util.HibernateUtil;

import java.util.*;
import java.math.BigDecimal;

public class UniversityDao {
    public void saveUniversity(University university) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.persist(university);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public List<University> getUniversities() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                List<University> result = session.createQuery("from University order by id", University.class).list();
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public String details(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                University x = session.find(University.class, id);
                if (x == null) throw new IllegalArgumentException("University no encontrado: " + id);
                String result = x + "\nEstudiantes: " + x.getStudents();
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void updateUniversity(int id, String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                University x = session.find(University.class, id);
                if (x == null) throw new IllegalArgumentException("University no encontrado: " + id);
                x.setName(name);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void deleteUniversity(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                University x = session.find(University.class, id);
                if (x == null) throw new IllegalArgumentException("University no encontrado: " + id);
                for (Student student : x.getStudents()) student.removeAllCourses();
                session.remove(x);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
}
