# SD-SUB

**Sistema Distribuido de Subastas y Licitaciones en Línea**  
Sistemas Distribuidos · Ingeniería en Computación

SD-SUB permite que un proveedor publique lotes y que los compradores consulten el catálogo desde otro navegador. Cada lote muestra descripción, precio inicial, fechas de apertura y cierre, y estado.

## Guías

- [Instalación y uso](Documentacion/Manual.md) — MySQL, NetBeans, Tomcat y manejo de cuentas.
- [Documentación técnica](Documentacion/Tecnica.md) — arquitectura, archivos Java, rutas HTTP y modelo de datos.
- [Pruebas y demostración](Documentacion/Pruebas.md) — dos navegadores, permisos, persistencia y diagnóstico de conexión.
- [Script de creación de la base de datos](BaseDatos/subastas_2627.sql)

## Alcance actual

| Participante | Operaciones |
| --- | --- |
| Visitante | Consultar lotes, crear cuenta e iniciar sesión. |
| Comprador | Consultar el catálogo y cerrar sesión. |
| Proveedor | Consultar y registrar lotes. Puede editar o eliminar sus propios lotes mientras estén programados. |

El navegador consulta el catálogo cada cinco segundos mientras la pestaña está visible. Al volver a la pestaña, solicita los datos de nuevo.

El esquema incluye tablas para pujas y resultados. Quedan pendientes el registro de ofertas, la gestión de pujas concurrentes, los cambios automáticos de estado, la adjudicación, la exportación del historial y el servicio auxiliar de puja rápida.

## Ejecución local

1. Preparar MySQL 8.4 con el esquema `subastas_2627`, el usuario `sd_sub_app` y la variable de entorno `SDSUB_DB_CONTRASENA` según el [manual](Documentacion/Manual.md).
2. Abrir `SD-SUB-Web` en NetBeans con JDK 21 y Apache Tomcat 10.1. Ejecutar **Clean and Build** y luego **Run**.
3. Abrir [SD-SUB en el puerto 8085](http://localhost:8085/SD-SUB-Web/) y comprobar el [listado JSON](http://localhost:8085/SD-SUB-Web/listalotes).

## Diseño inicial

La [maqueta](Documentacion/imagenes/Maqueta.png) y la [primera interfaz](Documentacion/imagenes/interfaz.jpg) corresponden al inicio del desarrollo.

![Diagrama entidad-relación de SD-SUB](Documentacion/imagenes/diagrama-er.png)
