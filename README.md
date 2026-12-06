# Biblioteca Universitaria API

API REST con Spring Boot, Spring Security/JWT, JPA/Hibernate y PostgreSQL para registrar libros, usuarios, préstamos y devoluciones.

## Requisitos

- Java 17 o superior
- PostgreSQL 14 o superior
- Maven Wrapper incluido (no necesitas instalar Maven)

## Configurar PostgreSQL

1. Crea la base de datos:

```sql
CREATE DATABASE biblioteca;
```

2. Verifica que PostgreSQL esté activo en el puerto `5432`.
3. Cambia las variables si tu usuario o contraseña no son las predeterminadas:

```text
DB_URL=jdbc:postgresql://localhost:5432/biblioteca
DB_USERNAME=postgres
DB_PASSWORD=tu_contrasena
JWT_SECRET=una-clave-secreta-de-al-menos-32-caracteres
JWT_EXPIRATION=86400000
ADMIN_EMAIL=admin@biblioteca.edu
ADMIN_PASSWORD=Admin123!
```

En PowerShell, desde la carpeta del proyecto, configura la contraseña de PostgreSQL y ejecuta:

```powershell
$env:DB_PASSWORD="tu_contrasena"
$env:SERVER_PORT="8080"
.\mvnw.cmd spring-boot:run
```

Si el puerto `8080` está ocupado, usa otro, por ejemplo `8090`, y abre Swagger en ese mismo puerto:

```powershell
$env:SERVER_PORT="8090"
.\mvnw.cmd spring-boot:run
```

La API estará en `http://localhost:<SERVER_PORT>` (por defecto, `8080`).

## Exportar la base de datos

En Windows, ejecuta el script desde PowerShell:

```powershell
.\scripts\export-database.ps1
```

El script solicita la contraseña de PostgreSQL de forma interactiva y guarda un respaldo SQL en `database/`. Los respaldos locales están excluidos de Git porque contienen registros de usuarios y hashes de contraseñas; no los publiques en el repositorio.

## Usuarios iniciales

La aplicación crea automáticamente los roles `ADMIN` y `USER`, además del administrador:

- Correo: `admin@biblioteca.edu`
- Contraseña: `Admin123!`

Estas credenciales son solo para desarrollo local. Cámbialas mediante `ADMIN_EMAIL` y `ADMIN_PASSWORD` antes de cualquier despliegue. Configura también un `JWT_SECRET` propio; no uses la clave de ejemplo en producción.

## Documentación

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Especificación OpenAPI: `http://localhost:8080/api-docs`
- Informe técnico PDF: [`docs/INFORME-TECNICO-Biblioteca-Universitaria.pdf`](docs/INFORME-TECNICO-Biblioteca-Universitaria.pdf)
- Fuente editable del informe: [`docs/informe-tecnico.html`](docs/informe-tecnico.html)
- Diagrama entidad-relación: [`docs/diagrama-entidad-relacion.svg`](docs/diagrama-entidad-relacion.svg)
- Evidencias y guía de capturas: [`docs/evidencias-pruebas.md`](docs/evidencias-pruebas.md)
- Resumen sanitizado de respuestas HTTP: [`docs/evidencias-api.json`](docs/evidencias-api.json)

Para generar de nuevo el informe tras editar su fuente HTML:

```powershell
.\scripts\generar-informe.ps1
```

Para guardar un resumen sanitizado de las pruebas HTTP en `docs/evidencias-api.json`, inicia primero la aplicación y ejecuta:

```powershell
.\scripts\capturar-evidencias-api.ps1 -BaseUrl "http://localhost:8090"
```

El script solicita la contraseña de administrador de forma interactiva y no guarda el JWT ni la contraseña.

## Endpoints principales

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/register` | Público | Registrar usuario USER |
| POST | `/api/auth/login` | Público | Iniciar sesión y obtener JWT |
| GET | `/api/libros?buscar=texto` | Público | Buscar libros |
| GET | `/api/libros/{id}` | Público | Obtener un libro |
| POST | `/api/libros` | ADMIN | Crear libro |
| PUT | `/api/libros/{id}` | ADMIN | Actualizar libro |
| DELETE | `/api/libros/{id}` | ADMIN | Eliminar libro |
| POST | `/api/prestamos` | ADMIN | Registrar préstamo |
| GET | `/api/prestamos/mios` | USER / ADMIN | Consultar historial propio |
| GET | `/api/prestamos/usuario/{id}` | ADMIN | Consultar historial de un usuario |
| PUT | `/api/prestamos/{id}/devolver` | ADMIN | Registrar devolución |
| GET | `/api/usuarios` | ADMIN | Listar usuarios |
| PUT | `/api/usuarios/{id}/desactivar` | ADMIN | Desactivar usuario |

Incluye el token en las rutas protegidas:

```text
Authorization: Bearer <token>
```

## Compilar y ejecutar pruebas

```powershell
mvn clean test
mvn clean package
java -jar target/biblioteca-api-1.0.0.jar
```
