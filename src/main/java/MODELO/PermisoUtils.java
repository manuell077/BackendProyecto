/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

import UTILS.conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author User
 */
public class PermisoUtils {
     public boolean tienePermiso(int cedula, String permiso) {
        conexion con = new conexion();
        con.MetodoConectar();
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = con.con.prepareStatement(
                    "SELECT COUNT(*) FROM roles r " +
                    "JOIN roles_permisos rp ON r.id_rol = rp.fk_rol " +
                    "JOIN permisos p ON rp.fk_permisos = p.id_permisos " +
                    "JOIN datos_usuario u ON u.fk_rol = r.id_rol " +
                    "WHERE u.cedula = ? AND p.descripcion = ?");
            stmt.setInt(1, cedula);
            stmt.setString(2, permiso);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return false;
    }
}
