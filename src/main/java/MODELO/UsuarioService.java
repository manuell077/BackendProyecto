/**
 * Paquete que contiene las clases de lógica de negocio para la gestión de usuarios.
 */
package MODELO;

import MODELO.Datos;
import UTILS.conexion;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.mindrot.jbcrypt.BCrypt;


/**
 * Clase de servicio para gestionar la validación de credenciales de usuarios en la base de datos.
 * Proporciona métodos para verificar las credenciales de un usuario utilizando su cédula y contraseña.
 * 
 * @author User
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class UsuarioService {
     
    //Instancia de la conexion 
     conexion con = new conexion();
        
    //Trabajar con sentencias sql 
     PreparedStatement sql;
    
    //Resultados de las consultas de mysql 
     ResultSet rs;
    
    /**
     * Valida las credenciales de un usuario verificando su cédula y contraseña.
     * Compara la contraseña proporcionada con el hash almacenado en la base de datos usando BCrypt.
     * 
     * @param cedula Cédula del usuario a validar.
     * @param contrasena Contraseña proporcionada por el usuario.
     * @return Objeto Datos con la información del usuario si las credenciales son correctas, o null si no hay coincidencia o ocurre un error.
     */
     public Datos validarCredenciales(int cedula, String contrasena) {
    try {
        con.MetodoConectar();
        String sql = "SELECT * FROM datos_usuario WHERE cedula = ?";
        PreparedStatement ps = con.con.prepareStatement(sql);
        ps.setInt(1, cedula);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            // Contraseña almacenada en la base (hash o texto plano)
            String hashAlmacenado = rs.getString("contrasena");

            // Si no usas hash, sería: if (contrasena.equals(hashAlmacenado))
            if (BCrypt.checkpw(contrasena, hashAlmacenado)) {
                Datos usuario = new Datos();
                usuario.setCedula(rs.getInt("cedula"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setCorreo_electronico(rs.getString("correo_electronico"));
                usuario.setRol(rs.getInt("fk_rol"));
                return usuario; // Credenciales correctas
            }
        }
        
    } catch (Exception e) {
        e.printStackTrace();
    }

    return null; // Si no hay coincidencia o hay error
} 

    
    
}
