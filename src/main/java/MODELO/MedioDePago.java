package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class MedioDePago {
     private int idMedioDePago;
    private String nombre;
    private int fkEstado;
    
    public MedioDePago(int idMedioDePago, String nombre, int fkEstado) {
        this.idMedioDePago = idMedioDePago;
        this.nombre = nombre;
        this.fkEstado = fkEstado;
    }

    // Getters y Setters
    public int getIdMedioDePago() {
        return idMedioDePago;
    }

    public void setIdMedioDePago(int idMedioDePago) {
        this.idMedioDePago = idMedioDePago;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getFkEstado() {
        return fkEstado;
    }

    public void setFkEstado(int fkEstado) {
        this.fkEstado = fkEstado;
    }
}
