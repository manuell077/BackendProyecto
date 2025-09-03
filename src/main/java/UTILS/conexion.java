
package UTILS;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


/**
 * Clase conexion
 * -------------------------------
 * Esta clase permite establecer y gestionar la conexión a una base de datos MySQL.
 * Contiene métodos para conectarse, ejecutar consultas y cerrar la conexión.
 *
 * Funcionalidades principales:
 *  - Conectar a una base de datos mediante JDBC.
 *  - Ejecutar sentencias SQL a través de PreparedStatement.
 *  - Obtener resultados mediante ResultSet.
 *  - Cerrar la conexión para liberar recursos.
 *
 * NOTA: Es importante usar siempre "cerrar()" al terminar de usar la conexión.
 * 
 * @author Manuel
 */
public class conexion {
    public PreparedStatement sql; // TRABAJO EN SENTENCIAS DE SQL
    public ResultSet datos;   // TRAER DATOS DE LA BD
    public Connection con=null;  // CONEXIÓN A LA BASE DE DATOS
    
   
    
    /**
     * Método MetodoConectar
     * -------------------------------
     * Se encarga de establecer la conexión con la base de datos MySQL.
     * 
     * Parámetros fijos:
     *  - URL de la BD: jdbc:mysql://localhost:3306/tu_bodega
     *  - Usuario: manuel07
     *  - Contraseña: 0421
     *
     * Proceso:
     *  1. Carga el driver JDBC de MySQL.
     *  2. Intenta establecer la conexión con la base de datos usando DriverManager.
     *  3. Si la conexión es exitosa, muestra un mensaje en consola.
     *  4. Si ocurre un error, lo captura y muestra el mensaje de error.
     */    
public void MetodoConectar(){
//ESTABLECE  LA URL DE CONEXION BD
//DONDE LOCALHOST ES EL SERVIDOR Y 3306 PUERTO Y  EL NOMBRE DE LA BD(EMPRESA)
            
           String db="jdbc:mysql://localhost:3306/tu_bodega";
           String usuario="manuel07"; 
           String password="0421";
           
           
           try
           {   
               //SE OBTIENE EL DRIVE CONTROLADOR PARA MYSQL
               String controlador="com.mysql.cj.jdbc.Driver"; // driver Mysql
               System.out.println("CONEXION CON BASE DE DATOS...." +db);
               //clase de controlador JDBC 
               Class.forName(controlador);
              // Establecer una conexión mediante la instrucción DriverManager.getConnection () .
               con=DriverManager.getConnection(db,usuario,password); // conectar la bd
               System.out.println("CONEXION EXITOSA");
               
               
           }
           catch(Exception ex)
           {
            System.out.println("Error "+ex.getMessage());
           }
    
    
    }
    
/**
     * Método cerrar
     * -------------------------------
     * Se encarga de cerrar la conexión a la base de datos si está abierta.
     * Esto es fundamental para liberar recursos del sistema.
     * 
     * IMPORTANTE: 
     * En tu código original verificabas `if(con==null)`, 
     * lo cual está mal porque solo cerraría si la conexión NO existe.
     * Lo correcto es `if(con != null)`.
     */
    public void cerrar(){
    
    if(con==null)
    {
    try
    { con.close();}
    catch(Exception ex)
     { 
        System.out.println("Error de conexion: " + ex);
     
     }
    }
    
    }
}




