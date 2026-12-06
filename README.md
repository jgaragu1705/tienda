# Tienda online

Proyecto final del módulo de **Desarrollo Web en Entorno Servidor (DWES)**, del ciclo formativo de **Desarrollo de Aplicaciones Web (DAW)**.

El proyecto consiste en desarrollar una tienda online utilizando Spring Boot, con una interfaz web renderizada en el servidor mediante Thymeleaf y una API REST.

## Tecnologías utilizadas

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring Data JPA
- Hibernate
- Spring Security
- Thymeleaf
- MySQL 8.0
- Docker Compose

## Requisitos previos

Para ejecutar el proyecto es necesario tener instalados:

- Java 21
- Docker Desktop
- Git

## Base de datos

La aplicación utiliza MySQL 8.0 como sistema gestor de bases de datos. El servicio se ejecuta mediante Docker Compose.

### Configuración de la base de datos

| Parámetro | Valor |
|---|---|
| Base de datos | `tienda` |
| Usuario | `tienda_user` |
| Contraseña | `tienda1234` |
| Puerto | `3306` |

Estas credenciales son únicamente para el entorno local de desarrollo.

### Iniciar la base de datos

Desde la carpeta raíz del proyecto, ejecutar:

```bash
docker compose up -d
```

Para comprobar que el contenedor está funcionando:

```bash
docker ps
```

### Detener la base de datos

```bash
docker compose down
```

Los datos se conservan mediante un volumen de Docker.

## Ejecución del proyecto

Una vez iniciada la base de datos, ejecutar la aplicación desde la carpeta raíz del proyecto.

**En Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**En Linux y macOS:**

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en:

http://localhost:8080

## Usuarios de prueba

Al arrancar la aplicación por primera vez, si las ocho tablas de la base de datos están vacías, se crean automáticamente los datos iniciales, incluidos los siguientes usuarios:

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `Admin123!` | ADMIN |
| `gestor` | `Gestor123!` | GESTOR |
| `cliente` | `Cliente123!` | CLIENTE |

Estas cuentas permiten acceder a la aplicación con los tres roles disponibles.

Las contraseñas se almacenan cifradas mediante BCrypt. Los usuarios y contraseñas indicados son exclusivamente para pruebas en el entorno de desarrollo.

## Repositorio

Repositorio público de GitHub:

https://github.com/jgaragu1705/tienda
