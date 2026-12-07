## Ejemplo de ORM (JPA + Hibernate + MySQL)
En este ejemplo se propone un esquema de datos de una universidad, estudiantes y matrículas

## Diagrama E-R
El siguiente diagrama muestra un esquema conceptual de las relaciones
```mermaid
erDiagram
    UNIVERSITY ||..o{ STUDENT : "OneToMany / ManyToOne"
    STUDENT ||..o| TUITION : "OneToOne"
    STUDENT }o..o{ COURSE : "ManyToMany"
```