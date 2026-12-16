package app;

import bean.Participante;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet encargado de autenticar participantes y consultar el estado de su
 * sesión.
 */
@WebServlet(name = "iniciarsesion",
        urlPatterns = {"/iniciarsesion", "/app/iniciarsesion"})
public class iniciarsesion extends HttpServlet {

    /**
     * Establece la conexión con MySQL.
     */
    private Connection conectar()
            throws SQLException, ClassNotFoundException {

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

        return DriverManager.getConnection(
                CADENA_CONEX, USUARIO, PWD);
    }

    /**
     * Recupera los datos públicos de un participante.
     */
    private Participante obtenerParticipante(ResultSet rst)
            throws SQLException {

        Participante P = new Participante();

        P.setId_participante(rst.getInt("id_participante"));
        P.setNombre(rst.getString("nombre"));
        P.setCorreo(rst.getString("correo"));
        P.setTipo(rst.getString("tipo"));
        P.setEstado(rst.getString("estado"));

        return P;
    }

    /**
     * Recibe el correo y la contraseña para autenticar al participante.
     */
    protected void processRequest(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        // Evitar que se almacenen respuestas de autenticación en caché
        response.setHeader("Cache-Control", "no-store");

        try (PrintWriter out = response.getWriter()) {

            // Recuperar los datos del formulario
            String correo = request.getParameter("correo");
            String contrasena = request.getParameter("contrasena");

            // Verificar los campos obligatorios
            if (correo == null || correo.isBlank()
                    || correo.length() > 150
                    || contrasena == null || contrasena.isBlank()
                    || contrasena.length() > 128) {

                response.setStatus(400);
                out.print("{\"error\":\"Datos incompletos o incorrectos\"}");
                return;
            }

            // Normalizar el correo electrónico
            correo = correo.trim().toLowerCase(Locale.ROOT);

            // Buscar al participante mediante su correo
            String query = "SELECT * FROM participantes "
                    + "WHERE correo = ?";

            try {

                Participante P = null;
                String hash = null;

                // Consultar la información del participante
                try (Connection conn = conectar(); PreparedStatement stm
                        = conn.prepareStatement(query)) {

                    stm.setString(1, correo);

                    try (ResultSet rst = stm.executeQuery()) {

                        if (rst.next()) {

                            // Recuperar los datos del participante
                            P = obtenerParticipante(rst);

                            // Recuperar el hash almacenado en MySQL
                            hash = rst.getString("contrasena_hash");
                        }
                    }
                }

                // Verificar la contraseña y el estado de la cuenta
                if (P == null
                        || !Seguridad.verificar(contrasena, hash)
                        || !"activo".equals(P.getEstado())) {

                    response.setStatus(401);
                    out.print("{\"error\":\"Correo o contraseña incorrectos\"}");
                    return;
                }

                // Recuperar una sesión anterior si existe
                HttpSession anterior = request.getSession(false);

                // Invalidar la sesión anterior antes de autenticar
                if (anterior != null) {
                    anterior.invalidate();
                }

                // Crear una nueva sesión para el participante
                HttpSession sesion = request.getSession(true);

                // Guardar el identificador del participante autenticado
                sesion.setAttribute("id_participante",
                        P.getId_participante());

                // Establecer 30 minutos de inactividad
                sesion.setMaxInactiveInterval(30 * 60);

                // Convertir los datos públicos del participante a JSON
                Gson gson = new Gson();

                response.setStatus(200);
                out.print(gson.toJson(P));

            } catch (SQLException | ClassNotFoundException
                    | GeneralSecurityException ex) {

                Logger.getLogger(iniciarsesion.class.getName())
                        .log(Level.SEVERE, null, ex);

                response.setStatus(500);
                out.print("{\"error\":\"Error al iniciar sesion\"}");
            }
        }
    }

    /**
     * Consulta si existe una sesión activa.
     */
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");

        try (PrintWriter out = response.getWriter()) {

            // Consultar la sesión sin crear una nueva
            HttpSession sesion = request.getSession(false);

            // Comprobar si existe un participante autenticado
            if (sesion == null
                    || sesion.getAttribute("id_participante") == null) {

                response.setStatus(401);
                out.print("{\"error\":\"No hay una sesion activa\"}");
                return;
            }

            // Recuperar el identificador almacenado en la sesión
            int id = (Integer) sesion.getAttribute("id_participante");

            // Consultar los datos actuales del participante
            String query = "SELECT id_participante, nombre, "
                    + "correo, tipo, estado "
                    + "FROM participantes "
                    + "WHERE id_participante = ? "
                    + "AND estado = 'activo'";

            try (Connection conn = conectar(); PreparedStatement stm = conn.prepareStatement(query)) {

                stm.setInt(1, id);

                try (ResultSet rst = stm.executeQuery()) {

                    if (rst.next()) {

                        // Recuperar la información actualizada
                        Participante P = obtenerParticipante(rst);

                        Gson gson = new Gson();

                        out.print(gson.toJson(P));

                    } else {

                        // La cuenta fue suspendida o eliminada
                        sesion.invalidate();

                        response.setStatus(401);
                        out.print("{\"error\":\"Sesion no valida\"}");
                    }
                }

            } catch (SQLException | ClassNotFoundException ex) {

                Logger.getLogger(iniciarsesion.class.getName())
                        .log(Level.SEVERE, null, ex);

                response.setStatus(500);
                out.print("{\"error\":\"Error al consultar la sesion\"}");
            }
        }
    }

    /**
     * Procesa la solicitud de inicio de sesión.
     */
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {

        return "Inicio y consulta de sesion de participantes";
    }
}
