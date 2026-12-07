package com.orm.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "university")
public class University {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String name;

    // 1 universidad (padre) - N estudiantes
    @OneToMany(mappedBy = "university", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Student> students = new ArrayList<>();

    // Getters y setters
    public List<Student> getStudents() { return Collections.unmodifiableList(students); }
    void addStudentInternal(Student student) { students.add(student); }
    public void removeStudent(Student student) {
        if (students.remove(student)) student.removeAllCourses();
        // El estudiante se elimina por orphanRemoval; no se reasigna a otra universidad.
    }
    public University() {}
    public University(String name) { this.name = name; }
    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    @Override public String toString() { return id + " | " + name; }
}
