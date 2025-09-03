
package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class UsuarioRol {
    private int cedula;
    private String nombre;
    private String direccion;
    private long telefono;
    private String correoElectronico;
    private String nombreRol;

    // Constructor vacío
    public UsuarioRol() {
    }

    // Constructor con todos los campos
    public UsuarioRol(int cedula, String nombre, String direccion, long telefono, String correoElectronico, String nombreRol) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correoElectronico = correoElectronico;
        this.nombreRol = nombreRol;
    }

    // Getters y Setters
    public int getCedula() {
        return cedula;
    }

    public void setCedula(int cedula) {
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public long getTelefono() {
        return telefono;
    }

    public void setTelefono(long telefono) {
        this.telefono = telefono;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }
}
