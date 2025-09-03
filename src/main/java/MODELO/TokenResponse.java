package MODELO;

import java.util.List;

/**
 *
 * @author Manuel Ardila
 */
public class TokenResponse {
    private String token;
    private Datos usuario;
    private String refreshToken;
    private List<String> permisos;
    
    public TokenResponse(String token, Datos usuario, String refreshToken,List<String> permisos) {
        this.token = token;
        this.usuario = usuario;
        this.refreshToken = refreshToken;
        this.permisos = permisos;
    }
   
    
    // Getters y Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Datos getUsuario() {
        return usuario;
    }

    public void setUsuario(Datos usuario) {
        this.usuario = usuario;
    }
    
    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
    public List<String> getPermisos() {
    return permisos;
}

public void setPermisos(List<String> permisos) {
    this.permisos = permisos;
}
    
}
