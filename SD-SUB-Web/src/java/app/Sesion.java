package app;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase encargada de verificar los permisos del participante.
 */
public class Sesion {

    // Obtener el identificador del proveedor autenticado
    public static int obtenerProveedor(
            HttpServletRequest request,
            HttpServletResponse response,
            Connection conn) throws SQLException, IOException {

        // Recuperar la sesión existente
        HttpSession sesion = request.getSession(false);

        // Comprobar si existe una sesión activa
        if (sesion == null
                || sesion.getAttribute("id_participante") == null) {

            response.setStatus(401);

            response.getWriter().print(
                    "{\"error\":\"Debe iniciar sesion\"}");

            return 0;
        }

        // Recuperar el identificador almacenado en Tomcat
        int id = (Integer) sesion.getAttribute("id_participante");

        // Verificar que sea un proveedor activo
        String query = "SELECT id_participante FROM participantes "
                + "WHERE id_participante = ? "
                + "AND tipo = 'proveedor' "
                + "AND estado = 'activo'";

        try (PreparedStatement stm = conn.prepareStatement(query)) {

            stm.setInt(1, id);

            try (ResultSet rst = stm.executeQuery()) {

                if (rst.next()) {

                    return id;
                }
            }
        }

        // El participante no tiene permisos de proveedor
        response.setStatus(403);

        response.getWriter().print(
                "{\"error\":\"No tiene permisos de proveedor\"}");

        return 0;
    }
}