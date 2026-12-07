package com.orm.entity;

import jakarta.persistence.*;
import java.util.*;
import java.math.BigDecimal;

@Entity
@Table(name = "course")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal fee;

     /**
     * Tabla relacional N - M
     * N cursos - M estudiantes
     */   
    @ManyToMany(mappedBy = "courses")
    private Set<Student> students = new HashSet<>();

    // Getters y setters
    public Set<Student> getStudents() { return Collections.unmodifiableSet(students); }
    void addStudentInternal(Student student) { students.add(student); }
    void removeStudentInternal(Student student) { students.remove(student); }
    public Course() {}
    public Course(String name, BigDecimal fee) { this.name = name; this.fee = fee; }
    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }
    @Override public String toString() { return id + " | " + name + " | importe: " + fee; }
}
