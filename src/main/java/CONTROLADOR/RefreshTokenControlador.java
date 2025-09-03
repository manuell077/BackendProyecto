/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CONTROLADOR;

import MODELO.Datos;
import MODELO.DatosDAO;
import MODELO.RefreshTokenRequest;
import MODELO.TokenResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 *
 * @author User
 */
@Path("/refresh-token")
public class RefreshTokenControlador {
    private static final String SECRET_KEY = "manuel270905"; // Cambia esto por una clave segura
    private static final long EXPIRATION_TIME = 120000; // 20 minutos en milisegundos
    private static final long REFRESH_TOKEN_EXPIRY = 7 * 24 * 60 * 60 * 1000; // 7 días
    
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response refreshToken(RefreshTokenRequest refreshTokenRequest) {
        DatosDAO tramitante = new DatosDAO();
        try {
            // Extraer el refreshToken del objeto JSON
            String refreshToken = refreshTokenRequest.getRefreshToken();
            if (refreshToken == null || refreshToken.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\": \"Refresh token no proporcionado\"}").build();
            }

            // Validar refresh token
            Claims claims;
            try {
                claims = Jwts.parser()
                        .setSigningKey(SECRET_KEY.getBytes(StandardCharsets.UTF_8))
                        .parseClaimsJws(refreshToken)
                        .getBody();

                // Verificar expiración
                if (claims.getExpiration().before(new Date())) {
                    return Response.status(Response.Status.UNAUTHORIZED)
                            .entity("{\"error\": \"Refresh token expirado\"}").build();
                }
            } catch (JwtException e) {
                System.err.println("Error al validar refresh token: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"Refresh token inválido\"}").build();
            }

            // Obtener cedula del refresh token
            String cedula = claims.getSubject();
            if (cedula == null) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"Refresh token no contiene cédula\"}").build();
            }
            DatosDAO datos = new DatosDAO();
            // Obtener datos del usuario
            Datos usuario = datos.obtenerPorId(Integer.parseInt(cedula));
            if (usuario == null) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"Usuario no encontrado\"}").build();
            }

            // Generar nuevo access token
            String newAccessToken = Jwts.builder()
                    .setSubject(String.valueOf(usuario.getCedula()))
                    .claim("rol", usuario.getRol())
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                    .signWith(SignatureAlgorithm.HS256, SECRET_KEY.getBytes(StandardCharsets.UTF_8))
                    .compact();

            // Generar nuevo refresh token para rotación
            String newRefreshToken = Jwts.builder()
                    .setSubject(String.valueOf(usuario.getCedula()))
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_EXPIRY))
                    .signWith(SignatureAlgorithm.HS256, SECRET_KEY.getBytes(StandardCharsets.UTF_8))
                    .compact();
            
             List<String> permiso = tramitante.obtenerPermisosPorRol(usuario.getRol());
            
            TokenResponse response = new TokenResponse(newAccessToken,  usuario , newRefreshToken,permiso) ;
            return Response.ok(response).build();
        } catch (Exception e) {
            System.err.println("Error general en refreshToken: " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Error al renovar el token: " + e.getMessage() + "\"}").build();
        }
    }
}
