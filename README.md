<p align="center">
  <img src="docs/banner.svg" alt="Réplica de Spotify con Spring Boot y SQL Server" width="100%" />
</p>

# Réplica de Spotify

Aplicación web inspirada en Spotify, hecha con **Spring Boot** y **SQL Server**. Tiene dos caras: la del **cliente**, que explora música, arma playlists y elige un plan de suscripción, y la del **administrador**, que gestiona el catálogo, los usuarios y consulta reportes.

> Proyecto de aprendizaje sin relación con Spotify AB. Solo replica la idea del servicio.

## Funcionalidades

**Cliente**
- Registro e inicio de sesión.
- Explorar **canciones, álbumes y artistas**, y ver el detalle de cada uno.
- Crear y editar **playlists**, y agregar o quitar canciones.
- **Top de canciones** más escuchadas.
- Planes de **suscripción** (gratis y premium) con confirmación.

**Administrador**
- Gestión completa (crear, editar, listar) de **géneros, artistas, álbumes, canciones, playlists, suscripciones y usuarios**.
- **Reportes** del uso de la plataforma, con consultas SQL a medida.

## Tecnologías

| Capa | Tecnología |
|---|---|
| Backend | Java 25, Spring Boot 4 (Web MVC, Data JPA, Security) |
| Base de datos | Microsoft SQL Server, con Hibernate |
| Vistas | Thymeleaf, HTML, CSS y JavaScript |
| Arquitectura | Capas `controller` → `services` → `repository` → `domain` |

El modelo de datos incluye usuarios (gratis y premium por herencia), artistas, álbumes, canciones, géneros, playlists, suscripciones y el historial de escucha de cada usuario.

## Cómo ejecutarlo

1. Ten **SQL Server** en marcha y crea una base vacía llamada `spotify`. Las tablas se crean solas al iniciar.
2. En `Proyecto-Bases-Spotify/src/main/resources/application.properties`, ajusta la conexión: puerto (`1434` por defecto), usuario y contraseña.
3. Ejecuta (requiere Java 25 y Maven):

```bash
cd Proyecto-Bases-Spotify
mvn spring-boot:run
```

4. Abre http://localhost:5001

## Contexto

Proyecto académico del curso de Bases de Datos, desarrollado en equipo durante mis estudios de Ingeniería en Sistemas (ya graduado del diplomado).

**Equipo**
- [Denilson Quesada Chaves](https://github.com/DenilsonCR)
- [Carlos Eduardo Rodríguez Torres](https://github.com/CarlosRTRT)
- [Andrés](https://github.com/baltodanoandres18-create)
- [Junior Rivas](https://github.com/juniorrivas08)
- [Jeferson Gómez](https://github.com/JefersonGomez)
