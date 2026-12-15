# SD-SUB

**Sistema Distribuido de Subastas y Licitaciones en Línea**

## Descripción

Aplicación web para la gestión de subastas en línea. Permite registrar participantes, administrar lotes de productos, realizar ofertas y consultar los resultados de las subastas.

El sistema utiliza un servicio auxiliar desarrollado en Java para validar tokens de puja rápida y registrar temporalmente las ofertas recibidas antes de su almacenamiento definitivo.

## Tecnologías

### Frontend
- HTML5
- CSS3
- JavaScript
- Fetch API y async/await

### Backend
- Java 21
- Jakarta Servlets
- Gson
- Apache Tomcat 10.1
- Apache Ant

### Servicio auxiliar
- Java
- HTTP
- JSON

### Base de datos
- MySQL 8.4
- JDBC
- MySQL Connector/J
- InnoDB

## Funcionalidades

- Registro y autenticación de participantes.
- Administración de lotes de subasta.
- Registro y validación de pujas.
- Control de transacciones concurrentes.
- Cierre de subastas y adjudicación.
- Consulta y exportación del historial.

## Entorno de desarrollo

- Windows 11.
- Apache NetBeans 32.
- Eclipse Temurin JDK 21.
- Apache Tomcat 10.1.
- MySQL Community Server 8.4.

La base de datos se desarrollará inicialmente en una instancia local por el momento.

## Organización del proyecto

La estructura prevista contempla:

- `SD-SUB-Web/`: aplicación web y Servlets.
- `SD-SUB-Servicio/`: servicio auxiliar Java.
- `BaseDatos/scripts/`: creación y configuración de la base de datos.
- `Documentacion/`: documentación técnica.
- `Pruebas/`: verificaciones del sistema.

## Desarrollo

El proyecto se desarrolla por módulos. Cada funcionalidad se implementa, prueba y documenta.