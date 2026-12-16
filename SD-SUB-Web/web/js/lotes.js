/*
 * Sistema de Subastas y Licitaciones
 * Operaciones CRUD de lotes mediante Fetch.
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

        // Limpiar el listado anterior
        contenedor.replaceChildren();

        // Verificar si existen registros
        if (lotes.length === 0) {
            contenedor.textContent = "No hay lotes registrados.";
            return;
        }

        // Recorrer los lotes recuperados
        for (const lote of lotes) {

            const producto = document.createElement("div");
            producto.className = "producto";

            // Nombre del producto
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

            // Solamente los lotes programados del proveedor
            // de prueba pueden modificarse o eliminarse
            if (lote.estado === "programado"
                    && lote.id_proveedor === 1) {

                // Crear botón para modificar
                const editar = document.createElement("button");
                editar.textContent = "Editar";
                editar.className = "btnEditar";

                editar.onclick = function () {
                    editarLote(lote);
                };

                // Crear botón para eliminar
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


// Mostrar el formulario para registrar un lote nuevo
function mostrarFormulario() {

    const formulario = document.getElementById("formLote");

    // Limpiar los datos anteriores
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


// Recuperar la información del lote que se desea modificar
function editarLote(lote) {

    const formulario = document.getElementById("formLote");

    // Cambiar el título del formulario
    document.getElementById("tituloFormulario").textContent =
            "Modificar lote";

    // Recuperar los valores del lote seleccionado
    document.getElementById("id_lote").value = lote.id_lote;
    document.getElementById("nombre").value = lote.nombre;
    document.getElementById("descripcion").value = lote.descripcion;
    document.getElementById("precio").value = lote.precio_inicial;

    // Adaptar las fechas de MySQL al formato datetime-local
    document.getElementById("inicio").value =
            lote.fecha_inicio.replace(" ", "T");

    document.getElementById("fin").value =
            lote.fecha_fin.replace(" ", "T");

    // Mostrar el formulario con los datos recuperados
    formulario.hidden = false;

    // Desplazar la pantalla hacia el formulario
    formulario.scrollIntoView({
        behavior: "smooth"
    });
}


// Registrar o modificar un lote
async function guardarLote(evento) {

    // Evitar que el navegador recargue la página
    evento.preventDefault();

    // Obtener los datos del formulario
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

    // Validar el precio inicial
    if (Number(precio) <= 0) {

        alert("El precio debe ser mayor a cero.");
        return;
    }

    // Validar las fechas
    if (fin <= inicio) {

        alert("La fecha de cierre debe ser posterior a la apertura.");
        return;
    }

    // Preparar los parámetros para el Servlet
    const datos = new URLSearchParams();

    datos.append("nombre", nombre);
    datos.append("descripcion", descripcion);
    datos.append("precio", precio);
    datos.append("inicio", inicio);
    datos.append("fin", fin);

    // Seleccionar el Servlet correspondiente
    let servlet = "registrarlote";

    // Si existe un identificador se realiza una modificación
    if (id !== "") {

        datos.append("id_lote", id);
        servlet = "modificarlote";
    }

    // Desactivar el botón para evitar envíos repetidos
    const boton = document.querySelector("#formLote button[type='submit']");

    boton.disabled = true;

    try {

        // Enviar la información mediante POST
        const respuesta = await fetch(servlet, {
            method: "POST",
            body: datos
        });

        const resultado = await respuesta.json();

        if (respuesta.ok) {

            alert(resultado.mensaje);

            ocultarFormulario();

            // Actualizar el listado sin recargar la página
            await listarLotes();

        } else {

            alert(resultado.error || "No se pudo guardar el lote.");
        }

    } catch (error) {

        alert("No se pudo confirmar la operación. Revisa el listado.");
        console.error(error);

    } finally {

        // Habilitar nuevamente el botón
        boton.disabled = false;
    }
}


// Eliminar un lote de subasta
async function eliminarLote(id, nombre) {

    // Solicitar confirmación al usuario
    const confirmar = confirm(
            "¿Desea eliminar el lote " + nombre + "?"
            );

    // Cancelar la operación si el usuario no acepta
    if (!confirmar) {
        return;
    }

    // Preparar el identificador del lote
    const datos = new URLSearchParams();

    datos.append("id_lote", id);

    try {

        // Enviar la solicitud de eliminación
        const respuesta = await fetch("eliminarlote", {
            method: "POST",
            body: datos
        });

        const resultado = await respuesta.json();

        if (respuesta.ok) {

            alert(resultado.mensaje);

            // Cerrar el formulario si se estaba editando ese lote
            if (document.getElementById("id_lote").value === String(id)) {
                ocultarFormulario();
            }

            // Actualizar los registros
            await listarLotes();

        } else {

            alert(resultado.error || "No se pudo eliminar el lote.");
        }

    } catch (error) {

        alert("No se pudo confirmar la eliminación. Revisa el listado.");
        console.error(error);
    }
}


// Asociar el formulario con la función de registro y modificación
document.getElementById("formLote")
        .addEventListener("submit", guardarLote);


// Consultar los lotes al iniciar la página
listarLotes();