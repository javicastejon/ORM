package com.orm.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tuition")
public class Tuition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal fee;

    // Relación 1 matrícula (id_student) - 1 estudiante (padre)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, unique = true)
    private Student student;

    // Getters y setters
    public Student getStudent() { return student; }
    void setStudentInternal(Student student) { this.student = student; }
    public Tuition() {}
    public Tuition(BigDecimal fee) { this.fee = fee; }
    public int getId() { return id; }
    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }
    @Override public String toString() { return id + " | importe: " + fee; }
}
