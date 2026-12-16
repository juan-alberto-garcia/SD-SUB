/*
 * Registro y autenticación de participantes.
 * Comunicación con los Servlets mediante Fetch.
 */

// Almacenar los datos públicos del participante autenticado
let participanteActual = null;

// Obtener los elementos de la interfaz
const inicioSesion = document.getElementById("formInicio");
const registro = document.getElementById("formRegistro");
const aviso = document.getElementById("mensajeSesion");
const datosSesion = document.getElementById("datosSesion");
const cerrar = document.getElementById("cerrarSesion");
const reintentar = document.getElementById("reintentar");


// Comprobar si el participante es proveedor
function esProveedor() {

    return participanteActual !== null
            && participanteActual.tipo === "proveedor";
}


// Mostrar mensajes de confirmación o error
function informar(texto, error = false) {

    aviso.textContent = texto;

    aviso.classList.toggle("error", error);
}


// Mostrar el formulario seleccionado
function mostrarCuenta(formulario) {

    // Limpiar los mensajes anteriores
    informar("");

    // Limpiar los formularios
    inicioSesion.reset();
    registro.reset();

    // Mostrar únicamente el formulario solicitado
    inicioSesion.hidden = formulario !== inicioSesion;
    registro.hidden = formulario !== registro;

    // Colocar el cursor en el primer campo
    if (formulario) {

        formulario.querySelector("input").focus();
    }
}


// Actualizar la interfaz según la sesión del participante
function actualizarSesion(participante) {

    // Guardar los datos recibidos del servidor
    participanteActual = participante;

    // Ocultar los formularios anteriores
    mostrarCuenta(null);
    ocultarFormulario();

    // Verificar si existe una sesión activa
    if (participanteActual !== null) {

        // Mostrar el nombre y tipo de participante
        datosSesion.textContent =
                participanteActual.nombre
                + " (" + participanteActual.tipo + ")";

        // Ocultar las opciones de registro e inicio de sesión
        document.getElementById("accionesInvitado").hidden = true;

        // Mostrar el botón para cerrar sesión
        cerrar.hidden = false;

    } else {

        // Mostrar las opciones disponibles para invitados
        datosSesion.textContent = "Sin sesión iniciada";

        document.getElementById("accionesInvitado").hidden = false;

        cerrar.hidden = true;
    }

    reintentar.hidden = true;

    // Permitir el registro de lotes solamente a proveedores
    document.getElementById("nuevoLote").hidden = !esProveedor();

    // Eliminar los botones correspondientes a la sesión anterior
    document.getElementById("listaLotes").replaceChildren();
}


// Consultar las respuestas de los Servlets de autenticación
async function solicitarSesion(ruta, opciones = {}) {

    // Realizar la petición al servidor
    const respuesta = await fetch(ruta, {
        cache: "no-store",
        ...opciones
    });

    // Una consulta GET con código 401 indica que no hay sesión
    if (respuesta.status === 401 && !opciones.method) {

        return null;
    }

    // Recuperar la respuesta JSON
    const datos = await respuesta.json();

    // Comprobar si ocurrió algún error
    if (!respuesta.ok) {

        throw new Error(
                datos.error || "No se pudo completar la solicitud."
                );
    }

    return datos;
}


// Evitar solicitudes repetidas durante una operación
function bloquearCuenta(bloquear) {

    const botones = document.querySelectorAll(
            "#cuenta button, #formInicio button, #formRegistro button"
            );

    for (const boton of botones) {

        boton.disabled = bloquear;
    }
}


// Consultar si existe una sesión activa en Tomcat
async function consultarSesion() {

    bloquearCuenta(true);

    try {

        // Ejecutar el método GET del Servlet iniciarsesion
        const participante = await solicitarSesion("iniciarsesion");

        actualizarSesion(participante);

    } catch (error) {

        actualizarSesion(null);

        datosSesion.textContent = "Sesión sin verificar";

        reintentar.hidden = false;

        informar("No se pudo consultar la sesión.", true);

        console.error(error);

    } finally {

        bloquearCuenta(false);
    }

    // Consultar los lotes disponibles
    await listarLotes();
}


// Registrar un participante o iniciar sesión
async function enviarFormulario(evento) {

    // Evitar que el navegador recargue la página
    evento.preventDefault();

    // Identificar el formulario que realizó la solicitud
    const formulario = evento.currentTarget;

    // Recuperar los campos mediante sus atributos name
    const datos = new URLSearchParams(
            new FormData(formulario)
            );

    bloquearCuenta(true);

    try {

        // Enviar los datos al Servlet correspondiente
        const resultado = await solicitarSesion(formulario.action, {
            method: "POST",
            body: datos
        });

        // Comprobar si se realizó un registro
        if (formulario === registro) {

            // Mostrar el formulario de inicio de sesión
            mostrarCuenta(inicioSesion);

            // Recuperar el correo utilizado durante el registro
            document.getElementById("correoInicio").value =
                    datos.get("correo").trim();

            informar(resultado.mensaje + ". Ahora inicia sesión.");

            document.getElementById("claveInicio").focus();

        } else {

            // Recuperar los datos del participante autenticado
            actualizarSesion(resultado);

            informar("Bienvenido, " + resultado.nombre + ".");

            // Actualizar el listado según el participante
            await listarLotes();
        }

    } catch (error) {

        // Limpiar la contraseña después de un error
        formulario.elements.namedItem("contrasena").value = "";

        if (error instanceof TypeError
                || error instanceof SyntaxError) {

            informar("No se pudo confirmar la operación.", true);

        } else {

            informar(error.message, true);
        }

        reintentar.hidden = false;

    } finally {

        bloquearCuenta(false);
    }
}


// Cerrar la sesión del participante
async function cerrarSesion() {

    bloquearCuenta(true);

    try {

        // Solicitar al servidor la invalidación de HttpSession
        const resultado = await solicitarSesion("cerrarsesion", {
            method: "POST"
        });

        // Limpiar la información del participante
        actualizarSesion(null);

        informar(resultado.mensaje);

        // Volver a mostrar los lotes como invitado
        await listarLotes();

    } catch (error) {

        actualizarSesion(null);

        datosSesion.textContent = "Sesión sin verificar";

        reintentar.hidden = false;

        informar("No se pudo confirmar el cierre de sesión.", true);

        console.error(error);

        await listarLotes();

    } finally {

        bloquearCuenta(false);
    }
}


// Mostrar el formulario de inicio de sesión
document.getElementById("abrirInicio").onclick = function () {

    mostrarCuenta(inicioSesion);
};


// Mostrar el formulario de registro
document.getElementById("abrirRegistro").onclick = function () {

    mostrarCuenta(registro);
};


// Cancelar cualquiera de los formularios
const botonesCancelar = document.querySelectorAll(".cancelarCuenta");

for (const boton of botonesCancelar) {

    boton.onclick = function () {

        mostrarCuenta(null);
    };
}


// Asociar los formularios con sus eventos
registro.addEventListener("submit", enviarFormulario);

inicioSesion.addEventListener("submit", enviarFormulario);


// Asociar los botones con sus funciones
cerrar.addEventListener("click", cerrarSesion);

reintentar.addEventListener("click", consultarSesion);


// Consultar la sesión al abrir la página
consultarSesion();