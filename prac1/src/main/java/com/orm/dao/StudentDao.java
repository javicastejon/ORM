package com.orm.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.orm.entity.Course;
import com.orm.entity.Student;
import com.orm.entity.University;
import com.orm.util.HibernateUtil;

public class StudentDao {
    public void saveStudent(Student student, int universityId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                University u = session.find(University.class, universityId);
                if (u == null) throw new IllegalArgumentException("University no encontrado: " + universityId);
                student.assignUniversity(u);
                session.persist(student);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public List<Student> getStudents() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                List<Student> result = session.createQuery("from Student order by id", Student.class).list();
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
                Student x = session.find(Student.class, id);
                if (x == null) throw new IllegalArgumentException("Student no encontrado: " + id);
                String result = x + "\nUniversidad: " + x.getUniversity() + "\nMatrícula: " + x.getTuition() + "\nCursos: " + x.getCourses();
                tx.commit();
                return result;
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void updateStudent(int id, String firstName, String lastName, String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Student x = session.find(Student.class, id);
                if (x == null) throw new IllegalArgumentException("Student no encontrado: " + id);
                x.setFirstName(firstName);
                x.setLastName(lastName);
                x.setEmail(email);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void deleteStudent(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Student x = session.find(Student.class, id);
                if (x == null) throw new IllegalArgumentException("Student no encontrado: " + id);
                x.getUniversity().removeStudent(x);
                // orphanRemoval elimina el estudiante al hacer flush.
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void addCourse(int id, int courseId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Student x = session.find(Student.class, id);
                if (x == null) throw new IllegalArgumentException("Student no encontrado: " + id);
                Course c = session.find(Course.class, courseId);
                if (c == null) throw new IllegalArgumentException("Course no encontrado: " + courseId);
                x.addCourse(c);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
    public void removeCourse(int id, int courseId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Student x = session.find(Student.class, id);
                if (x == null) throw new IllegalArgumentException("Student no encontrado: " + id);
                Course c = session.find(Course.class, courseId);
                if (c == null) throw new IllegalArgumentException("Course no encontrado: " + courseId);
                x.removeCourse(c);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
}
