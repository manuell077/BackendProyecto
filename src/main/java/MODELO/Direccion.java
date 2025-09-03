
package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class Direccion {
    private int idDireccion;
    private int calle;
    private int numero;
    private String barrio;
    private Municipios municipio;

    public Direccion(int idDireccion, int calle, int numero, String barrio, Municipios municipio) {
        this.idDireccion = idDireccion;
        this.calle = calle;
        this.numero = numero;
        this.barrio = barrio;
        this.municipio = municipio;
    }

    // Getter y Setter para idDireccion
    public int getIdDireccion() {
        return idDireccion;
    }

    public void setIdDireccion(int idDireccion) {
        this.idDireccion = idDireccion;
    }

    // Getter y Setter para calle
    public int getCalle() {
        return calle;
    }

    public void setCalle(int calle) {
        this.calle = calle;
    }

    // Getter y Setter para numero
    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    // Getter y Setter para barrio
    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }

    // Getter y Setter para municipio
    public Municipios getMunicipio() {
        return municipio;
    }

    public void setMunicipio(Municipios municipio) {
        this.municipio = municipio;
    }
}
