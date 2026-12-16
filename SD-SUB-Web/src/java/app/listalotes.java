/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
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
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import bean.Lote;
import com.google.gson.Gson;
import java.util.ArrayList;

/**
 *
 * @author juana
 */
@WebServlet(name = "listalotes", urlPatterns = {"/listalotes", "/app/listalotes"})
public class listalotes extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //Se le indica al navegador que recibirá información en formato JSON
        response.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            // Carga el Driver de MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Datos de conexión LOCAL
            String IP = "127.0.0.1";
            String USUARIO = "sd_sub_app";
            String PWD = System.getenv("SDSUB_DB_CONTRASENA");
            String PUERTO = "3306";
            String nBDD = "subastas_2627";

            String CADENA_CONEX = "jdbc:mysql://" + IP
                    + ":" + PUERTO + "/" + nBDD;

            // Establecer la conexión
            try (Connection conn = DriverManager.getConnection(
                    CADENA_CONEX, USUARIO, PWD)) {

                // Consulta de los lotes de subasta
                String query = "SELECT * FROM lotes_subasta ORDER BY id_lote";
                ArrayList<Lote> lotes = new ArrayList<>();
                Gson gson = new Gson();

                try (Statement stm = conn.createStatement(); ResultSet rst = stm.executeQuery(query)) {

                    while (rst.next()) {

                        Lote L = new Lote();

                        L.setId_lote(rst.getInt("id_lote"));
                        L.setId_proveedor(rst.getInt("id_proveedor"));
                        L.setNombre(rst.getString("nombre"));
                        L.setDescripcion(rst.getString("descripcion"));
                        L.setPrecio_inicial(rst.getBigDecimal("precio_inicial"));
                        L.setFecha_inicio(rst.getString("fecha_inicio"));
                        L.setFecha_fin(rst.getString("fecha_fin"));
                        L.setEstado(rst.getString("estado"));

                        lotes.add(L);
                    }
                }
                // Convertir la lista de lotes a JSON
                out.print(gson.toJson(lotes));

            } catch (SQLException ex) {

                Logger.getLogger(listalotes.class.getName())
                        .log(Level.SEVERE, null, ex);

                response.setStatus(500);
                out.print("{\"error\":\"Error al consultar los lotes\"}");
            }

        } catch (ClassNotFoundException ex) {

            throw new ServletException("Driver no encontrado", ex);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
