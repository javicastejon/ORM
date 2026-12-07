package com.orm;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Scanner;

import com.orm.dao.CourseDao;
import com.orm.dao.StudentDao;
import com.orm.dao.TuitionDao;
import com.orm.dao.UniversityDao;
import com.orm.entity.Course;
import com.orm.entity.Student;
import com.orm.entity.Tuition;
import com.orm.entity.University;
import com.orm.util.HibernateUtil;

public class Main {
private final Scanner in = new Scanner(System.in);
    private final StudentDao students = new StudentDao();
    private final UniversityDao universities = new UniversityDao();
    private final CourseDao courses = new CourseDao();
    private final TuitionDao tuitions = new TuitionDao();
    public static void main(String[] args) {
        Main app = new Main();
        try { HibernateUtil.getSessionFactory(); app.run(); }
        finally { HibernateUtil.close(); app.in.close(); }
    }
    private void run() {
        while (true) {
            System.out.println("""
                === GESTIÓN ACADÉMICA ===
                1. Estudiantes
                2. Universidades
                3. Matrículas
                4. Cursos
                5. Inscribir estudiante en curso
                6. Quitar estudiante de curso
                0. Salir
                """);
            int option = number("Opción", true);
            if (option == 0) return;
            try {
                switch (option) {
                    case 1 -> studentMenu();
                    case 2 -> universityMenu();
                    case 3 -> tuitionMenu();
                    case 4 -> courseMenu();
                    case 5 -> { students.addCourse(id("Estudiante"), id("Curso")); System.out.println("Inscripción procesada."); }
                    case 6 -> { students.removeCourse(id("Estudiante"), id("Curso")); System.out.println("Baja procesada."); }
                    default -> System.out.println("Opción inválida");
                }
            } catch (RuntimeException e) { error(e); }
        }
    }
    private int submenu(String title) {
        System.out.println("\n--- " + title + " ---\n1. Crear\n2. Listar\n3. Buscar por ID (detalle)\n4. Modificar\n5. Eliminar\n0. Volver");
        return number("Opción", true);
    }
    private void studentMenu() {
        while (true) { try { switch (submenu("Estudiantes")) {
            case 0 -> { return; }
            case 1 -> { universities.getUniversities().forEach(System.out::println); int u = id("Universidad"); students.saveStudent(new Student(text("Nombre"), text("Apellidos"), text("Email")), u); ok(); }
            case 2 -> students.getStudents().forEach(System.out::println);
            case 3 -> System.out.println(students.details(id("Estudiante")));
            case 4 -> { students.updateStudent(id("Estudiante"), text("Nombre"), text("Apellidos"), text("Email")); ok(); }
            case 5 -> { int id = id("Estudiante"); if (confirm("Se eliminará también su matrícula e inscripciones")) { students.deleteStudent(id); ok(); } }
            default -> System.out.println("Opción inválida");
        } } catch (RuntimeException e) { error(e); } }
    }
    private void universityMenu() {
        while (true) { try { switch (submenu("Universidades")) {
            case 0 -> { return; }
            case 1 -> { universities.saveUniversity(new University(text("Nombre"))); ok(); }
            case 2 -> universities.getUniversities().forEach(System.out::println);
            case 3 -> System.out.println(universities.details(id("Universidad")));
            case 4 -> { universities.updateUniversity(id("Universidad"), text("Nombre")); ok(); }
            case 5 -> { int id = id("Universidad"); if (confirm("Se eliminarán también TODOS sus estudiantes y matrículas")) { universities.deleteUniversity(id); ok(); } }
            default -> System.out.println("Opción inválida");
        } } catch (RuntimeException e) { error(e); } }
    }
    private void tuitionMenu() {
        while (true) { try { switch (submenu("Matrículas")) {
            case 0 -> { return; }
            case 1 -> { tuitions.saveTuition(id("Estudiante"), fee()); ok(); }
            case 2 -> tuitions.getTuitions().forEach(System.out::println);
            case 3 -> System.out.println(tuitions.details(id("Matrícula")));
            case 4 -> { tuitions.updateTuition(id("Matrícula"), fee()); ok(); }
            case 5 -> { int id = id("Matrícula"); if (confirm("Eliminar matrícula")) { tuitions.deleteTuition(id); ok(); } }
            default -> System.out.println("Opción inválida");
        } } catch (RuntimeException e) { error(e); } }
    }
    private void courseMenu() {
        while (true) { try { switch (submenu("Cursos")) {
            case 0 -> { return; }
            case 1 -> { courses.saveCourse(new Course(text("Nombre"), fee())); ok(); }
            case 2 -> courses.getCourses().forEach(System.out::println);
            case 3 -> System.out.println(courses.details(id("Curso")));
            case 4 -> { courses.updateCourse(id("Curso"), text("Nombre"), fee()); ok(); }
            case 5 -> { int id = id("Curso"); if (confirm("Eliminar curso y sus inscripciones, no estudiantes")) { courses.deleteCourse(id); ok(); } }
            default -> System.out.println("Opción inválida");
        } } catch (RuntimeException e) { error(e); } }
    }
    private String text(String prompt) {
        while (true) { System.out.print(prompt + ": "); String s = in.nextLine().trim(); if (!s.isEmpty()) return s; }
    }
    private int number(String prompt, boolean zero) {
        while (true) { try { int n = Integer.parseInt(text(prompt)); if (n > 0 || (zero && n == 0)) return n; } catch (NumberFormatException ignored) { } System.out.println("Número inválido"); }
    }
    private int id(String entity) { return number("ID " + entity, false); }
    private BigDecimal fee() {
        while (true) { try { BigDecimal n = new BigDecimal(text("Importe (euros)").replace(',', '.')).setScale(2, RoundingMode.UNNECESSARY); if (n.signum() >= 0 && n.precision() <= 10) return n; } catch (ArithmeticException | NumberFormatException ignored) { } System.out.println("Importe inválido"); }
    }
    private boolean confirm(String message) { return text(message + " ¿Continuar? (s/n)").equalsIgnoreCase("s"); }
    private void ok() { System.out.println("Operación confirmada."); }
    private void error(RuntimeException e) { if (e instanceof java.util.NoSuchElementException) throw e; System.out.println("Error: " + e.getMessage()); }
}