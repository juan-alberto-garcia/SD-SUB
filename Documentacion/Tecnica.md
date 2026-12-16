# Documentación técnica

[Inicio](../README.md) · [Manual](Manual.md) · [Pruebas](Pruebas.md)

## Recorrido de una solicitud

Cuando un proveedor guarda un lote, [lotes.js](../SD-SUB-Web/web/js/lotes.js) reúne los campos con `URLSearchParams` y usa Fetch para enviar un POST. Tomcat identifica el servlet mediante `@WebServlet`. El servlet lee los parámetros con `request.getParameter`, valida los campos y obtiene el proveedor a partir de la sesión. JDBC ejecuta el INSERT en MySQL y el navegador recibe una confirmación JSON.

El comprador consulta el catálogo de forma independiente. El servidor entrega los registros ordenados por identificador. JavaScript actualiza el listado sin recargar la página completa.

```mermaid
sequenceDiagram
    participant P as Proveedor
    participant T as Tomcat
    participant M as MySQL
    participant C as Comprador
    P->>T: POST registrarlote
    T->>M: Consultar proveedor activo
    M-->>T: Identificador válido
    T->>M: Insertar lote
    M-->>T: Registro creado
    T-->>P: HTTP 201 y mensaje JSON
    C->>T: GET listalotes
    T->>M: Consultar catálogo
    M-->>T: Filas de lotes
    T-->>C: HTTP 200 y lista JSON
```

## Interfaz

- [index.html](../SD-SUB-Web/web/index.html) organiza el menú, los formularios y el catálogo. [estilos.css](../SD-SUB-Web/web/css/estilos.css) define la presentación.
- [sesion.js](../SD-SUB-Web/web/js/sesion.js) consulta la sesión, procesa el registro y el acceso, y adapta los controles al participante.
- [lotes.js](../SD-SUB-Web/web/js/lotes.js) solicita y muestra los lotes. Usa `async/await` para esperar las respuestas de Fetch. El temporizador de 5 segundos y el evento `visibilitychange` determinan cuándo volver a consultar. El tiempo de actualización también depende de la red y del servidor.

## Archivos Java

Los [servlets y clases auxiliares](../SD-SUB-Web/src/java/app) se agrupan en el paquete `app`. Los [objetos de datos](../SD-SUB-Web/src/java/bean) pertenecen a `bean`.

| Archivo | Responsabilidad |
| --- | --- |
| `Lote.java` | Representa una fila del catálogo. Usa BigDecimal para el precio. |
| `Participante.java` | Transporta identificador, nombre, correo, tipo y estado. Excluye la contraseña y su hash. |
| `Seguridad.java` | Genera y verifica hashes PBKDF2 con HMAC-SHA256, sal aleatoria y 600 000 iteraciones. |
| `Sesion.java` | Comprueba la sesión y consulta si el participante es un proveedor activo. |
| `registrarparticipante.java` | Valida nombre, correo, contraseña y tipo. Inserta la cuenta y detecta correos duplicados. |
| `iniciarsesion.java` | Verifica credenciales y estado. Sustituye la sesión anterior y guarda el identificador en HttpSession. También consulta la sesión vigente. |
| `cerrarsesion.java` | Invalida la sesión existente. La cuenta permanece registrada. |
| `listalotes.java` | Recorre el ResultSet, crea un objeto Lote por fila y convierte el ArrayList a JSON con Gson. |
| `registrarlote.java` | Valida precio y fechas. Inserta el lote con el identificador del proveedor autenticado. |
| `modificarlote.java` | Actualiza nombre, descripción, precio y fechas si coinciden lote, propietario y estado programado. |
| `eliminarlote.java` | Borra un lote propio programado y controla conflictos de integridad referencial. |

## Rutas utilizadas por el navegador

Todas las rutas parten de `/SD-SUB-Web/`. Los formularios envían parámetros codificados y los servlets devuelven los datos o mensajes en JSON. Los campos de lote son `nombre`, `descripcion`, `precio`, `inicio` y `fin`. Las fechas usan el formato local del formulario, por ejemplo `2026-12-20T16:30`.

| Método y ruta | Parámetros | Éxito |
| --- | --- | --- |
| POST `registrarparticipante` | nombre, correo, contrasena, tipo | 201 |
| POST `iniciarsesion` | correo, contrasena | 200 con participante |
| GET `iniciarsesion` | Sesión del navegador | 200 con participante |
| POST `cerrarsesion` | Sesión del navegador | 200 |
| GET `listalotes` | Ninguno | 200 con arreglo de lotes |
| POST `registrarlote` | Campos de lote | 201 |
| POST `modificarlote` | id_lote y campos de lote | 200 |
| POST `eliminarlote` | id_lote | 200 |

Tomcat aplica un intervalo de inactividad de 30 minutos a la sesión. Las solicitudes periódicas que incluyen la sesión pueden mantenerla activa. Los servlets de escritura comprueban los permisos en el servidor. Para editar y eliminar, la condición SQL exige que coincidan `id_lote`, `id_proveedor` y `estado = 'programado'`.

## Modelo relacional

![Relaciones entre participantes, lotes, pujas y cierres](imagenes/diagrama-er.png)

El [script SQL](../BaseDatos/subastas_2627.sql) define cuatro tablas.

- **participantes** exige un correo único. Cada proveedor puede publicar varios lotes.
- **lotes_subasta** referencia al participante mediante `id_proveedor`. Exige precio positivo y cierre posterior a la apertura. El estado inicial es `programado`. El listado muestra el estado guardado en MySQL.
- **pujas** relaciona participante y lote con un monto positivo.
- **transacciones_cierre** admite un resultado por lote. La clave foránea compuesta exige que la puja ganadora pertenezca al mismo lote. Un cierre sin ofertas requiere una puja ganadora nula.

Las dos últimas tablas forman parte del diseño para la siguiente etapa.
