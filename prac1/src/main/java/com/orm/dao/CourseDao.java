package com.orm.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.orm.entity.Course;
import com.orm.entity.Student;
import com.orm.util.HibernateUtil;

import java.util.*;
import java.math.BigDecimal;

public class CourseDao {
    public void saveCourse(Course course) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.persist(course);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public List<Course> getCourses() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                List<Course> result = session.createQuery("from Course order by id", Course.class).list();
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
                Course x = session.find(Course.class, id);
                if (x == null) throw new IllegalArgumentException("Course no encontrado: " + id);
                String result = x + "\nEstudiantes: " + x.getStudents();
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void updateCourse(int id, String name, BigDecimal fee) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Course x = session.find(Course.class, id);
                if (x == null) throw new IllegalArgumentException("Course no encontrado: " + id);
                x.setName(name);
                x.setFee(fee);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void deleteCourse(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Course x = session.find(Course.class, id);
                if (x == null) throw new IllegalArgumentException("Course no encontrado: " + id);
                for (Student student : new HashSet<>(x.getStudents())) student.removeCourse(x);
                session.flush();
                session.remove(x);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
}
