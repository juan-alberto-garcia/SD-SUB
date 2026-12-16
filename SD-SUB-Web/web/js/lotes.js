async function listarLotes() {

    const contenedor = document.getElementById("listaLotes");
    try {

        // Solicitar los datos al Servlet
        const respuesta = await fetch("listalotes");

        if (!respuesta.ok) {
            throw new Error("Error al consultar los lotes");
        }

        // Convertir la respuesta JSON
        const lotes = await respuesta.json();

        contenedor.replaceChildren();

        if (lotes.length === 0) {
            contenedor.textContent = "No hay lotes registrados.";
            return;
        }

        // Recorrer los lotes
        for (const lote of lotes) {

            const producto = document.createElement("div");
            producto.className = "producto";
            const nombre = document.createElement("h3");
            nombre.textContent = lote.nombre;

            const descripcion = document.createElement("p");
            descripcion.textContent = lote.descripcion;

            const precio = document.createElement("p");
            precio.className = "precio";

            precio.textContent = "Precio inicial: " +
                    lote.precio_inicial.toLocaleString("es-MX", {
                        style: "currency",
                        currency: "MXN"
                    });

            const inicio = document.createElement("p");
            inicio.textContent = "Fecha de apertura: " + lote.fecha_inicio;

            const fin = document.createElement("p");
            fin.textContent = "Fecha de cierre: " + lote.fecha_fin;

            const estado = document.createElement("p");
            estado.className = "estado " + lote.estado;
            estado.textContent = "Estado: " + lote.estado;

            producto.append(nombre, descripcion, precio, inicio, fin, estado);

            contenedor.appendChild(producto);
        }

    } catch (error) {

        contenedor.textContent = "Error al cargar los lotes.";
        console.error(error);
    }
}

// Ejecutar al cargar la página
listarLotes();