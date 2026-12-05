# Metodología de Desarrollo

El proyecto fue desarrollado utilizando el marco de trabajo ágil **Scrum**, permitiendo iteraciones rápidas, entregas funcionales y adaptabilidad a lo largo del ciclo de vida del software.

## 1. Equipo de Trabajo (CIPAS: Dev's Gang IV)
*   **Isabel Salguedo:** Product Owner, Desarrollador Backend.
*   **Diego Colmenarez:** Arquitecto de Software, Desarrollador Backend, QA.
*   **Jhon Osorio:** Scrum Master, Desarrollador Backend, QA.
*   **Sebastian Arango:** Desarrollador Backend, DevOps.

## 2. Épicas del Proyecto
El backlog del producto se dividió en dos grandes épicas para separar la lógica de negocio pura de la infraestructura tecnológica:

*   **Épica 1: Motor de cálculo de nómina:** Desarrollo del núcleo del negocio (independiente de frameworks). Automatiza la liquidación por tipo de empleado garantizando cálculos financieros válidos.
*   **Épica 2: Servicio REST con persistencia PostgreSQL:** Exposición del motor a través de una API HTTP, persistencia en base de datos, simulación de la integración con Recursos Humanos y empaquetado del software.

## 3. Desarrollo por Sprints
El proyecto se ejecutó en **dos Sprints de una semana** cada uno.

### Sprint 1: Motor de cálculo (Core)
*   **Objetivo:** Construir el dominio y los casos de uso sin depender de Spring o bases de datos.
*   **Tareas clave:**
    *   Creación de calculadoras para empleados (Asalariados, Por Horas, Por Comisión, Temporales).
    *   Implementación de objetos de valor e inmutabilidad (Dinero, Horas, etc.).
    *   Casos de uso de generación y consulta con repositorios en memoria.
*   **Entregable:** Capas de dominio y aplicación completas con un 100% de la suite de pruebas unitarias en verde.

### Sprint 2: API REST, Base de Datos y Docker
*   **Objetivo:** Exponer la lógica del Sprint 1 mediante Endpoints REST, guardar resultados y preparar el entorno para producción local.
*   **Tareas clave:**
    *   Implementación de base de datos PostgreSQL (Scripts y Repositorio JDBC).
    *   Creación de Controladores REST (`POST` y `GET`).
    *   Simulación de la API de RR.HH. usando un interceptor HTTP interno (`RestClient`).
    *   Manejo global de excepciones (`ProblemDetail`).
    *   Creación del `Dockerfile` y validaciones con Postman.
*   **Entregable:** Microservicio de nómina funcional, empaquetado en Docker, con persistencia y evidencias de pruebas automatizadas y manuales completas.