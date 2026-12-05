# Módulo de Nómina

Módulo desarrollado en Java que simula el componente de liquidación salarial dentro de un sistema ERP. Su propósito es procesar la información contractual de los empleados (proveniente del área de Recursos Humanos), calcular la nómina mensual aplicando las reglas de negocio correspondientes y exponer los resultados mediante una **API REST**.

El alcance de este repositorio se centra en la lógica de liquidación salarial, la validación de invariantes del negocio y la persistencia de las nóminas generadas. La integración con Recursos Humanos está simulada.

## Stack Tecnológico y Criterios de Diseño

- **Lenguaje Principal:** Java 21 (uso de *Records*, *Sealed Interfaces* y *Pattern Matching*).
- **Framework:** Spring Boot 4 (Web, Validation, JDBC).
- **Base de datos:** PostgreSQL.
- **Contenedores:** Docker.
- **Arquitectura:** Arquitectura Onion (diseño por capas desacopladas: `domain`, `application`, `infrastructure`).
- **Calidad de Software:** Aplicación de principios SOLID, Código Limpio (Clean Code), manejo de objetos de valor inmutables y pruebas unitarias.

## Funcionalidades Clave

- **Cálculo Polimórfico:** Procesamiento diferenciado de salarios según el tipo de vinculación del trabajador (Asalariado, Por Horas, Por Comisión y Temporal).
- **Gestión de Beneficios y Deducciones:** Aplicación automática de la retención de pensión (4 %) y asignación de beneficios adicionales (bono de alimentación, bonos por antigüedad y fondo de ahorro). La ARL la asume la empresa y no se descuenta al empleado.
- **Validación de Reglas de Negocio:** Control estricto de datos de entrada y resultados para impedir inconsistencias financieras (bloqueo de salarios netos negativos, horas trabajadas negativas o montos de ventas menores a cero).
- **API REST:** Generación y consulta de nóminas por empleado y período, con una sola nómina permitida por empleado y período.

## Estructura del Proyecto

- `src/main/java/`: Código fuente dividido en las capas `domain`, `application` e `infrastructure`.
- `src/main/resources/`: Configuración, `schema.sql` y colección de Postman.
- `src/test/java/`: Suite de pruebas unitarias del dominio, casos de uso y API.
- `docs/`: Documentación detallada del proyecto.
- `Dockerfile`: Imagen de la API.

## Documentación Adicional

Para mantener este archivo conciso, el detalle técnico, arquitectónico y metodológico se encuentra alojado en el directorio [`/docs`](./docs), donde podrás consultar:

- **Especificación de Requisitos (SRS):** Detalle de las reglas de negocio y casos de uso.
- **Metodología de Trabajo:** Organización del equipo (CIPAS), e implementación de la metodología SCRUM.

---

## Ejecución en local con Docker (Windows)

Esta guía levanta la API y la base de datos con Docker en Windows 10 u 11. **No necesitas instalar Java, Maven ni un editor de código**: Docker compila y ejecuta todo.

### Requisitos

| Herramienta | Para qué | Dónde obtenerla |
|---|---|---|
| Docker Desktop | Ejecutar la API y PostgreSQL | https://www.docker.com/products/docker-desktop |
| Postman (opcional) | Probar la API con interfaz gráfica | https://www.postman.com/downloads/ |

La integración con Recursos Humanos es un *stub* interno, así que no hace falta levantar ningún otro servicio.

### Paso 1. Obtener el proyecto

Elige una opción:

- **Con Git:** abre PowerShell y ejecuta:
  ```powershell
  git clone <URL_DEL_REPOSITORIO>
  ```
- **Con el archivo .zip:** haz clic derecho sobre el `.zip` y elige **Extraer todo...**. Debe quedar una carpeta normal; no sirve dejarlo comprimido.

### Paso 2. Abrir PowerShell en la carpeta del proyecto

Entra a la carpeta que contiene directamente los archivos `Dockerfile`, `pom.xml` y `src`. A veces el zip crea una carpeta dentro de otra con el mismo nombre; debes entrar hasta la que tiene esos archivos.

En el Explorador de archivos, haz clic en la barra de direcciones, escribe `powershell` y presiona Enter. También puedes usar `cd` con la ruta, por ejemplo:

```powershell
cd "C:\Users\TuUsuario\Downloads\Sistema-de-Nomina--main"
```

Comprueba que estás en el lugar correcto:

```powershell
dir
```

Deben aparecer `Dockerfile`, `pom.xml` y `src`.

### Paso 3. Iniciar Docker Desktop

Abre **Docker Desktop** y espera a que indique que está en ejecución. Verifica:

```powershell
docker --version
docker ps
```

Si `docker ps` muestra un error de conexión, Docker todavía no terminó de iniciar.

### Paso 4. Crear la red y la base de datos

```powershell
docker network create nomina-net
```

```powershell
docker run -d --name nomina-db --network nomina-net -e POSTGRES_DB=nomina -e POSTGRES_USER=nomina -e POSTGRES_PASSWORD=nomina123 -p 5432:5432 postgres:16
```

La primera vez descarga la imagen de PostgreSQL, lo que puede tardar unos minutos. Verifica que esté lista:

```powershell
docker logs nomina-db
```

Debe aparecer `database system is ready to accept connections`.

> La tabla `payroll` se crea sola cuando arranca la API (`schema.sql`).

### Paso 5. Construir la imagen de la API

```powershell
docker build -t nomina-api .
```

No olvides el punto final. La primera vez tarda varios minutos porque descarga Maven y las dependencias. Termina bien cuando aparece `naming to docker.io/library/nomina-api:latest` y ningún error en rojo.

### Paso 6. Ejecutar la API

