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
import java.security.GeneralSecurityException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet encargado del registro de participantes.
 */
@WebServlet(name = "registrarparticipante",
        urlPatterns = {"/registrarparticipante",
            "/app/registrarparticipante"})
public class registrarparticipante extends HttpServlet {

    protected void processRequest(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            // Obtener los datos del formulario
            String nombre = request.getParameter("nombre");
            String correo = request.getParameter("correo");
            String contrasena = request.getParameter("contrasena");
            String tipo = request.getParameter("tipo");

            // Validar los campos obligatorios
            if (nombre == null || nombre.isBlank()
                    || nombre.length() > 100
                    || correo == null || correo.isBlank()
                    || correo.length() > 150
                    || contrasena == null || contrasena.isBlank()
                    || tipo == null) {

                response.setStatus(400);
                out.print("{\"error\":\"Datos incompletos o incorrectos\"}");
                return;
            }

            // Eliminar espacios y normalizar el correo
            nombre = nombre.trim();
            correo = correo.trim().toLowerCase(Locale.ROOT);

            // Validar el formato básico del correo
            if (!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

                response.setStatus(400);
                out.print("{\"error\":\"Correo electronico incorrecto\"}");
                return;
            }

            // Validar la longitud de la contraseña
            if (contrasena.length() < 8 || contrasena.length() > 128) {

                response.setStatus(400);
                out.print("{\"error\":\"La contraseña debe tener "
                        + "entre 8 y 128 caracteres\"}");
                return;
            }

            // Verificar los tipos de participantes permitidos
            if (!tipo.equals("comprador")
                    && !tipo.equals("proveedor")) {

                response.setStatus(400);
                out.print("{\"error\":\"Tipo de participante incorrecto\"}");
                return;
            }

            try {

                // Proteger la contraseña antes de almacenarla
                String hash = Seguridad.generarHash(contrasena);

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

                // Consulta para registrar al participante
                String query = "INSERT INTO participantes "
                        + "(nombre, correo, contrasena_hash, tipo) "
                        + "VALUES (?, ?, ?, ?)";

                // Establecer la conexión y preparar la consulta
                try (Connection conn = DriverManager.getConnection(
                        CADENA_CONEX, USUARIO, PWD); PreparedStatement stm = conn.prepareStatement(query)) {

                    // Asignar los datos del participante
                    stm.setString(1, nombre);
                    stm.setString(2, correo);
                    stm.setString(3, hash);
                    stm.setString(4, tipo);

                    // Ejecutar el registro
                    stm.executeUpdate();

                    response.setStatus(201);

                    out.print("{\"mensaje\":\"Participante registrado "
                            + "correctamente\"}");
                }

            } catch (SQLException ex) {

                // MySQL devuelve el código 1062 ante un valor duplicado
                if (ex.getErrorCode() == 1062) {

                    response.setStatus(409);
                    out.print("{\"error\":\"El correo ya esta registrado\"}");

                } else {

                    Logger.getLogger(registrarparticipante.class.getName())
                            .log(Level.SEVERE, null, ex);

                    response.setStatus(500);
                    out.print("{\"error\":\"Error al registrar participante\"}");
                }

            } catch (ClassNotFoundException
                    | GeneralSecurityException ex) {

                Logger.getLogger(registrarparticipante.class.getName())
                        .log(Level.SEVERE, null, ex);

                response.setStatus(500);
                out.print("{\"error\":\"Error interno del servidor\"}");
            }
        }
    }

    // Impedir registros mediante GET
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Allow", "POST");
        response.sendError(405);
    }

    // Recibir las solicitudes de registro
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {

        return "Registro de participantes";
    }
}
