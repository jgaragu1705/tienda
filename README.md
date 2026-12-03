

# Tienda online

Proyecto final del módulo de Desarrollo Web en Entorno Servidor (DWES), correspondiente al ciclo formativo de Desarrollo de Aplicaciones Web (DAW).

## Tecnologías utilizadas

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring Data JPA
- Spring Security
- Thymeleaf
- MySQL 8.0
- Docker Compose

## Requisitos previos

- Java 21
- Docker Desktop
- Git

## Base de datos

La base de datos se ejecuta mediante Docker Compose.

Para iniciar el contenedor de MySQL:

```bash
docker compose up -d
```

La configuración de la base de datos se encuentra en el archivo `docker-compose.yml`.

## Ejecución del proyecto

Para iniciar la aplicación desde Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación estará disponible en:

`http://localhost:8080`

