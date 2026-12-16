package app;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet encargado de cerrar la sesión del participante.
 */
@WebServlet(name = "cerrarsesion",
        urlPatterns = {"/cerrarsesion", "/app/cerrarsesion"})
public class cerrarsesion extends HttpServlet {

    /**
     * Recupera e invalida la sesión actual.
     */
    protected void processRequest(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        // Evitar el almacenamiento de la respuesta en caché
        response.setHeader("Cache-Control", "no-store");

        try (PrintWriter out = response.getWriter()) {

            // Recuperar la sesión existente
            HttpSession sesion = request.getSession(false);

            // Verificar si existe una sesión
            if (sesion != null) {

                // Eliminar la sesión y sus atributos
                sesion.invalidate();
            }

            // Enviar la confirmación al navegador
            response.setStatus(200);

            out.print("{\"mensaje\":\"Sesion cerrada correctamente\"}");
        }
    }

    /**
     * Impedir el cierre de sesión mediante GET.
     */
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Allow", "POST");
        response.sendError(405);
    }

    /**
     * Procesar la solicitud de cierre de sesión.
     */
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {

        return "Cierre de sesion de participantes";
    }
}
