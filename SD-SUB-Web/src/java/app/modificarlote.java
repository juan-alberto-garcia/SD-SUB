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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet encargado de modificar los lotes de subasta.
 */
@WebServlet(name = "modificarlote",
        urlPatterns = {"/modificarlote", "/app/modificarlote"})
public class modificarlote extends HttpServlet {

    /**
     * Recibe los datos actualizados del lote y realiza la modificación en la
     * base de datos.
     */
    protected void processRequest(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            // Recuperar los datos enviados desde el formulario
            String id = request.getParameter("id_lote");
            String nombre = request.getParameter("nombre");
            String descripcion = request.getParameter("descripcion");
            String precio = request.getParameter("precio");
            String inicio = request.getParameter("inicio");
            String fin = request.getParameter("fin");

            // Verificar que los campos estén completos
            if (id == null || id.isBlank()
                    || nombre == null || nombre.isBlank()
                    || nombre.length() > 100
                    || descripcion == null || descripcion.isBlank()
                    || precio == null || precio.isBlank()
                    || inicio == null || inicio.isBlank()
                    || fin == null || fin.isBlank()) {

                response.setStatus(400);
                out.print("{\"error\":\"Datos incompletos\"}");
                return;
            }

            try {

                // Convertir los datos al tipo correspondiente
                int id_lote = Integer.parseInt(id);
                BigDecimal monto = new BigDecimal(precio);

                LocalDateTime apertura = LocalDateTime.parse(inicio);
                LocalDateTime cierre = LocalDateTime.parse(fin);

                // Validar el identificador y el precio inicial
                if (id_lote <= 0 || monto.signum() <= 0
                        || monto.scale() > 2
                        || monto.compareTo(
                                new BigDecimal("9999999999.99")) > 0) {

                    response.setStatus(400);
                    out.print("{\"error\":\"Identificador o precio incorrecto\"}");
                    return;
                }

                // Comprobar el orden de las fechas
                if (!cierre.isAfter(apertura)) {

                    response.setStatus(400);
                    out.print("{\"error\":\"Fechas incorrectas\"}");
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

                // Actualizar únicamente los lotes programados
                String query = "UPDATE lotes_subasta SET "
                        + "nombre = ?, descripcion = ?, "
                        + "precio_inicial = ?, fecha_inicio = ?, "
                        + "fecha_fin = ? "
                        + "WHERE id_lote = ? "
                        + "AND estado = 'programado' "
                        + "AND id_proveedor = ?";

                // Establecer la conexión y preparar la consulta
                try (Connection conn = DriverManager.getConnection(
                        CADENA_CONEX, USUARIO, PWD); PreparedStatement stm = conn.prepareStatement(query)) {

                    // Asignar los nuevos valores
                    stm.setString(1, nombre.trim());
                    stm.setString(2, descripcion.trim());
                    stm.setBigDecimal(3, monto);
                    stm.setObject(4, apertura);
                    stm.setObject(5, cierre);
                    stm.setInt(6, id_lote);

                    // Verificar el proveedor autenticado
                    int idProveedor = Sesion.obtenerProveedor(
                            request, response, conn);

                    if (idProveedor == 0) {
                        return;
                    }

                    // Permitir modificar únicamente sus propios lotes
                    stm.setInt(7, idProveedor);
                    // Ejecutar la actualización
                    int resultado = stm.executeUpdate();

                    if (resultado == 1) {

                        out.print("{\"mensaje\":\"Lote modificado correctamente\"}");

                    } else {

                        response.setStatus(409);
                        out.print("{\"error\":\"El lote no existe "
                                + "o no se puede modificar\"}");
                    }
                }

            } catch (NumberFormatException | DateTimeParseException ex) {

                response.setStatus(400);
                out.print("{\"error\":\"Formato de datos incorrecto\"}");

            } catch (SQLException | ClassNotFoundException ex) {

                Logger.getLogger(modificarlote.class.getName())
                        .log(Level.SEVERE, null, ex);

                response.setStatus(500);
                out.print("{\"error\":\"Error al modificar el lote\"}");
            }
        }
    }

    // Impedir modificaciones mediante GET
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Allow", "POST");
        response.sendError(405);
    }

    // Procesar la solicitud de modificación
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Modificación de lotes de subasta";
    }
}
