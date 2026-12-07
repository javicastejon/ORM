package com.orm.entity;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "student")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "first_name", nullable = false)
    private String firstName;
    @Column(name = "last_name", nullable = false)
    private String lastName;
    @Column(nullable = false, unique = true)
    private String email;

    // 1 estudiante(primaria) - 1 matrícula
    @OneToOne(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Tuition tuition;

    // N estudiantes - 1 universidad (primaria)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "university_id", nullable = false)
    private University university;

    /**
     * Tabla relacional N - M
     * N students - M courses
     */
    @ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(name = "student_course", joinColumns = @JoinColumn(name = "student_id"), inverseJoinColumns = @JoinColumn(name = "course_id"))
    private Set<Course> courses = new HashSet<>();

    // Getters y setters
    public Tuition getTuition() {
        return tuition;
    }

    public University getUniversity() {
        return university;
    }

    public Set<Course> getCourses() {
        return Collections.unmodifiableSet(courses);
    }

    public void assignUniversity(University university) {
        if (this.university != null)
            throw new IllegalStateException("Universidad ya asignada");
        this.university = Objects.requireNonNull(university);
        university.addStudentInternal(this);
    }

    public void assignTuition(Tuition tuition) {
        if (this.tuition != null || tuition.getStudent() != null)
            throw new IllegalStateException("Matrícula ya asignada");
        this.tuition = tuition;
        tuition.setStudentInternal(this);
    }

    public void removeTuition() {
        if (tuition != null) {
            tuition.setStudentInternal(null);
            tuition = null;
        }
    }

    public void addCourse(Course course) {
        if (courses.add(course))
            course.addStudentInternal(this);
    }

    public void removeCourse(Course course) {
        if (courses.remove(course))
            course.removeStudentInternal(this);
    }

    public void removeAllCourses() {
        for (Course course : new HashSet<>(courses))
            removeCourse(course);
    }

    public Student() {
    }

    public Student(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return id + " | " + firstName + " " + lastName + " | " + email;
    }
}
