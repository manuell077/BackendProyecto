/**
 * Paquete que contiene las clases de acceso a datos para la gestión de empresas.
 */
package MODELO;

import MODELO.Empresa;
import UTILS.conexion;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Clase de acceso a datos (DAO) para gestionar operaciones CRUD sobre la tabla de empresas en la base de datos.
 * Proporciona métodos para insertar, actualizar y consultar registros de empresas.
 * 
 * @author Manuel Ardila
 * @version 1.0
 * @since 17 de agosto de 2025
 */
public class EmpresaDAO {
    // Instancia de la conexión a la base de datos
    conexion con = new conexion();
    // Objeto para trabajar con sentencias SQL
    PreparedStatement sql;
    
    /**
     * Inserta una nueva empresa en la base de datos.
     * 
     * @param empresa Objeto Empresa que contiene la información de la empresa a insertar.
     */
    public void insertar(Empresa empresa) {
        try {
            con.MetodoConectar();
            sql = con.con.prepareStatement(
                "INSERT INTO empresa (nit, nombre_empresa, direccion, linea_de_atencion, correo_empresa) " +
                "VALUES (?, ?, ?, ?, ?)");
            sql.setObject(1, empresa.getNit());
            sql.setString(2, empresa.getNombreEmpresa());
            sql.setInt(3, empresa.getDireccion());
            sql.setString(4, empresa.getLineaDeAtencion());
            sql.setString(5, empresa.getCorreoEmpresa());
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al insertar empresa: " + ex.getMessage());
        }
    }
    
      

    /**
     * Actualiza completamente la información de una empresa en la base de datos.
     * 
     * @param empresa Objeto Empresa con la información actualizada de la empresa.
     */
    public void actualizarCompleto(Empresa empresa) {
        try {
            con.MetodoConectar();
            PreparedStatement sqlDireccion = null;
            
            sqlDireccion = con.con.prepareStatement(
                    "UPDATE direccion SET calle = ?, numero = ?, barrio = ?, fk_municipio = ? WHERE id_direccion = ?");
                sqlDireccion.setInt(1, empresa.getCalle());
                sqlDireccion.setInt(2, empresa.getNumero());
                sqlDireccion.setString(3, empresa.getBarrio());
                sqlDireccion.setInt(4, empresa.getFkMunicipio());
                sqlDireccion.setInt(5, empresa.getDireccion());
                sqlDireccion.executeUpdate();
                sqlDireccion.close();
            
            
            sql = con.con.prepareStatement(
                "UPDATE empresa SET nombre_empresa = ?, fk_direccion = ?, linea_de_atencion = ?, correo_empresa = ? " +
                "WHERE nit = ?");
            sql.setString(1, empresa.getNombreEmpresa());
            sql.setInt(2, empresa.getDireccion());
            sql.setString(3, empresa.getLineaDeAtencion());
            sql.setString(4, empresa.getCorreoEmpresa());
            sql.setString(5, empresa.getNit());
            sql.executeUpdate();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al actualizar empresa completamente: " + ex.getMessage());
        }
    }

    
    
    /**
     * Obtiene todas las empresas registradas en la base de datos.
     * 
     * @return Lista de objetos Empresa con la información de todas las empresas.
     */
    public List<Empresa> obtenerTodos() {
        List<Empresa> empresas = new ArrayList<>();
        try {
            ResultSet rs = null;
            con.MetodoConectar();
            String query = "SELECT e.nit, e.nombre_empresa, e.fk_direccion, e.linea_de_atencion, e.correo_empresa, " +
                          "d.id_direccion, d.calle, d.numero, d.barrio, d.fk_municipio, " +
                          "m.id_municipio, m.municipio AS nombre_municipio, m.departamento_id " +
                          "FROM empresa e " +
                          "LEFT JOIN direccion d ON e.fk_direccion = d.id_direccion " +
                          "LEFT JOIN municipios m ON d.fk_municipio = m.id_municipio";
            sql = con.con.prepareStatement(query);
            rs = sql.executeQuery();

            while (rs.next()) {
                // Datos de la empresa
                String nit = rs.getString("nit");
                String nombreEmpresa = rs.getString("nombre_empresa");
                int fkDireccion = rs.getInt("fk_direccion");
                String lineaDeAtencion = rs.getString("linea_de_atencion");
                String correoEmpresa = rs.getString("correo_empresa");

                // Datos de la dirección
                Direccion direccion = null;
                if (rs.getInt("id_direccion") != 0 && !rs.wasNull()) { // Verifica si hay una dirección asociada
                    int idMunicipio = rs.getInt("id_municipio");
                    Municipios municipio = null;
                    if (idMunicipio != 0 && !rs.wasNull()) { // Verifica si hay un municipio asociado
                        municipio = new Municipios(
                            idMunicipio,
                            rs.getString("nombre_municipio"),
                            rs.getInt("departamento_id")
                        );
                    }
                    direccion = new Direccion(
                        rs.getInt("id_direccion"),
                        rs.getInt("calle"),
                        rs.getInt("numero"),
                        rs.getString("barrio"),
                        municipio
                    );
                }
                
                Empresa empresa = new Empresa(nit, nombreEmpresa, fkDireccion,lineaDeAtencion,correoEmpresa, direccion);
                empresas.add(empresa);
            }
            rs.close();
            con.cerrar();
        } catch (SQLException ex) {
            System.out.println("Error al obtener todas las empresas: " + ex.getMessage());
        }
        return empresas;
    }
    
    
    
    
}
