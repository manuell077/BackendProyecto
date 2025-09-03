/**
 * Paquete que contiene las clases de acceso a datos para la gestión de usuarios.
 */
package MODELO;


import MODELO.Datos;
import MODELO.UsuarioRol;
import UTILS.conexion;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;


/**
 * Clase de acceso a datos (DAO) para gestionar operaciones CRUD sobre la tabla de usuarios en la base de datos.
 * Proporciona métodos para insertar, obtener, actualizar y eliminar registros de usuarios, así como métodos auxiliares
 * para verificar la existencia de correos, cédulas y teléfonos.
 * 
 * @author [Tu Nombre]
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class DatosDAO {
    
    
    
    
    //Instancia de la conexion 
    conexion con = new conexion();
    
    
    //Trabajar con sentencias sql 
    public PreparedStatement sql;
    
    //Resultados de las consultas de mysql 
    public ResultSet rs;
    
   
    //Constructor vacio     para crear objetos sin datos 
    public DatosDAO() {
    }
    
    /**
     * Inserta un nuevo usuario en la base de datos.
     * 
     * @param t Objeto Datos que contiene la información del usuario a insertar.
     * @return String vacío si la inserción es exitosa, o el mensaje de error en caso de fallo.
     */
    
    public String insertar(Datos t){
         
        PreparedStatement sqlDireccion = null;
        
        String respuesta = "";
         
        try{
          
            
          con.MetodoConectar();//Se hace referencia a la conexion 
          // Obtiene el NIT de la empresa desde la base de datos
          int nitEmpresa = 0;
          PreparedStatement sqlEmpresa = con.con.prepareStatement("SELECT nit FROM empresa LIMIT 1");
          ResultSet rs = sqlEmpresa.executeQuery();
          if (rs.next()) {
          nitEmpresa = rs.getInt("nit");
          }
          t.setEmpresa(nitEmpresa);
          rs.close();
          sqlEmpresa.close();
          
          
          // Inserta en la tabla direccion
        sqlDireccion = con.con.prepareStatement(
            "INSERT INTO direccion (calle, numero, barrio, fk_municipio) VALUES (?, ?, ?, ?)",
            Statement.RETURN_GENERATED_KEYS
        );
        sqlDireccion.setInt(1, t.getCalle());
        sqlDireccion.setInt(2, t.getNumero());
        sqlDireccion.setString(3, t.getBarrio());
        sqlDireccion.setInt(4, t.getFkMunicipio());
        sqlDireccion.executeUpdate();

        // Obtiene el id_direccion generado
        rs = sqlDireccion.getGeneratedKeys();
        int idDireccion = 0;
        if (rs.next()) {
            idDireccion = rs.getInt(1);
        }
        rs.close();
        sqlDireccion.close();
          
          
          
          String hash  = BCrypt.hashpw(t.getPassword(),BCrypt.gensalt());
          
          
          sql = con.con.prepareStatement("insert into datos_usuario(cedula,nombre,fk_direccion,telefono,correo_electronico,fk_nit,contrasena,fk_rol,fk_estado) values(?,?,?,?,?,?,?,?,?)");//Se realiza la consulta 
          sql.setInt(1,t.getCedula());
          sql.setString(2,t.getNombre());
          sql.setInt(3,idDireccion);
          sql.setLong(4, t.getTelefono());
          sql.setString(5, t.getCorreo_electronico());
          sql.setInt(6,t.getEmpresa());
          sql.setString(7,hash);
          sql.setInt(8, 2);
          sql.setInt(9, 1);
          //Se obtiene los valores que lleggan por el objeto tramitante y se envian a la tabla para crear el registro 
          sql.execute(); //se ejecuta  la consulta
          
          con.cerrar();
          
          respuesta = "";
        
        }catch(SQLException ex){
            
            
            System.out.println("No se ha logrado realizar la consulta POST por" + ex); //Se imprime la excepcion si no se puede realizar la consulta
            
            respuesta = ex.getMessage();
        }
        
        return respuesta;
        
    }
    
    
    
    /**
     * Obtiene una lista de usuarios activos con sus roles asociados.
     * 
     * @return Lista de objetos UsuarioRol con la información de los usuarios y sus roles.
     */
    public List<UsuarioRol> obtener(){ 
        
    List<UsuarioRol> lista = new ArrayList(); //Lista donde vamos a guardar el resultado que nos devuelve la base de datos 
    try{
      con.MetodoConectar();
      sql = con.con.prepareStatement("SELECT " +
    "    du.cedula, " +
    "    du.nombre, " +
    "    du.direccion, " +
    "    du.telefono, " +
    "    du.correo_electronico, " +
    "    r.nombre_rol " +
    "FROM datos_usuario du " +
    "INNER JOIN roles r ON du.fk_rol = r.id_rol " +
    "WHERE du.fk_estado = 1"); //Consulta para traer de la base de datos 
      sql.executeQuery(); //Se ejecuta la consulta 
      rs = sql.getResultSet();//Se obtiene el resultado 
      
      while(rs.next()){ //Se realiza un bucle que por cada registro o siga 
            
          //Se obtienen todos los datos 
            int id = rs.getInt("cedula"); 
            String nombre = rs.getString("nombre");
            String direccion = rs.getString("direccion");
            Long telefono = rs.getLong("telefono");
            String correo = rs.getString("correo_electronico");
            String rol = rs.getString("nombre_rol");
            
            
            //Se crea un bjeto tramitante 
            UsuarioRol t = new UsuarioRol(id,nombre,direccion,telefono,correo,rol);
             
            //El objeto tramitante se añade a la lista 
            lista.add(t);
            
      }
      
      
    }catch(SQLException ex){
      //Mensaje de excepcion por si la busqueda falla 
        System.out.println("Error al buscar datos " + ex );
    }
    
    return lista; //Se retorna la lista 
    
    } 
    
     /**
     * Actualiza la información de un usuario en la base de datos.
     * 
     * @param t Objeto Datos con la información actualizada del usuario.
     */
    
    public void actualizar(Datos t){
        PreparedStatement sqlDireccion = null;
        try {
            con.MetodoConectar(); // Se realiza la conexion a la base de datos 

            int nitEmpresa = 0;
            PreparedStatement sqlEmpresa = con.con.prepareStatement("SELECT nit FROM empresa LIMIT 1");
            ResultSet rs = sqlEmpresa.executeQuery();
            if (rs.next()) {
                nitEmpresa = rs.getInt("nit");
            }
            t.setEmpresa(nitEmpresa);
            rs.close();
            sqlEmpresa.close();
            
            
                sqlDireccion = con.con.prepareStatement(
                    "UPDATE direccion SET calle = ?, numero = ?, barrio = ?, fk_municipio = ? WHERE id_direccion = ?");
                sqlDireccion.setInt(1, t.getCalle());
                sqlDireccion.setInt(2, t.getNumero());
                sqlDireccion.setString(3, t.getBarrio());
                sqlDireccion.setInt(4, t.getFkMunicipio());
                sqlDireccion.setInt(5, t.getDireccion());
                sqlDireccion.executeUpdate();
                sqlDireccion.close();
            

            // Verificar si la contraseña es "manuel270905"
            boolean esContrasenaManuel = "manuel270905".equals(t.getPassword());

            if (esContrasenaManuel) {
                // Actualizar sin modificar la contraseña
                sql = con.con.prepareStatement(
                    "UPDATE datos_usuario SET nombre = ?, fk_direccion = ?, telefono = ?, correo_electronico = ?, fk_nit = ?, fk_rol = ? WHERE cedula = ?");
                sql.setString(1, t.getNombre());
                sql.setInt(2, t.getDireccion());
                sql.setLong(3, t.getTelefono());
                sql.setString(4, t.getCorreo_electronico());
                sql.setInt(5, t.getEmpresa());
                sql.setInt(6, t.getRol());
                sql.setInt(7, t.getCedula());
            } else {
                // Actualizar incluyendo la contraseña hasheada
                String hash = BCrypt.hashpw(t.getPassword(), BCrypt.gensalt());
                sql = con.con.prepareStatement(
                    "UPDATE datos_usuario SET nombre = ?, fk_direccion = ?, telefono = ?, correo_electronico = ?, fk_nit = ?, fk_rol = ?, contrasena = ? WHERE cedula = ?");
                sql.setString(1, t.getNombre());
                sql.setInt(2, t.getDireccion());
                sql.setLong(3, t.getTelefono());
                sql.setString(4, t.getCorreo_electronico());
                sql.setInt(5, t.getEmpresa());
                sql.setInt(6, t.getRol());
                sql.setString(7, hash);
                sql.setInt(8, t.getCedula());
            }

            sql.executeUpdate();
            
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error en la consulta UPDATE " + ex); // Mensaje de error por si falla la busqueda
        }
    }
      
    
    
    /**
     * Marca un usuario como inactivo en la base de datos (eliminación lógica).
     * 
     * @param cedula Identificador único del usuario a eliminar.
     */
    public void eliminar(int cedula){
    
        try {
        con.MetodoConectar(); // Conexión a la base de datos
        sql = con.con.prepareStatement(
            "UPDATE datos_usuario SET fk_estado = 2 WHERE cedula = ?"
        ); // Se marca como inactivo
        sql.setInt(1, cedula); // Se envía la cédula como parámetro
        sql.executeUpdate(); // Ejecuta la actualización
        con.cerrar();
      } catch (SQLException ex) {
        System.out.println("Ha sucedido un error al hacer eliminación segura: " + ex);
    }
      
    }
    
    /**
     * Obtiene un usuario por su cédula.
     * 
     * @param cedula Identificador único del usuario.
     * @return Objeto Datos con la información del usuario, o null si no se encuentra.
     */
    public Datos obtenerPorId(int cedula) {
    Datos usuario = null;

    try {
        con.MetodoConectar();
        
        
        
        
        
        sql = con.con.prepareStatement("SELECT du.cedula, du.nombre, du.fk_direccion, du.telefono, du.correo_electronico, " +
    "du.contrasena, du.fk_nit, du.fk_rol, du.fk_estado, " +
    "d.id_direccion ,d.calle, d.numero, d.barrio, m.id_municipio, m.municipio, m.departamento_id ,dep.id_departamento, dep.departamento " +
    "FROM datos_usuario du " +
    "LEFT JOIN direccion d ON du.fk_direccion = d.id_direccion " +
    "LEFT JOIN municipios m ON d.fk_municipio = m.id_municipio " +
    "LEFT JOIN departamentos dep ON m.departamento_id = dep.id_departamento " +
    "WHERE du.cedula = ?");
        sql.setInt(1, cedula);

        rs = sql.executeQuery();

        if (rs.next()) {
            int id = rs.getInt("cedula");
            String nombre = rs.getString("nombre");
            int direccion = rs.getInt("fk_direccion");
            Long telefono = rs.getLong("telefono");
            String correo = rs.getString("correo_electronico");
            String contrasena = rs.getString("contrasena");
            int nit = rs.getInt("fk_nit");
            int rol = rs.getInt("fk_rol");
            int estado = rs.getInt("fk_estado");
            
            
            Municipios municipio = new Municipios(
                rs.getInt("id_municipio"),
                rs.getString("municipio"),
                rs.getInt("departamento_id"));
            
             Direccion dire = new Direccion(
                rs.getInt("id_direccion"),
                rs.getInt("calle"),
                rs.getInt("numero"),
                rs.getString("barrio"),
                municipio
            );
            
         
            
            usuario = new Datos(id, nombre, direccion, telefono, correo, contrasena, nit, rol, estado,dire,municipio);
                    
                

            
        }

        con.cerrar();

    } catch (SQLException ex) {
        System.out.println("Error al obtener usuario por ID: " + ex);
    }

    return usuario; // Retorna null si no encuentra
}
    
    /**
     * Verifica si un correo electrónico ya está registrado.
     * 
     * @param correo Correo electrónico a verificar.
     * @return true si el correo existe, false en caso contrario.
     */
    public boolean correoExiste(String correo) {
    boolean existe = false;

    try {
        con.MetodoConectar();

        sql = con.con.prepareStatement("SELECT 1 FROM datos_usuario WHERE correo_electronico = ?");
        sql.setString(1, correo);

        rs = sql.executeQuery();

        if (rs.next()) {
            existe = true;
        }

        con.cerrar();

    } catch (SQLException ex) {
        System.out.println("Error al verificar correo: " + ex);
    }

    return existe;
}
    
    /**
     * Verifica si una cédula ya está registrada.
     * 
     * @param cedula Cédula a verificar.
     * @return true si la cédula existe, false en caso contrario.
     */
    public boolean cedulaExiste(int cedula) {
    boolean existe = false;

    try {
        con.MetodoConectar();

        sql = con.con.prepareStatement("SELECT 1 FROM datos_usuario WHERE cedula = ?");
        sql.setInt(1, cedula);

        rs = sql.executeQuery();

        if (rs.next()) {
            existe = true;
        }

        con.cerrar();

    } catch (SQLException ex) {
        System.out.println("Error al verificar cedula: " + ex);
    }

    return existe;
}

     /**
     * Verifica si un número de teléfono ya está registrado.
     * 
     * @param telefono Número de teléfono a verificar.
     * @return true si el teléfono existe, false en caso contrario.
     */
