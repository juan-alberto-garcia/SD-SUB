# Pruebas y demostración

[Inicio](../README.md) · [Instalación](Manual.md) · [Referencia técnica](Tecnica.md)

## Prueba con dos navegadores

Usa una base de pruebas. Abre dos navegadores o perfiles distintos para mantener sesiones independientes. Las dos ventanas deben quedar visibles. Los resultados siguientes son los criterios de aceptación para repetir la demostración.

| Paso | Acción | Resultado esperado |
| --- | --- | --- |
| 1 | Crear una cuenta de proveedor y otra de comprador con correos distintos. Iniciar sesión en cada navegador. | Cada menú identifica su cuenta y tipo. Solo el proveedor ve el registro de lotes. |
| 2 | Como proveedor, publicar «Consola de prueba» por 15 000.00, con apertura mañana y cierre al día siguiente. | El servidor responde 201 y la tarjeta aparece como programada. |
| 3 | En el comprador, abrir F12 y seleccionar Red. Filtrar por `listalotes`. | Se observan solicitudes GET periódicas y el lote aparece tras una consulta correcta, sin recarga manual. |
| 4 | Como proveedor, editar el precio a 13 000.00. | El mismo lote refleja el nuevo precio en ambos navegadores. |
| 5 | Consultar en MySQL la fila creada con la consulta inferior. | El proveedor coincide con la cuenta que publicó el lote y el precio es 13000.00. |
| 6 | Eliminar únicamente el lote de prueba y confirmar. | Desaparece de ambas vistas. La consulta deja de mostrar ese identificador. |
| 7 | Cerrar sesión y recargar la página. | Se conserva el catálogo público y desaparecen los controles de proveedor. |

```sql
SELECT l.id_lote, l.nombre, l.precio_inicial, l.estado,
       p.id_participante, p.nombre AS proveedor
FROM lotes_subasta AS l
JOIN participantes AS p ON p.id_participante = l.id_proveedor
WHERE l.nombre = 'Consola de prueba'
ORDER BY l.id_lote DESC;
```

## Validaciones

| Caso | Comportamiento esperado |
| --- | --- |
| Repetir el registro con el mismo correo | El servidor devuelve 409 y conserva una sola cuenta. |
| Precio cero o cierre anterior a la apertura | El formulario o el servidor rechaza el registro. Si llega al servlet, devuelve 400. |
| Abrir el catálogo con otra cuenta de proveedor | Los lotes ajenos carecen de controles de edición y eliminación. |
| Consultar un lote abierto o cerrado | El propietario tampoco puede editarlo ni eliminarlo. |
| Consultar la sesión sin iniciar sesión | GET `iniciarsesion` devuelve 401. El catálogo sigue disponible. |

## Diagnóstico

| Síntoma | Comprobación |
| --- | --- |
| MySQL local devuelve 1045 | La instancia respondió y rechazó la autenticación. Verifica la cuenta MySQL, su host autorizado y la contraseña configurada en el entorno que inició Tomcat. |
| Error 404 en la página de inicio | Revisa la ruta de contexto del despliegue y la existencia de `web/index.html` y `build/web/index.html`. |
| Puerto 8085 ocupado | Confirma si Tomcat ya está ejecutándose antes de iniciar otra instancia. |
| Error 500 en el catálogo | Consulta la excepción en la salida de Tomcat. Revisa el controlador JDBC, el esquema y la variable de entorno. |
| El comprador tarda en ver un cambio | Mantén la pestaña visible y revisa la respuesta de la próxima consulta a `listalotes` en Red. |

### Conexión institucional pendiente

La configuración actual de los servlets usa MySQL local. En la prueba desde la red Wi-Fi, el servidor de la facultad respondió al ping, pero la conexión TCP al puerto 3306 falló antes de la autenticación. La causa sigue pendiente de confirmar con el responsable del servicio. Mantener separadas las credenciales locales y las institucionales.
