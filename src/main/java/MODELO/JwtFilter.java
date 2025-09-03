
package MODELO;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.io.IOException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;

/**
 *
 * @author Manuel Ardila
 */

@Provider 
// Indica a JAX-RS que esta clase es un proveedor. 
// Esto hace que el contenedor (Tomcat, Payara, etc.) registre automáticamente este filtro.

@Secured 
// Anotación personalizada que tú creaste (@NameBinding).
// Sirve para que este filtro solo se aplique a los endpoints que lleven @Secured.

public class JwtFilter implements ContainerRequestFilter {
// Esta clase implementa ContainerRequestFilter, 
// lo que significa que intercepta cada request antes de llegar al recurso REST.

    private static final String SECRET_KEY = "manuel270905"; 
    // Llave secreta usada para validar la firma del JWT.
    // IMPORTANTE: nunca hardcodear esto en producción, debería estar en variables de entorno o un keystore.

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        // Este método se ejecuta automáticamente en cada petición que entra 
        // a un recurso marcado con @Secured.

        String authHeader = requestContext.getHeaderString("Authorization");
        // Obtiene el header "Authorization" de la petición HTTP.
        // Ejemplo esperado: "Authorization: Bearer <token>"

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Si el header es nulo o no empieza con "Bearer ",
            // significa que no se envió un token válido.

            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"Token requerido\"}").build());
            // Se interrumpe la ejecución de la petición y se responde con código 401 (no autorizado).
        } else {
            // Si hay un header correcto, se procesa el token.

            String token = authHeader.substring("Bearer ".length()).trim();
            // Extrae el token real eliminando la palabra "Bearer " del inicio y quitando espacios.

            try {
                Claims claims = Jwts.parser()
                        .setSigningKey(SECRET_KEY.getBytes())
                        .parseClaimsJws(token)
                        .getBody();
                // Aquí la librería JJWT:
                // - Verifica la firma del token con la clave secreta.
                // - Comprueba si está expirado.
                // - Si es válido, devuelve el "payload" (claims).

                requestContext.setProperty("cedula", claims.getSubject());
                // Guarda el "subject" del token (ej: la cédula del usuario)
                // como propiedad en el request, para usarlo más adelante.

                requestContext.setProperty("rol", claims.get("rol", Integer.class));
                // Guarda el "rol" del usuario (guardado en el claim del token)
                // como propiedad en el request, para que el endpoint lo pueda consultar.
            } catch (Exception e) {
                // Si el token es inválido, tiene firma incorrecta o está expirado,
                // la librería lanza una excepción.

                requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"Token inválido o expirado\"}").build());
                // En ese caso, se devuelve un 401 con un mensaje de error.
            }
        }
    }
}


