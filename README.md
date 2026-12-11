# Syllabus Planner

Organizador inteligente de syllabus, evaluaciones, carga de estudio y horarios universitarios.

## Stack Tecnológico

* **Backend:** Java 21, Spring Boot, Spring Data JPA, Spring Security (JWT), Bean Validation, SpringDoc OpenAPI (Swagger)
* **Base de Datos:** PostgreSQL
* **Frontend (planificado):** Angular + HTML/CSS
* **Control de Versiones:** Git / GitHub

## Estructura Inicial del Proyecto (Día 1)

* `src/main/java/com/matrenteria/syllabusplanner/` — Punto de entrada y paquetes del dominio.
* `src/main/resources/application.properties` — Configuración base de la aplicación y conexión JDBC a PostgreSQL (usando marcador para contraseña local).
* `pom.xml` — Gestión de dependencias y compilación con Maven.

## Configuración Local de Base de Datos

1. Crea una base de datos en PostgreSQL llamada `syllabus_planner_db`.
2. Reemplaza `TU_CONTRASEÑA_POSTGRES` en `src/main/resources/application.properties` solo en tu entorno local (no subas credenciales reales al repositorio).
3. Ejecuta la aplicación desde IntelliJ IDEA o mediante `./mvnw spring-boot:run`.

## Roadmap (MVP de 14 días)

* **Día 1:** Inicialización del repositorio, configuración Maven/IntelliJ, `.gitignore`, `README.md` y `application.properties`.
* **Día 2:** Diseño de entidades JPA, relaciones y validación de esquema en PostgreSQL.
* **Días siguientes:** Autenticación JWT, endpoints REST, lógica de planificación de estudio e integración con Angular.