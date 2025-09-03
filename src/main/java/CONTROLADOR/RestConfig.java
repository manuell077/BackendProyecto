/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CONTROLADOR;


import UTILS.conexion;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import javax.ws.rs.ApplicationPath;
/**
 *
 * @author Manuel Ardila
 */



//Define la ruta base del proyecto en este caso es "api"
@ApplicationPath("/api")
public class RestConfig  extends    ResourceConfig {
    
    public RestConfig(){ //Constructor de la clase que se ejecuta automaticamente 
        
        conexion con = new conexion();//Se crea una instancia de la clase conexion 
        con.MetodoConectar(); //Y se llama al metodo conectar 
        
         // Registrar el paquete donde están tus controladores
        packages("CONTROLADOR"); 

        // Registrar soporte para multipart (upload de archivos)
        register(MultiPartFeature.class);
       
        
    }
    
     
    
}