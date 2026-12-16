/*
 * Consulta y registro de lotes de subasta.
 * Comunicación con los Servlets mediante Fetch.
 */

// Obtener los lotes registrados en la base de datos
async function listarLotes() {

    // Contenedor donde se mostrarán los productos
    const contenedor = document.getElementById("listaLotes");

    try {

        // Solicitar los datos al Servlet listalotes
        const respuesta = await fetch("listalotes");

        // Verificar que la solicitud sea correcta
        if (!respuesta.ok) {
            throw new Error("Error al consultar los lotes");
        }

        // Convertir la respuesta JSON en objetos JavaScript
        const lotes = await respuesta.json();

        // Limpiar el contenido anterior para evitar duplicados
        contenedor.replaceChildren();

        // Comprobar si existen lotes registrados
        if (lotes.length === 0) {
            contenedor.textContent = "No hay lotes registrados.";
            return;
        }

        // Recorrer cada lote recibido del servidor
        for (const lote of lotes) {

            // Crear el contenedor individual del producto
            const producto = document.createElement("div");
            producto.className = "producto";

            // Mostrar el nombre del lote
            const nombre = document.createElement("h3");
            nombre.textContent = lote.nombre;

            // Mostrar la descripción
            const descripcion = document.createElement("p");
            descripcion.textContent = lote.descripcion;

            // Mostrar el precio en moneda mexicana
            const precio = document.createElement("p");
            precio.className = "precio";

            precio.textContent = "Precio inicial: " +
                    lote.precio_inicial.toLocaleString("es-MX", {
                        style: "currency",
                        currency: "MXN"
                    });

            // Mostrar la fecha de apertura
            const inicio = document.createElement("p");
            inicio.textContent = "Fecha de apertura: "
                    + lote.fecha_inicio;

            // Mostrar la fecha de cierre
            const fin = document.createElement("p");
            fin.textContent = "Fecha de cierre: "
                    + lote.fecha_fin;

            // Mostrar el estado del lote
            const estado = document.createElement("p");
            estado.className = "estado " + lote.estado;
            estado.textContent = "Estado: " + lote.estado;

            // Agregar los elementos al producto
            producto.append(nombre, descripcion, precio,
                    inicio, fin, estado);

            // Incorporar el producto al listado
            contenedor.appendChild(producto);
        }

    } catch (error) {

        // Mostrar un mensaje si falla la consulta
        contenedor.textContent = "Error al cargar los lotes.";
        console.error(error);
    }
}


// Mostrar el formulario de registro
function mostrarFormulario() {

    document.getElementById("formLote").hidden = false;
}


// Limpiar y ocultar el formulario
function ocultarFormulario() {

    const formulario = document.getElementById("formLote");

    formulario.reset();
    formulario.hidden = true;
}


// Registrar un nuevo lote de subasta
async function registrarLote(evento) {

    // Evitar que el navegador recargue la página
    evento.preventDefault();

    // Obtener los datos ingresados en el formulario
    const nombre = document.getElementById("nombre").value.trim();
    const descripcion = document.getElementById("descripcion").value.trim();
    const precio = document.getElementById("precio").value;
    const inicio = document.getElementById("inicio").value;
    const fin = document.getElementById("fin").value;

    // Verificar que los campos estén completos
    if (!nombre || !descripcion || !precio || !inicio || !fin) {

        alert("Todos los campos son obligatorios.");
        return;
    }

    // Validar que el precio sea positivo
    if (Number(precio) <= 0) {

        alert("El precio inicial debe ser mayor a cero.");
        return;
    }

    // Validar que el cierre sea posterior a la apertura
    if (fin <= inicio) {

        alert("La fecha de cierre debe ser posterior a la apertura.");
        return;
    }

    // Preparar los parámetros que recibirá el Servlet
    const datos = new URLSearchParams();

    datos.append("nombre", nombre);
    datos.append("descripcion", descripcion);
    datos.append("precio", precio);
    datos.append("inicio", inicio);
    datos.append("fin", fin);

    // Desactivar el botón para evitar envíos repetidos
    const boton = document.querySelector("#formLote button[type='submit']");
    boton.disabled = true;

    try {

        // Enviar los datos al Servlet mediante POST
        const respuesta = await fetch("registrarlote", {
            method: "POST",
            body: datos
        });

        // Obtener la respuesta del servidor
        const resultado = await respuesta.json();

        // Comprobar si el registro fue exitoso
        if (respuesta.ok) {

            alert(resultado.mensaje);

            // Limpiar y ocultar el formulario
            ocultarFormulario();

            // Actualizar el listado sin recargar la página
            await listarLotes();

        } else {

            // Mostrar el error enviado por el Servlet
            alert(resultado.error || "No se pudo registrar el lote.");
        }

    } catch (error) {

        // Manejar errores de comunicación con el servidor
        alert("No se pudo confirmar el registro. Revisa el listado.");
        console.error(error);

    } finally {

        // Habilitar nuevamente el botón Guardar
        boton.disabled = false;
    }
}


// Asociar el envío del formulario con la función de registro
document.getElementById("formLote")
        .addEventListener("submit", registrarLote);


// Consultar los lotes al cargar la página
listarLotes();