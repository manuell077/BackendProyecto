package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class Municipios {
    
    private int idMunicipio;
    private String nombreMunicipio;
    private int departamentoId;

    // Constructor vacío
    public Municipios() {}
    
    public Municipios(int idMunicipio, String nombreMunicipio, int departamentoId) {
        this.idMunicipio = idMunicipio;
        this.nombreMunicipio = nombreMunicipio;
        this.departamentoId = departamentoId;
        
    }

    // Getters y Setters
    public int getIdMunicipio() {
        return idMunicipio;
    }

    public void setIdMunicipio(int idMunicipio) {
        this.idMunicipio = idMunicipio;
    }

    public String getNombreMunicipio() {
        return nombreMunicipio;
    }

    public void setNombreMunicipio(String nombreMunicipio) {
        this.nombreMunicipio = nombreMunicipio;
    }

    public int getDepartamentoId() {
        return departamentoId;
    }

    public void setDepartamentoId(int departamentoId) {
        this.departamentoId = departamentoId;
    }    
}
