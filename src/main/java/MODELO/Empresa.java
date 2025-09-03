package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class Empresa {
    private String nit;
    private String nombreEmpresa;
    private int direccion;
    private String lineaDeAtencion;
    private String correoEmpresa;
    private Direccion dire;
    private int fkMunicipio;
    private int calle;
    private int numero;
    private String barrio;
    
    public Empresa(){}
    
    // Constructor
    public Empresa(String nit, String nombreEmpresa, int direccion, String lineaDeAtencion, String correoEmpresa,Direccion dire) {
        this.nit = nit;
        this.nombreEmpresa = nombreEmpresa;
        this.direccion = direccion;
        this.lineaDeAtencion = lineaDeAtencion;
        this.correoEmpresa = correoEmpresa;
        this.dire = dire;
    }
    public Empresa(String nit, String nombreEmpresa, int direccion, String lineaDeAtencion, String correoEmpresa,int fkMunicipio , int calle , int numero ,String barrio) {
        this.nit = nit;
        this.nombreEmpresa = nombreEmpresa;
        this.direccion = direccion;
        this.lineaDeAtencion = lineaDeAtencion;
        this.correoEmpresa = correoEmpresa;
        this.fkMunicipio = fkMunicipio;
        this.calle = calle;
        this.numero = numero;
        this.barrio = barrio;
        
    }

    // Getters y Setters
    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public int getDireccion() {
        return direccion;
    }

    public void setDireccion(int direccion) {
        this.direccion = direccion;
    }

    public String getLineaDeAtencion() {
        return lineaDeAtencion;
    }

    public void setLineaDeAtencion(String lineaDeAtencion) {
        this.lineaDeAtencion = lineaDeAtencion;
    }

    public String getCorreoEmpresa() {
        return correoEmpresa;
    }

    public void setCorreoEmpresa(String correoEmpresa) {
        this.correoEmpresa = correoEmpresa;
    }
    
    public Direccion getDire() {
    return dire;
}

public void setDire(Direccion dire) {
    this.dire = dire;
}

public int getCalle() {
    return calle;
}

public void setCalle(int calle) {
    this.calle = calle;
}

public int getNumero() {
    return numero;
}

public void setNumero(int numero) {
    this.numero = numero;
}

public String getBarrio() {
    return barrio;
}

public void setBarrio(String barrio) {
    this.barrio = barrio;
}

public int getFkMunicipio() {
    return fkMunicipio;
}

public void setFkMunicipio(int fkMunicipio) {
    this.fkMunicipio = fkMunicipio;
}
}
