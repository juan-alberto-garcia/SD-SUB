package app;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet encargado de eliminar lotes de subasta.
 */
@WebServlet(name = "eliminarlote",
        urlPatterns = {"/eliminarlote", "/app/eliminarlote"})
public class eliminarlote extends HttpServlet {

    /**
     * Elimina un lote siempre que se encuentre programado.
     */
    protected void processRequest(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            // Obtener el identificador del lote
            String id = request.getParameter("id_lote");

            // Verificar que se recibió el identificador
            if (id == null || id.isBlank()) {

                response.setStatus(400);
                out.print("{\"error\":\"Identificador requerido\"}");
                return;
            }

            try {

                // Convertir el identificador a entero
                int id_lote = Integer.parseInt(id);

                if (id_lote <= 0) {

                    response.setStatus(400);
                    out.print("{\"error\":\"Identificador incorrecto\"}");
                    return;
                }

                // Cargar el controlador JDBC
                Class.forName("com.mysql.cj.jdbc.Driver");

                // Datos de conexión local
                String IP = "127.0.0.1";
                String USUARIO = "sd_sub_app";
                String PWD = System.getenv("SDSUB_DB_CONTRASENA");
                String PUERTO = "3306";
                String nBDD = "subastas_2627";

                String CADENA_CONEX = "jdbc:mysql://" + IP
                        + ":" + PUERTO + "/" + nBDD;

                // Eliminar únicamente lotes programados
                String query = "DELETE FROM lotes_subasta "
                        + "WHERE id_lote = ? "
                        + "AND estado = 'programado' "
                        + "AND id_proveedor = ?";

                // Establecer la conexión y preparar la consulta
                try (Connection conn = DriverManager.getConnection(
                        CADENA_CONEX, USUARIO, PWD); PreparedStatement stm = conn.prepareStatement(query)) {

                    // Asignar el identificador del lote
                    stm.setInt(1, id_lote);

                    // Verificar el proveedor autenticado
                    int idProveedor = Sesion.obtenerProveedor(
                            request, response, conn);

                    if (idProveedor == 0) {
                        return;
                    }

                    // Permitir eliminar únicamente sus propios lotes
                    stm.setInt(2, idProveedor);
                    // Ejecutar la eliminación
                    int resultado = stm.executeUpdate();

                    if (resultado == 1) {

                        out.print("{\"mensaje\":\"Lote eliminado correctamente\"}");

                    } else {

                        response.setStatus(409);
                        out.print("{\"error\":\"El lote no existe "
                                + "o no se puede eliminar\"}");
                    }
                }

            } catch (NumberFormatException ex) {

                response.setStatus(400);
                out.print("{\"error\":\"Identificador incorrecto\"}");

            } catch (SQLException ex) {

                // MySQL impide eliminar registros relacionados
                // mediante restricciones de llave foránea
                if (ex.getErrorCode() == 1451) {

                    response.setStatus(409);
                    out.print("{\"error\":\"El lote tiene registros asociados\"}");

                } else {

                    Logger.getLogger(eliminarlote.class.getName())
                            .log(Level.SEVERE, null, ex);

                    response.setStatus(500);
                    out.print("{\"error\":\"Error al eliminar el lote\"}");
                }

            } catch (ClassNotFoundException ex) {

                Logger.getLogger(eliminarlote.class.getName())
                        .log(Level.SEVERE, null, ex);

                response.setStatus(500);
                out.print("{\"error\":\"Error interno del servidor\"}");
            }
        }
    }

    // Impedir eliminaciones mediante GET
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Allow", "POST");
        response.sendError(405);
    }

    // Procesar la solicitud de eliminación
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Eliminación de lotes de subasta";
    }
}
