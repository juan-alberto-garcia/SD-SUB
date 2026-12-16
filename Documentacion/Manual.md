# Manual de instalación y uso

[Inicio](../README.md) · [Pruebas](Pruebas.md)

## 1. Preparar el entorno

La configuración de referencia usa Windows 11, NetBeans 32, JDK 21, Apache Ant, Tomcat 10.1 y MySQL 8.4. En NetBeans, comprueba que Tomcat esté registrado en **Servicios → Servidores**. Revisa que `SD-SUB-Web/web/WEB-INF/lib` contenga Gson y MySQL Connector/J.

| Componente | Configuración local |
| --- | --- |
| Servidor web | `http://localhost:8085/SD-SUB-Web/` |
| MySQL | `127.0.0.1:3306` |
| Esquema | `subastas_2627` |
| Usuario JDBC | `sd_sub_app` |
| Contraseña JDBC | Variable de entorno `SDSUB_DB_CONTRASENA` |

## 2. Preparar MySQL

En una instalación nueva, abre [subastas_2627.sql](../BaseDatos/subastas_2627.sql) en un cliente MySQL con permisos para crear el esquema y ejecuta el archivo completo. Si ya tienes datos, comprueba las tablas existentes antes de continuar. El script crea las tablas sin comprobar si existen y tampoco crea la cuenta de conexión.

Solicita al administrador la cuenta local `sd_sub_app` con acceso de lectura e inserción en `participantes` y de lectura, inserción, actualización y eliminación en `lotes_subasta`. Las cuentas de comprador y proveedor se crean después desde la interfaz.

Desde PowerShell prueba el acceso con la contraseña de la cuenta MySQL.

```powershell
mysql -h 127.0.0.1 -P 3306 -u sd_sub_app -p subastas_2627
```

En la consola de MySQL comprueba el destino y las dos tablas utilizadas por la aplicación.

```sql
SELECT DATABASE(), CURRENT_USER();
SELECT COUNT(*) FROM participantes;
SELECT COUNT(*) FROM lotes_subasta;
```

Un conteo de cero es válido en una instalación nueva.

## 3. Configurar y ejecutar la aplicación

1. Abre **Variables de entorno** de Windows. Crea la variable de usuario `SDSUB_DB_CONTRASENA` con la contraseña de la cuenta MySQL. Mantén este valor fuera del repositorio.
2. Reinicia NetBeans y el Tomcat que ejecuta el proyecto para que reciban la variable. Si Tomcat corre como servicio, revisa el entorno de la cuenta que inicia ese servicio.
3. Abre el proyecto Ant `SD-SUB-Web`. En sus propiedades selecciona JDK 21, Tomcat 10.1 y el contexto `/SD-SUB-Web`.
4. Ejecuta **Clean and Build** y luego **Run**. Comprueba en la salida el puerto y el contexto de despliegue.
5. Abre [listalotes](http://localhost:8085/SD-SUB-Web/listalotes). Una respuesta HTTP 200 con una lista JSON, incluso `[]`, confirma que el servlet pudo consultar el catálogo. Después abre la [página principal](http://localhost:8085/SD-SUB-Web/).

## 4. Usar el sistema

### Crear una cuenta

En **Mi cuenta**, selecciona **Crear cuenta**. Escribe nombre, correo y contraseña de 8 a 128 caracteres. Elige comprador o proveedor. Usa un correo distinto por cuenta. Después del registro, selecciona **Iniciar sesión** e introduce las credenciales.

### Publicar un lote

Con una cuenta de proveedor, selecciona **Registrar lote**. Escribe nombre, descripción y un precio positivo con hasta dos decimales. Elige una fecha de cierre posterior a la apertura. Pulsa **Guardar** y comprueba que aparezca la tarjeta con estado *Programado*.

### Modificar o retirar un lote

En un lote propio programado, pulsa **Editar**, cambia los datos y guarda. **Cancelar** descarta la edición en curso. Para retirar un lote de prueba, pulsa **Eliminar** y confirma. La eliminación borra el registro.

### Consultar como comprador

Abre el catálogo en otro navegador e inicia sesión como comprador. Mantén visible la pestaña para observar las actualizaciones. Al terminar, pulsa **Cerrar sesión** en cada navegador.
