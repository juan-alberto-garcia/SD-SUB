/*
 * Operaciones CRUD de lotes de subasta.
 * Comunicación con los Servlets mediante Fetch.
 */

// Consultar los lotes registrados
async function listarLotes() {

    const contenedor = document.getElementById("listaLotes");

    try {

        // Solicitar los registros al Servlet
        const respuesta = await fetch("listalotes");

        if (!respuesta.ok) {
            throw new Error("Error al consultar los lotes");
        }

        // Convertir la respuesta JSON
        const lotes = await respuesta.json();

        // Limpiar los registros anteriores
        contenedor.replaceChildren();

        // Verificar si existen lotes
        if (lotes.length === 0) {

            contenedor.textContent = "No hay lotes registrados.";
            return;
        }

        // Recorrer los lotes obtenidos
        for (const lote of lotes) {

            const producto = document.createElement("div");

            producto.className = "producto";

            // Nombre del lote
            const nombre = document.createElement("h3");

            nombre.textContent = lote.nombre;

            // Descripción del producto
            const descripcion = document.createElement("p");

            descripcion.textContent = lote.descripcion;

            // Precio inicial en moneda mexicana
            const precio = document.createElement("p");

            precio.className = "precio";

            precio.textContent = "Precio inicial: " +
                    lote.precio_inicial.toLocaleString("es-MX", {
                        style: "currency",
                        currency: "MXN"
                    });

            // Fecha de apertura
            const inicio = document.createElement("p");

            inicio.textContent = "Fecha de apertura: "
                    + lote.fecha_inicio;

            // Fecha de cierre
            const fin = document.createElement("p");

            fin.textContent = "Fecha de cierre: "
                    + lote.fecha_fin;

            // Estado de la subasta
            const estado = document.createElement("p");

            estado.className = "estado " + lote.estado;

            estado.textContent = "Estado: " + lote.estado;

            // Agregar la información al producto
            producto.append(nombre, descripcion, precio,
                    inicio, fin, estado);

            // Mostrar las opciones únicamente al proveedor
            // propietario de un lote programado
            if (lote.estado === "programado"
                    && esProveedor()
                    && lote.id_proveedor
                    === participanteActual.id_participante) {

                // Botón para modificar
                const editar = document.createElement("button");

                editar.textContent = "Editar";

                editar.className = "btnEditar";

                editar.onclick = function () {

                    editarLote(lote);
                };

                // Botón para eliminar
                const eliminar = document.createElement("button");

                eliminar.textContent = "Eliminar";

                eliminar.className = "btnEliminar";

                eliminar.onclick = function () {

                    eliminarLote(lote.id_lote, lote.nombre);
                };

                producto.append(editar, eliminar);
            }

            // Incorporar el producto al listado
            contenedor.appendChild(producto);
        }

    } catch (error) {

        contenedor.textContent = "Error al cargar los lotes.";

        console.error(error);
    }
}


// Mostrar el formulario de registro
function mostrarFormulario() {

    if (!esProveedor()) {

        alert("Debe iniciar sesión como proveedor.");
        return;
    }

    const formulario = document.getElementById("formLote");

    formulario.reset();

    document.getElementById("id_lote").value = "";

    document.getElementById("tituloFormulario").textContent =
            "Registrar lote";

    formulario.hidden = false;
}


// Limpiar y ocultar el formulario
function ocultarFormulario() {

    const formulario = document.getElementById("formLote");

    formulario.reset();

    document.getElementById("id_lote").value = "";

    formulario.hidden = true;
}


// Recuperar los datos del lote seleccionado
function editarLote(lote) {

    const formulario = document.getElementById("formLote");

    document.getElementById("tituloFormulario").textContent =
            "Modificar lote";

    // Recuperar los datos existentes
    document.getElementById("id_lote").value = lote.id_lote;

    document.getElementById("nombre").value = lote.nombre;

    document.getElementById("descripcion").value =
            lote.descripcion;

    document.getElementById("precio").value =
            lote.precio_inicial;

    // Adaptar las fechas al formato datetime-local
    document.getElementById("inicio").value =
            lote.fecha_inicio.replace(" ", "T");

    document.getElementById("fin").value =
            lote.fecha_fin.replace(" ", "T");

    // Mostrar el formulario
    formulario.hidden = false;

    formulario.scrollIntoView({
        behavior: "smooth"
    });
}


