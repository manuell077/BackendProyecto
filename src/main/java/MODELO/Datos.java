/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MODELO;

/**
 *
 * @author Manuel Ardila
 */
public class Datos {
    
    private int cedula;
    private String nombre;
    private int direccion;
    private Long telefono;
    private String correo_electronico;
    private String password;
    private int empresa;
    private int rol;
    private int estado;   
    private int calle;
    private int numero;
    private String barrio;
    private int fkMunicipio;
    private Municipios municipio ;
    private Direccion direccionCompleta;
    private String direccionCompletaString; // Campo para la dirección concatenada

    
    
    
    
    public Datos(){}
    
    public Datos(int cedula,String nombre,int direccion,Long telefono,String correo_electronico ,String password , int empresa, int rol , int estado,int numero , String barrio, int calle,Municipios municipio){
        this.cedula = cedula;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correo_electronico = correo_electronico;
        this.password =  password; 
        this.empresa = empresa;
        this.rol = rol;
        this.estado = estado;
        this.municipio = municipio;
        
    }
    
    public Datos(int cedula,String nombre,int direccion,Long telefono,String correo_electronico ,String password , int rol ,int calle,int numero,String barrio,int fkMunicipio){
        this.cedula = cedula;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correo_electronico = correo_electronico;
        this.password =  password; 
        this.rol = rol;
        this.fkMunicipio = fkMunicipio;
        this.barrio = barrio;
        this.numero = numero;
        this.calle = calle;
        
    }
    
     public Datos(int cedula,String nombre,int direccion,Long telefono,String correo_electronico ,String password , int empresa, int rol , int estado){
        this.cedula = cedula;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correo_electronico = correo_electronico;
        this.password =  password; 
        this.empresa = empresa;
        this.rol = rol;
        this.estado = estado;
        
        
        
        
    }
     
     public Datos(int cedula,String nombre,int direccion,Long telefono,String correo_electronico ,String password , int empresa, int rol , int estado,Direccion direccionCompleta,Municipios municipio){
        this.cedula = cedula;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.correo_electronico = correo_electronico;
        this.password =  password; 
        this.empresa = empresa;
        this.rol = rol;
        this.estado = estado;
        this.direccionCompleta = direccionCompleta;
        this.municipio = municipio;
        
        
        
        
    }
    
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

   public int getDireccion() {
    return direccion;
  }

  public void setDireccion(int direccion) {
    this.direccion = direccion;
  }

  public Long getTelefono() {
    return telefono;
  }

  public void setTelefono(Long telefono) {
    this.telefono = telefono;
   }

  public String getCorreo_electronico() {
    return correo_electronico;
  }

  public void setCorreo_electronico(String correo_electronico) {
    this.correo_electronico = correo_electronico;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public int getEmpresa() {
    return empresa;
  }

  public void setEmpresa(int empresa) {
    this.empresa = empresa;
  }
  
  
  public int getRol() {
    return rol;
}

public void setRol(int rol) {
    this.rol = rol;
}

public int getEstado() {
    return estado;
}

public void setEstado(int estado) {
    this.estado = estado;
}
    
    public int getCalle() { 
        return calle; }
    public void setCalle(int calle) { 
        this.calle = calle; }

    public int getNumero() {
        return numero; }
    public void setNumero(int numero) {
        this.numero = numero; }

    public String getBarrio() { 
        return barrio; }
    
    public void setBarrio(String barrio) { 
        this.barrio = barrio; }

    public int getFkMunicipio() {
    return fkMunicipio;
}

public void setFkMunicipio(int fkMunicipio) {
    this.fkMunicipio = fkMunicipio;
}
   
    public Municipios getMunicipio() { return municipio; }
    public void setMunicipio(Municipios municipio) { this.municipio = municipio; }
    
    // Getter para direccionCompleta
public Direccion getDireccionCompleta() {
    return direccionCompleta;
}

// Setter para direccionCompleta
public void setDireccionCompleta(Direccion direccionCompleta) {
    this.direccionCompleta = direccionCompleta;
}

// Getters y setters existentes...

    public String getDireccionCompletaString() {
        return direccionCompletaString;
    }

    public void setDireccionCompletaString(String direccionCompletaString) {
        this.direccionCompletaString = direccionCompletaString;
    }
}
    

