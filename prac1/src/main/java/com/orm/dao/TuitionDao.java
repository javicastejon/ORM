package com.orm.dao;


import org.hibernate.Session;
import org.hibernate.Transaction;

import com.orm.entity.Student;
import com.orm.entity.Tuition;
import com.orm.util.HibernateUtil;

import java.util.*;
import java.math.BigDecimal;

public class TuitionDao {
    public void saveTuition(int studentId, BigDecimal fee) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Student x = session.find(Student.class, studentId);
                if (x == null) throw new IllegalArgumentException("Student no encontrado: " + studentId);
                x.assignTuition(new Tuition(fee));
                // CascadeType.PERSIST desde Student al sincronizar.
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public List<Tuition> getTuitions() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                List<Tuition> result = session.createQuery("from Tuition order by id", Tuition.class).list();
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
                Tuition x = session.find(Tuition.class, id);
                if (x == null) throw new IllegalArgumentException("Tuition no encontrado: " + id);
                String result = x + "\nEstudiante: " + x.getStudent();
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void updateTuition(int id, BigDecimal fee) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Tuition x = session.find(Tuition.class, id);
                if (x == null) throw new IllegalArgumentException("Tuition no encontrado: " + id);
                x.setFee(fee);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void deleteTuition(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Tuition x = session.find(Tuition.class, id);
                if (x == null) throw new IllegalArgumentException("Tuition no encontrado: " + id);
                x.getStudent().removeTuition();
                // orphanRemoval elimina la matrícula.
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
}
