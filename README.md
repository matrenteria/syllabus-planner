# Syllabus Planner

Organizador inteligente de syllabus, evaluaciones, carga de estudio y horarios universitarios.

## Stack Tecnológico

* **Lenguaje:** Java 21
* **Framework:** Spring Boot 4.0.8 (Maven)
* **Persistencia:** Spring Data JPA, Hibernate y PostgreSQL
* **Seguridad:** Spring Security y JWT (`jjwt` 0.11.5)
* **Validación y mapeo:** Jakarta Bean Validation (`spring-boot-starter-validation`) y ModelMapper
* **Utilidades y documentación:** Lombok, Spring Boot DevTools y SpringDoc OpenAPI (Swagger UI)

## Requisitos Previos

* JDK 21 instalado y configurado en el entorno / IDE
* Maven o Maven Wrapper (`mvnw` / `mvnw.cmd`)
* PostgreSQL en ejecución con la base de datos `syllabus_planner_db` creada

## Configuración Local

1. Asegúrate de tener creada la base de datos `syllabus_planner_db` en PostgreSQL.
2. Configura las variables de entorno o propiedades de conexión en `src/main/resources/application.properties`:

```properties
spring.application.name=syllabus-planner
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/syllabus_planner_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update