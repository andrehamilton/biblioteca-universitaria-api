# Evidencias de pruebas — Biblioteca Universitaria API

Fecha de las pruebas: 6 de diciembre de 2026. Entorno local: Spring Boot, PostgreSQL 18.7 y Swagger UI/solicitudes HTTP.

> Las evidencias describen resultados observados durante las pruebas del proyecto. No se incluyen JWT ni contraseñas. Para la entrega final, adjunta capturas propias de Swagger/Postman donde se vea la ruta, el código HTTP y la respuesta; recorta u oculta tokens y datos de autenticación.

## Resultados observados

| Caso | Operación | Resultado observado | Qué demuestra |
|---|---|---|---|
| Inicio de sesión de administrador | `POST /api/auth/login` | `200 OK`, rol `ADMIN` en la respuesta | Autenticación y emisión de JWT |
| Acceso a operación administrativa sin autorización válida | `POST /api/libros` | `403 Forbidden` | La API restringe las operaciones administrativas |
| Consulta del catálogo | `GET /api/libros` | `200 OK`, 11 libros en el catálogo | Lectura pública del catálogo persistido |
| Consulta administrativa de usuarios | `GET /api/usuarios` | `200 OK`, 15 usuarios (1 administrador y 14 estudiantes) | Administración de cuentas y control por rol |
| Alta de libro autenticada | `POST /api/libros` | `201 Created`, libro de prueba con ID 1 | Autorización ADMIN y persistencia |
| Registro de estudiante | `POST /api/auth/register` | `201 Created` | Alta de usuario con rol USER |
| Registro de préstamo | `POST /api/prestamos` | `201 Created`, estado `PRESTADO` | Integración de usuario, libro, stock y préstamo |
| Consulta administrativa de préstamos | `GET /api/prestamos` | `200 OK`, 15 préstamos: 12 `PRESTADO` y 3 `DEVUELTO` | Persistencia, consulta y estados de devolución |

Las cantidades corresponden a los datos de demostración existentes durante la sesión de prueba; las rutas de listado devuelven los registros actuales de la base `biblioteca`.

## Repetir y capturar las pruebas

1. Inicia la aplicación desde la carpeta del proyecto con `.\mvnw.cmd spring-boot:run` y confirma el puerto configurado.
2. Abre Swagger en `http://localhost:8090/swagger-ui.html` (o sustituye `8090` por el puerto que muestra Spring Boot).
3. Ejecuta `POST /api/auth/login` con una cuenta ADMIN. No captures ni compartas el JWT.
4. Autoriza Swagger con el JWT recién emitido.
5. Ejecuta `GET /api/libros`, `GET /api/prestamos` y `GET /api/usuarios`; guarda capturas que incluyan la ruta, el código HTTP y parte de la respuesta.
6. Para evidencia de autorización, cierra sesión en Swagger y prueba una operación administrativa sin token; registra el `401/403` devuelto.
7. Recorta u oculta tokens, contraseñas, hashes BCrypt y correos personales antes de insertar capturas en el informe PDF.

## Capturas pendientes de adjuntar

- [ ] Swagger: login exitoso (`200`) con token oculto.
- [ ] Swagger: catálogo de libros (`200`).
- [ ] Swagger: listado administrativo de préstamos (`200`).
- [ ] Swagger: creación de libro (`201`) o préstamo (`201`).
- [ ] Swagger: acceso sin autorización (`401/403`).

Este archivo no contiene capturas falsas; las capturas deben ser tomadas de la ejecución local que se presentará al docente.