Escribe el comando completo en una sola línea:

```powershell
docker run -d --name nomina-api --network nomina-net -e DB_URL=jdbc:postgresql://nomina-db:5432/nomina -e DB_USER=nomina -e DB_PASSWORD=nomina123 -p 8080:8080 nomina-api
```

> Dentro de la red de Docker, la base de datos se llama `nomina-db`, no `localhost`. Por eso `DB_URL` apunta a `nomina-db`.

Revisa que haya arrancado:

```powershell
docker logs nomina-api
```

Busca la línea `Started NominaApplication in X seconds`. La API queda disponible en **http://localhost:8080**.

Confirma que ambos contenedores están activos:

```powershell
docker ps
```

Deben aparecer `nomina-db` y `nomina-api` con estado `Up`.

### Paso 7. Probar la API

#### Empleados de prueba (simulados por RR. HH.)

| Empleado | Tipo de contrato | ID |
|---|---|---|
| Ana Gómez | Asalariado | `11111111-1111-1111-1111-111111111111` |
| Luis Pérez | Por horas | `22222222-2222-2222-2222-222222222222` |
| Marta Ruiz | Por comisión | `33333333-3333-3333-3333-333333333333` |
| Carlos Díaz | Temporal | `44444444-4444-4444-4444-444444444444` |

#### Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/employees/{employeeId}/payrolls` | Genera la nómina de un período |
| `GET` | `/api/employees/{employeeId}/payrolls` | Lista las nóminas del empleado |
| `GET` | `/api/employees/{employeeId}/payrolls/{period}` | Consulta la nómina de un período (`yyyy-MM`) |

El cuerpo del `POST` lleva el período y, según el tipo de contrato, un dato adicional: `hoursWorked` para empleados por horas y `sales` para empleados por comisión.

#### Opción A: con Postman (interfaz gráfica)

1. Abre Postman. Si te pide iniciar sesión, usa la opción de continuar sin cuenta.
2. Haz clic en **Import** y selecciona el archivo `src\main\resources\Nomina.postman_collection.json`.
3. Haz clic derecho sobre la colección **Nomina** y elige **Run collection**.
4. Ejecuta las carpetas en orden: *1. Generar nómina*, *2. Consultar* y *3. Errores esperados*. Todas las verificaciones deben aparecer en PASS.

Si ya generaste nóminas para `2026-11`, las peticiones de la carpeta 1 responderán `409`. Cambia la variable `period` de la colección a otro mes, por ejemplo `2026-12`.

#### Opción B: desde PowerShell

En PowerShell, `curl` es un alias de otro comando, por eso se usa `Invoke-RestMethod`.

Generar la nómina de Ana (asalariada):

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/employees/11111111-1111-1111-1111-111111111111/payrolls -ContentType "application/json" -Body '{"period": "2026-11"}' | ConvertTo-Json
```

Generar la nómina de Luis (por horas, requiere `hoursWorked`):

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/employees/22222222-2222-2222-2222-222222222222/payrolls -ContentType "application/json" -Body '{"period": "2026-11", "hoursWorked": 45}' | ConvertTo-Json
```

Generar la nómina de Marta (por comisión, requiere `sales`):

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/employees/33333333-3333-3333-3333-333333333333/payrolls -ContentType "application/json" -Body '{"period": "2026-11", "sales": 30000000}' | ConvertTo-Json
```

Listar las nóminas de Ana:

```powershell
Invoke-RestMethod -Uri http://localhost:8080/api/employees/11111111-1111-1111-1111-111111111111/payrolls | ConvertTo-Json -Depth 5
```

Consultar la nómina de Luis de un período:

```powershell
Invoke-RestMethod -Uri http://localhost:8080/api/employees/22222222-2222-2222-2222-222222222222/payrolls/2026-11 | ConvertTo-Json
```

Si repites la generación de una nómina, PowerShell muestra un error en rojo con `409 (Conflict)`. Es el comportamiento esperado: el sistema no permite dos nóminas del mismo empleado en el mismo período.

#### Respuestas esperadas

| Situación | Código HTTP |
|---|---|
| Nómina generada | `201 Created` |
| Consulta o listado correcto | `200 OK` |
| Solicitud mal formada (sin período, formato inválido, UUID inválido) | `400 Bad Request` |
| Empleado o nómina inexistente | `404 Not Found` |
| Nómina ya generada para ese período | `409 Conflict` |
| Regla de negocio incumplida (horas o ventas negativas, datos faltantes) | `422 Unprocessable Entity` |

#### Verificar los datos guardados (opcional)

```powershell
docker exec -it nomina-db psql -U nomina -d nomina -c "SELECT employee_name, period, gross, net FROM payroll;"
```

### Paso 8. Ejecutar las pruebas unitarias (JUnit)

Sin instalar Java ni Maven, con Docker abierto y desde la carpeta del proyecto:

```powershell
docker run --rm -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-21 mvn -B test
```

La primera vez descarga las dependencias y tarda unos minutos. Al final debe aparecer `Tests run: 53, Failures: 0, Errors: 0` y `BUILD SUCCESS`. Los reportes detallados quedan en `target\surefire-reports\`.

### Paso 9. Detener, reanudar y limpiar

Detener los contenedores:

```powershell
docker stop nomina-api nomina-db
```

Volver a encenderlos sin reconstruir nada:

```powershell
docker start nomina-db nomina-api
```

Borrar todo y empezar de cero:

```powershell
docker rm -f nomina-api nomina-db
docker network rm nomina-net
```

Si modificas el código, reconstruye la imagen y recrea el contenedor de la API:

```powershell
docker build -t nomina-api .
docker rm -f nomina-api
```

Después repite el comando `docker run` del Paso 6.