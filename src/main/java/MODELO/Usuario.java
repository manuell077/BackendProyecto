
package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class Usuario {
    
    private int idUsuarios;
    private int cedula;
    private String password;
    private int fkRol;
    

    // Constructor vacío
    public Usuario() {
    }

    // Constructor lleno
    public Usuario(int idUsuarios, int cedula, String password, int fkRol) {
        this.idUsuarios = idUsuarios;
        this.cedula = cedula;
        this.password = password;
        this.fkRol = fkRol;
    }

    // Getters y Setters

    public int getIdUsuarios() {
        return idUsuarios;
    }

    public void setIdUsuarios(int idUsuarios) {
        this.idUsuarios = idUsuarios;
    }

    public int getCedula() {
        return cedula;
    }

    public void setCedula(int cedula) {
        this.cedula = cedula;
    }

    public String getPassword() {
    return password;
    }

    public void setPassword(String password) {
    this.password = password;
    }

    public int getFkRol() {
        return fkRol;
    }

    public void setFkRol(int fkRol) {
        this.fkRol = fkRol;
    }
    
}