// Registrar o modificar un lote
async function guardarLote(evento) {

    evento.preventDefault();

    // Verificar el tipo de participante
    if (!esProveedor()) {

        alert("Debe iniciar sesión como proveedor.");
        return;
    }

    // Recuperar la información del formulario
    const id = document.getElementById("id_lote").value;

    const nombre = document.getElementById("nombre").value.trim();

    const descripcion =
            document.getElementById("descripcion").value.trim();

    const precio = document.getElementById("precio").value;

    const inicio = document.getElementById("inicio").value;

    const fin = document.getElementById("fin").value;

    // Validar los campos obligatorios
    if (!nombre || !descripcion || !precio || !inicio || !fin) {

        alert("Todos los campos son obligatorios.");
        return;
    }

    // Validar el precio
    if (Number(precio) <= 0) {

        alert("El precio debe ser mayor a cero.");
        return;
    }

    // Validar las fechas
    if (fin <= inicio) {

        alert("La fecha de cierre debe ser posterior a la apertura.");
        return;
    }

    // Preparar los parámetros de la solicitud
    const datos = new URLSearchParams();

    datos.append("nombre", nombre);
    datos.append("descripcion", descripcion);
    datos.append("precio", precio);
    datos.append("inicio", inicio);
    datos.append("fin", fin);

    // Seleccionar el Servlet correspondiente
    let servlet = "registrarlote";

    // Si existe un identificador se modifica el lote
    if (id !== "") {

        datos.append("id_lote", id);

        servlet = "modificarlote";
    }

    // Evitar solicitudes repetidas
    const boton = document.querySelector(
            "#formLote button[type='submit']"
            );

    boton.disabled = true;

    try {

        // Enviar los datos al servidor
        const respuesta = await fetch(servlet, {
            method: "POST",
            body: datos
        });

        const resultado = await respuesta.json();

        if (respuesta.ok) {

            alert(resultado.mensaje);

            ocultarFormulario();

            await listarLotes();

        } else {

            alert(resultado.error || "No se pudo guardar el lote.");

            // Actualizar la sesión si ha vencido
            if (respuesta.status === 401) {
                await consultarSesion();
            }
        }

    } catch (error) {

        alert("No se pudo confirmar la operación.");

        console.error(error);

    } finally {

        boton.disabled = false;
    }
}


// Eliminar un lote
async function eliminarLote(id, nombre) {

    // Verificar el tipo de participante
    if (!esProveedor()) {

        alert("Debe iniciar sesión como proveedor.");
        return;
    }

    // Solicitar confirmación
    const confirmar = confirm(
            "¿Desea eliminar el lote " + nombre + "?"
            );

    if (!confirmar) {
        return;
    }

    // Preparar el identificador
    const datos = new URLSearchParams();

    datos.append("id_lote", id);

    try {

        // Solicitar la eliminación al Servlet
        const respuesta = await fetch("eliminarlote", {
            method: "POST",
            body: datos
        });

        const resultado = await respuesta.json();

        if (respuesta.ok) {

            alert(resultado.mensaje);

            // Cerrar el formulario si estaba editando el mismo lote
            if (document.getElementById("id_lote").value
                    === String(id)) {

                ocultarFormulario();
            }

            // Actualizar el listado
            await listarLotes();

        } else {

            alert(resultado.error || "No se pudo eliminar el lote.");

            if (respuesta.status === 401) {
                await consultarSesion();
            }
        }

    } catch (error) {

        alert("No se pudo confirmar la eliminación.");

        console.error(error);
    }
}


// Asociar el formulario con la función de guardado
document.getElementById("formLote")
        .addEventListener("submit", guardarLote);

// El listado inicial se ejecuta desde sesion.js
// después de consultar la sesión del participante.
// Actualizar automáticamente los lotes cada 5 segundos
setInterval(function () {

    // Consultar únicamente si la pestaña está visible
    if (!document.hidden) {

        listarLotes();
    }

}, 5000);


// Actualizar al regresar a la pestaña
document.addEventListener("visibilitychange", function () {

    if (!document.hidden) {

        listarLotes();
    }
});