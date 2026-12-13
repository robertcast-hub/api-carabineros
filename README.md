# API Carabineros (Spring Boot)

Microservicio REST de la **Aplicación Carabineros** (app Android). Guarda usuarios, alumnos, grupos y documentos
en PostgreSQL (**Neon**) y está desplegado en **Render**.

- **Integrantes:** Roberto Castro · Claudio Osorio (DSY1105, Evaluación Final Transversal)
- **App Android que consume esta API:** https://github.com/robertcast-hub/AplicacionCarabineros
- **Planificación (Trello):** https://trello.com/b/N2oeqrks/aplicacioncarabineros
- **Tecnologías:** Kotlin · Spring Boot 4 · Spring Data JPA · PostgreSQL (Neon) · Docker · Render
- **URL en producción:** `https://api-carabineros.onrender.com` *(ajustar si Render asigna otra)*

## Endpoints

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/api/salud` | Comprueba que la API está encendida | 200 |
| POST | `/api/usuarios` | Registrar usuario | 201, 409 correo repetido |
| POST | `/api/usuarios/login` | Iniciar sesión | 200, 401 |
| GET | `/api/usuarios/{id}` | Buscar usuario | 200, 404 |
| PUT | `/api/usuarios/{id}` | Editar usuario | 200, 404, 409 |
| POST | `/api/alumnos` | Agregar alumno | 201, 409 RUT repetido |
| GET | `/api/alumnos` | Listar alumnos | 200 |
| GET | `/api/alumnos/sin-grupo` | Alumnos sin grupo | 200 |
| GET | `/api/alumnos/{id}` | Buscar alumno | 200, 404 |
| POST | `/api/grupos` | Crear grupo (transaccional) | 201, 400, 404, 409 |
| GET | `/api/grupos` | Grupos con integrantes | 200 |
| POST | `/api/documentos` | Subir PDF/Word (multipart, máx. 10 MB) | 201, 400, 404 |
| GET | `/api/documentos/usuario/{id}` | Documentos de un usuario | 200 |
| GET | `/api/documentos/{id}/archivo` | Descargar archivo | 200, 404 |
| DELETE | `/api/documentos/{id}` | Eliminar documento | 204, 404 |
| POST | `/api/rubricas` | Crear rúbrica con criterios (transaccional) | 201, 400, 404 |
| GET | `/api/rubricas` | Listar rúbricas con sus criterios | 200 |
| GET | `/api/rubricas/{id}` | Buscar rúbrica | 200, 404 |
| DELETE | `/api/rubricas/{id}` | Eliminar rúbrica (si no tiene evaluaciones) | 204, 404, 409 |
| POST | `/api/evaluaciones` | Evaluar alumno o grupo; calcula puntaje y nota | 201, 400, 404 |
| GET | `/api/evaluaciones/rubrica/{id}` | Resultados de una rúbrica | 200 |
| GET | `/api/evaluaciones/alumno/{id}` | Historial de notas de un alumno | 200 |

## Estructura

```
src/main/kotlin/com/app/carabineros/
├── model/        Entidades JPA (tablas): Usuario, Alumno, Grupo, Documento,
│                 Rubrica, Criterio, Evaluacion, DetalleEvaluacion + Calificaciones (nota 1-7)
├── repository/   Interfaces JpaRepository (consultas a la base de datos)
└── controller/   Endpoints REST (@RestController)
```

Flujo de una petición: **App (Retrofit) → Controller → Repository → Neon (PostgreSQL)**

## Rúbricas y nota

- Cada criterio tiene un puntaje máximo. Al evaluar se elige un nivel por criterio:
  **Logrado 100% · Medianamente logrado 60% · Por lograr 30% · No logrado 0%**.
- La nota se calcula **en el servidor** (`model/Calificaciones.kt`) con la escala chilena 1,0–7,0 y 60% de exigencia:
  - bajo el 60%: `1 + 3 · obtenido / (0,6 · máximo)`
  - desde el 60%: `4 + 3 · (obtenido − 0,6 · máximo) / (0,4 · máximo)`
- Evaluación grupal: se guarda una evaluación por cada integrante (misma nota).
- Usuario: campo `rol` = `Docente` o `Instructor` (solo etiqueta; se muestra como "Evaluado por: Instructor …").

## Pruebas

`src/test/kotlin/.../CalificacionesTest.kt`: 8 pruebas del cálculo de nota (no necesitan base de datos).

## Ejecutar en tu PC

1. Copia `.env.ejemplo` como `.env` y completa los datos de Neon (el `.env` no se sube a GitHub).
2. En VS Code abre la terminal (`Ctrl + ñ`) y ejecuta:
   ```
   .\mvnw spring-boot:run
   ```
3. Prueba en el navegador: `http://localhost:8080/api/salud`

## Seguridad de credenciales

La contraseña de la base de datos **no está en el código**: `application.yaml` lee `DB_URL`, `DB_USER` y
`DB_PASSWORD` desde variables de entorno (en Render) o desde `.env` (en local).

## Cómo la usa la app (flujo de integración)

App (`ApiService` + Retrofit) → `ApiClient` con `BuildConfig.API_URL` → **Controller** → **Repository** → **Neon**.
Ejemplo: en la app, *Evaluar* → `POST /api/evaluaciones` → `EvaluacionController` valida los niveles, calcula la nota
con `Calificaciones.nota()` y guarda la evaluación y sus detalles en una transacción (`@Transactional`).
