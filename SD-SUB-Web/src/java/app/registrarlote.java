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
 * Servlet encargado del registro de lotes de subasta.
 */
@WebServlet(name = "registrarlote",
        urlPatterns = {"/registrarlote", "/app/registrarlote"})
public class registrarlote extends HttpServlet {

    /**
     * Recibe los datos del formulario, valida la información y registra el lote
     * en la base de datos.
     */
    protected void processRequest(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Configuración de la codificación y formato de respuesta
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            // Obtener los datos enviados desde el formulario
            String nombre = request.getParameter("nombre");
            String descripcion = request.getParameter("descripcion");
            String precio = request.getParameter("precio");
            String inicio = request.getParameter("inicio");
            String fin = request.getParameter("fin");

            // Verificar que los campos obligatorios tengan información
            if (nombre == null || nombre.isBlank()
                    || nombre.length() > 100
                    || descripcion == null || descripcion.isBlank()
                    || precio == null || precio.isBlank()
                    || inicio == null || inicio.isBlank()
                    || fin == null || fin.isBlank()) {

                response.setStatus(400);
                out.print("{\"error\":\"Datos incompletos o incorrectos\"}");
                return;
            }

            try {

                // Convertir el precio a un valor decimal exacto
                BigDecimal monto = new BigDecimal(precio);

                // Convertir las fechas recibidas desde el formulario
                LocalDateTime apertura = LocalDateTime.parse(inicio);
                LocalDateTime cierre = LocalDateTime.parse(fin);

                // Validar el precio según el tipo DECIMAL(12,2) de MySQL
                if (monto.signum() <= 0 || monto.scale() > 2
                        || monto.compareTo(
                                new BigDecimal("9999999999.99")) > 0) {

                    response.setStatus(400);
                    out.print("{\"error\":\"Precio inicial incorrecto\"}");
                    return;
                }

                // La fecha de cierre debe ser posterior a la apertura
                if (!cierre.isAfter(apertura)) {

                    response.setStatus(400);
                    out.print("{\"error\":\"La fecha de cierre debe ser "
                            + "posterior a la fecha de apertura\"}");
                    return;
                }

                // Cargar el controlador JDBC de MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");

                // Datos de conexión con el servidor local
                String IP = "127.0.0.1";
                String USUARIO = "sd_sub_app";
                String PWD = System.getenv("SDSUB_DB_CONTRASENA");
                String PUERTO = "3306";
                String nBDD = "subastas_2627";

                // Construir la cadena de conexión
                String CADENA_CONEX = "jdbc:mysql://" + IP
                        + ":" + PUERTO + "/" + nBDD;

                // Consulta parametrizada para registrar un lote
                String query = "INSERT INTO lotes_subasta "
                        + "(id_proveedor, nombre, descripcion, "
                        + "precio_inicial, fecha_inicio, fecha_fin) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";

                // Establecer la conexión y preparar la consulta.
                // Los recursos se cierran automáticamente al terminar.
                try (Connection conn = DriverManager.getConnection(
                        CADENA_CONEX, USUARIO, PWD); PreparedStatement stm = conn.prepareStatement(query)) {

                    // Obtener el proveedor autenticado
                    int idProveedor = Sesion.obtenerProveedor(
                            request, response, conn);

                    // Detener la operación si no tiene permisos
                    if (idProveedor == 0) {
                        return;
                    }

                    // Asignar el propietario del lote
                    stm.setInt(1, idProveedor);
                    // Asignar los valores a los parámetros de la consulta
                    stm.setString(2, nombre.trim());
                    stm.setString(3, descripcion.trim());
                    stm.setBigDecimal(4, monto);
                    stm.setObject(5, apertura);
                    stm.setObject(6, cierre);

                    // Ejecutar la inserción en la base de datos
                    int resultado = stm.executeUpdate();

                    // Comprobar que se haya insertado un registro
                    if (resultado == 1) {

                        response.setStatus(201);
                        out.print("{\"mensaje\":\"Lote registrado correctamente\"}");

                    } else {

                        response.setStatus(500);
                        out.print("{\"error\":\"No se pudo registrar el lote\"}");
                    }
                }

            } catch (NumberFormatException | DateTimeParseException ex) {

                // Error en la conversión del precio o las fechas
                response.setStatus(400);
                out.print("{\"error\":\"Formato de datos incorrecto\"}");

            } catch (SQLException ex) {

                // Registrar el error de MySQL en el servidor
                Logger.getLogger(registrarlote.class.getName())
                        .log(Level.SEVERE, null, ex);

                response.setStatus(500);
                out.print("{\"error\":\"Error al registrar el lote\"}");

            } catch (ClassNotFoundException ex) {

                // Error al cargar el controlador JDBC
                Logger.getLogger(registrarlote.class.getName())
                        .log(Level.SEVERE, null, ex);

                response.setStatus(500);
                out.print("{\"error\":\"Error interno del servidor\"}");
            }
        }
    }

    /**
     * Rechaza las solicitudes GET porque el registro de lotes requiere una
     * solicitud POST.
     */
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Allow", "POST");
        response.sendError(405);
    }

    /**
     * Atiende las solicitudes POST enviadas desde el formulario.
     */
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }

    /**
     * Devuelve una descripción del Servlet.
     */
    @Override
    public String getServletInfo() {

        return "Registro de lotes de subasta";
    }
}