public boolean telefonoExiste(long telefono) {
    boolean existe = false;

    try {
        con.MetodoConectar();

        sql = con.con.prepareStatement("SELECT 1 FROM datos_usuario WHERE telefono = ?");
        sql.setLong(1, telefono);

        rs = sql.executeQuery();

        if (rs.next()) {
            existe = true;
        }

        con.cerrar();

    } catch (SQLException ex) {
        System.out.println("Error al verificar telefono: " + ex);
    }

    return existe;
}
   
    /**
     * Obtiene la lista de usuarios con rol específico (fk_rol = 2).
     * 
     * @return Lista de objetos Datos con la información de los usuarios.
     */
public List<Datos> obtenerUsuariosRol2() {

    List<Datos> lista = new ArrayList<>();

    try {

        con.MetodoConectar(); // Conexión

        sql = con.con.prepareStatement(
            "SELECT cedula, nombre, direccion, telefono, correo_electronico, fk_nit, contrasena, fk_rol, fk_estado " +
            "FROM datos_usuario WHERE fk_rol = 2"
        );

        ResultSet rs = sql.executeQuery();

        while (rs.next()) {
            Datos d = new Datos();
            d.setCedula(rs.getInt("cedula"));
            d.setNombre(rs.getString("nombre"));
            d.setDireccion(rs.getInt("fk_direccion"));
            d.setTelefono(rs.getLong("telefono"));
            d.setCorreo_electronico(rs.getString("correo_electronico"));
            d.setEmpresa(rs.getInt("fk_nit"));
            d.setPassword(rs.getString("contrasena")); // En caso de necesitar el hash
            d.setRol(rs.getInt("fk_rol"));
            d.setEstado(rs.getInt("fk_estado"));

            lista.add(d);
        }

        rs.close();
        sql.close();
        con.cerrar();

    } catch (SQLException ex) {
        System.out.println("No se pudo realizar la consulta GET por " + ex);
    }

    return lista;
}
    
   /**
     * Obtiene todos los usuarios excepto el que tiene la cédula especificada.
     * 
     * @param cedulaExcluida Cédula del usuario a excluir.
     * @return Lista de objetos Datos con la información de los usuarios.
     */
    public List<Datos> obtenerUsuariosExcepto(String cedulaExcluida) {
    List<Datos> usuarios = new ArrayList<>();

    try {
        con.MetodoConectar();

        sql = con.con.prepareStatement(
            "SELECT * FROM datos_usuario WHERE cedula <> ? and fk_estado = 1"
        );
        sql.setString(1, cedulaExcluida);

        ResultSet rs = sql.executeQuery();
        while (rs.next()) {
            Datos usuario = new Datos(
                rs.getInt("cedula"),
                rs.getString("nombre"),
                rs.getInt("fk_direccion"),
                rs.getLong("telefono"),
                rs.getString("correo_electronico"),
                rs.getString("contrasena"),
                rs.getInt("fk_nit"),
                rs.getInt("fk_rol"),
                rs.getInt("fk_estado")
                
                   
            );
            usuarios.add(usuario);
        }

        rs.close();
        con.cerrar();
    } catch (SQLException ex) {
        System.out.println("Error al obtener usuarios: " + ex.getMessage());
    }

    return usuarios;
}
    
    /**
     * Verifica si un correo electrónico ya está registrado para actualización.
     * 
     * @param correo Correo electrónico a verificar.
     * @return true si el correo existe, false en caso contrario.
     */
        public boolean correoExisteActualizar(String correo) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT COUNT(*) FROM datos_usuario WHERE correo_electronico = ?");
            sql.setString(1, correo);
            ResultSet rs = sql.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            rs.close();
            sql.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al verificar correo: " + ex.getMessage());
        }
        return false;
    }
    
        /**
     * Verifica si una cédula ya está registrada para actualización.
     * 
     * @param cedula Cédula a verificar.
     * @return true si la cédula existe, false en caso contrario.
     */
    public boolean cedulaExisteActualizar(int cedula) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT COUNT(*) FROM datos_usuario WHERE cedula = ?");
            sql.setInt(1, cedula);
            ResultSet rs = sql.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            rs.close();
            sql.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al verificar cédula: " + ex.getMessage());
        }
        return false;
    }
    
    /**
     * Verifica si un número de teléfono ya está registrado para actualización.
     * 
     * @param telefono Número de teléfono a verificar.
     * @return true si el teléfono existe, false en caso contrario.
     */
    public boolean telefonoExisteActualizar(long telefono) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT COUNT(*) FROM datos_usuario WHERE telefono = ?");
            sql.setLong(1, telefono);
            ResultSet rs = sql.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            rs.close();
            sql.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al verificar teléfono: " + ex.getMessage());
        }
        return false;
    }

    
    /**
     * Obtiene la cédula de un usuario según su correo electrónico.
     * 
     * @param correo Correo electrónico del usuario.
     * @return String con la cédula del usuario, o null si no se encuentra.
     */
    public String obtenerCedulaPorCorreo(String correo) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT cedula FROM datos_usuario WHERE correo_electronico = ?");
            sql.setString(1, correo);
            ResultSet rs = sql.executeQuery();
            if (rs.next()) {
                return String.valueOf(rs.getInt("cedula"));
            }
            rs.close();
            sql.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener cédula por correo: " + ex.getMessage());
        }
        return null;
    }
   
    /**
     * Obtiene la cédula de un usuario según su cédula.
     * 
     * @param cedula Cédula del usuario.
     * @return String con la cédula del usuario, o null si no se encuentra.
     */
    public String obtenerCedulaPorCedula(int cedula) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT cedula FROM datos_usuario WHERE cedula = ?");
            sql.setInt(1, cedula);
            ResultSet rs = sql.executeQuery();
            if (rs.next()) {
                return String.valueOf(rs.getInt("cedula"));
            }
            rs.close();
            sql.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener cédula por cédula: " + ex.getMessage());
        }
        return null;
    }
    
    /**
     * Obtiene la cédula de un usuario según su número de teléfono.
     * 
     * @param telefono Número de teléfono del usuario.
     * @return String con la cédula del usuario, o null si no se encuentra.
     */
    public String obtenerCedulaPorTelefono(long telefono) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement("SELECT cedula FROM datos_usuario WHERE telefono = ?");
            sql.setLong(1, telefono);
            ResultSet rs = sql.executeQuery();
            if (rs.next()) {
                return String.valueOf(rs.getInt("cedula"));
            }
            rs.close();
            sql.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener cédula por teléfono: " + ex.getMessage());
        }
        return null;
    }
    
    public List<Municipios> obtenerMunicipios() {
        List<Municipios> municipios = new ArrayList<>();
        

        try {
            con.MetodoConectar(); // Establece la conexión
            sql = con.con.prepareStatement("SELECT id_municipio, municipio, departamento_id FROM municipios WHERE departamento_id = 68");
            rs = sql.executeQuery();

            while (rs.next()) {
                Municipios municipio = new Municipios();
                municipio.setIdMunicipio(rs.getInt("id_municipio"));
                municipio.setNombreMunicipio(rs.getString("municipio"));
                municipio.setDepartamentoId(rs.getInt("departamento_id"));
                municipios.add(municipio);
            }

        } catch (SQLException ex) {
            System.out.println("Error al obtener municipios: " + ex.getMessage());
        } 

        return municipios;
    }
    
    public List<String> obtenerPermisosPorRol(int idRol) {
    List<String> permisosList = new ArrayList<>();

    try {
        con.MetodoConectar(); // Establece la conexión
        sql = con.con.prepareStatement(
            "SELECT p.descripcion " +
            "FROM permisos p " +
            "INNER JOIN roles_permisos rp ON p.id_permisos = rp.fk_permisos " +
            "WHERE rp.fk_rol = ?"
        );
        sql.setInt(1, idRol); // Set the role ID parameter
        rs = sql.executeQuery();

        while (rs.next()) {
            permisosList.add(rs.getString("descripcion"));
        }

    } catch (SQLException ex) {
        System.out.println("Error al obtener permisos por rol: " + ex.getMessage());
    }

    return permisosList;
}
    
    public List<Datos> obtenerUsuariosPerfil(String cedula) {
    List<Datos> lista = new ArrayList<>();

    try {
        con.MetodoConectar(); // Conexión
        sql = con.con.prepareStatement(
            "SELECT du.cedula, du.nombre, du.telefono, du.correo_electronico, du.contrasena, du.fk_nit, du.fk_rol, du.fk_estado, " +
            "d.id_direccion, d.calle, d.numero, d.barrio, m.id_municipio, m.municipio, dep.departamento,m.departamento_id, " +
            "CONCAT(d.calle, ' #', d.numero, ', Barrio ', d.barrio, ', ', m.municipio, ', ', dep.departamento) AS direccion_completa " +
            "FROM datos_usuario du " +
            "INNER JOIN direccion d ON du.fk_direccion = d.id_direccion " +
            "INNER JOIN municipios m ON d.fk_municipio = m.id_municipio " +
            "INNER JOIN departamentos dep ON m.departamento_id = dep.id_departamento " +
            "WHERE du.cedula = ?"
        );
        sql.setString(1, cedula);

        ResultSet rs = sql.executeQuery();

        while (rs.next()) {
            Datos d = new Datos();
            // Datos del usuario
            d.setCedula(rs.getInt("cedula"));
            d.setNombre(rs.getString("nombre"));
            d.setTelefono(rs.getLong("telefono"));
            d.setCorreo_electronico(rs.getString("correo_electronico"));
            d.setPassword(rs.getString("contrasena"));
            d.setEmpresa(rs.getInt("fk_nit"));
            d.setRol(rs.getInt("fk_rol"));
            d.setEstado(rs.getInt("fk_estado"));

            // Crear objeto Municipios
            Municipios municipio = new Municipios(
                rs.getInt("id_municipio"),
                rs.getString("municipio"),
                   rs.getInt("departamento_id") 
            );

            // Crear objeto Direccion
            Direccion direccion = new Direccion(
                rs.getInt("id_direccion"),
                rs.getInt("calle"),
                rs.getInt("numero"),
                rs.getString("barrio"),
                municipio
            );

            // Asignar dirección completa y concatenada
            d.setDireccionCompleta(direccion); // Asigna el objeto Direccion
            d.setDireccionCompletaString(rs.getString("direccion_completa")); // Asigna la dirección concatenada

            lista.add(d);
        }

        rs.close();
        sql.close();
        con.cerrar();

    } catch (SQLException ex) {
        System.out.println("No se pudo realizar la consulta GET por " + ex);
    }

    return lista;
    
}
}
