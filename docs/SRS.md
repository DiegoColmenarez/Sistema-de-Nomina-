# Especificación de Requisitos de Software (SRS) - Módulo de Nómina

Este documento describe los requerimientos para la API REST del Módulo de Nómina, encargada de liquidar y almacenar el salario de los empleados basándose en su tipo de contratación.

## 1. Stakeholders (Actores)
*   **Operador de nómina:** Actor principal que solicita la generación, listado y consulta.
*   **Recursos Humanos (Simulado):** Provee la información laboral y contractual.
*   **Empleados:** Beneficiarios de la liquidación.

## 2. Reglas de Negocio Principales (RN)
El sistema soporta 4 tipos de empleados, cada uno con reglas de liquidación específicas:

1.  **Asalariados:** Reciben salario base. Si tienen $>5$ años de antigüedad, obtienen un bono del $10\%$. Reciben beneficio de alimentación de $\$1.000.000$.
2.  **Por Horas:** Pago por horas trabajadas. Las horas $>40$ semanales se pagan como extras ($1.5 \times$ tarifa). Reciben fondo de ahorro ($2\%$ del bruto) si tienen $>1$ año de antigüedad. No reciben bonos ni alimentación.
3.  **Por Comisión:** Salario base. Si las ventas superan los $\$20.000.000$, reciben un $3\%$ de comisión. Reciben beneficio de alimentación de $\$1.000.000$.
4.  **Temporales:** Solo reciben su salario fijo. Sin bonos ni beneficios adicionales.

**Reglas Generales:**
*   Deducción de Pensión: $4\%$ sobre el salario bruto (sin incluir bonos). ARL asumida por la empresa.
*   Unicidad: Solo se permite **una nómina por empleado y período** (formato `YYYY-MM`).
*   Validaciones: No se permiten horas, ventas o salarios netos negativos.

## 3. Requisitos Funcionales (RF)
*   **Integración RRHH:** Consultar datos contractuales del empleado vía HTTP (simulado mediante interceptor interno).
*   **Cálculo (Motor de Nómina):** Identificar el tipo de empleado y calcular dinámicamente salario bruto, horas extras, comisiones, bonos, beneficios, deducciones y salario neto.
*   **Gestión de Nóminas:**
   *   Generar y guardar nóminas en la base de datos (evitando duplicados).
   *   Listar el historial de nóminas de un empleado (ordenado del más reciente al más antiguo).
   *   Consultar el detalle de una nómina específica por ID de empleado y período.
*   **Gestión de Errores:** Manejo uniforme de errores HTTP (400, 404, 409, 422, 500, 502).

## 4. Requisitos No Funcionales (RNF)
*   **Stack Tecnológico:** Java 21, Spring Boot.
*   **Arquitectura:** Arquitectura Onion (separación estricta en capas: Dominio, Aplicación, Infraestructura) y principios SOLID.
*   **Persistencia:** PostgreSQL con restricciones de integridad (Unique constraints, Check $>0$).
*   **Precisión:** Uso de `BigDecimal` para cálculos financieros.
*   **Calidad:** Pruebas unitarias y de integración con JUnit.
*   **Despliegue:** Contenedorización con Docker y variables de entorno (`.env`) para configuración.