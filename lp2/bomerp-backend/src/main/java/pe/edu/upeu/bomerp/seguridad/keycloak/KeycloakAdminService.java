package pe.edu.upeu.bomerp.seguridad.keycloak;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * Wrapper sobre el Admin REST de Keycloak para crear/editar/eliminar usuarios
 * desde el backend. Usa client_credentials con el cliente confidencial
 * "bomerp-backend-admin" declarado en realm-export.json.
 */
@Service
public class KeycloakAdminService {

    private final RestClient http = RestClient.builder().build();
    private final String serverUrl;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public KeycloakAdminService(
            @Value("${bomerp.keycloak.server-url}") String serverUrl,
            @Value("${bomerp.keycloak.realm}") String realm,
            @Value("${bomerp.keycloak.admin-client-id}") String clientId,
            @Value("${bomerp.keycloak.admin-client-secret}") String clientSecret) {
        this.serverUrl = serverUrl;
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public record NuevoUsuario(String username, String password, String nombre, String apellido,
                               String email, String rol, Map<String, List<String>> atributos) {}

    public record ActualizarUsuario(String nombre, String apellido, String email, Boolean habilitado,
                                    Map<String, List<String>> atributos) {}

    private String token() {
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        Map<?, ?> res = http.post()
                .uri(serverUrl + "/realms/" + realm + "/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body)
                .retrieve()
                .body(Map.class);
        if (res == null || res.get("access_token") == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Keycloak no devolvió token");
        }
        return res.get("access_token").toString();
    }

    public String crearUsuario(NuevoUsuario u) {
        String tok = token();
        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("username", u.username());
        payload.put("enabled", true);
        payload.put("emailVerified", true);
        payload.put("firstName", u.nombre() == null ? "" : u.nombre());
        payload.put("lastName", u.apellido() == null ? "" : u.apellido());
        payload.put("email", u.email() == null ? "" : u.email());
        payload.put("attributes", u.atributos() == null ? Map.of() : u.atributos());
        payload.put("requiredActions", List.of());
        payload.put("credentials", List.of(Map.of(
                "type", "password",
                "value", u.password(),
                "temporary", false)));
        try {
            var res = http.post()
                    .uri(serverUrl + "/admin/realms/" + realm + "/users")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tok)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
            URI location = res.getHeaders().getLocation();
            if (location == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Keycloak no devolvió Location");
            }
            String path = location.getPath();
            String userId = path.substring(path.lastIndexOf('/') + 1);
            asignarRolRealm(tok, userId, u.rol());
            return userId;
        } catch (HttpClientErrorException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El username ya existe en Keycloak");
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Error llamando a Keycloak: " + e.getStatusCode() + " " + e.getResponseBodyAsString());
        }
    }

    public String buscarUserIdPorUsername(String username) {
        String tok = token();
        List<?> lista = http.get()
                .uri(serverUrl + "/admin/realms/" + realm + "/users?exact=true&username={u}", username)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tok)
                .retrieve()
                .body(List.class);
        if (lista == null || lista.isEmpty()) return null;
        Map<?, ?> primero = (Map<?, ?>) lista.get(0);
        Object id = primero.get("id");
        return id == null ? null : id.toString();
    }

    public void actualizarUsuario(String userId, ActualizarUsuario u) {
        String tok = token();
        Map<String, Object> payload = new java.util.HashMap<>();
        if (u.nombre() != null) payload.put("firstName", u.nombre());
        if (u.apellido() != null) payload.put("lastName", u.apellido());
        if (u.email() != null) payload.put("email", u.email());
        if (u.habilitado() != null) payload.put("enabled", u.habilitado());
        if (u.atributos() != null) payload.put("attributes", u.atributos());
        try {
            http.put()
                    .uri(serverUrl + "/admin/realms/" + realm + "/users/" + userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tok)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Error actualizando usuario en Keycloak: " + e.getStatusCode());
        }
    }

    public void eliminarUsuario(String userId) {
        String tok = token();
        try {
            http.delete()
                    .uri(serverUrl + "/admin/realms/" + realm + "/users/" + userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tok)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ignored) {
            // ya no existe, lo consideramos éxito
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Error eliminando usuario en Keycloak: " + e.getStatusCode());
        }
    }

    private void asignarRolRealm(String tok, String userId, String rolNombre) {
        if (rolNombre == null || rolNombre.isBlank()) return;
        Map<?, ?> rol = http.get()
                .uri(serverUrl + "/admin/realms/" + realm + "/roles/{r}", rolNombre)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tok)
                .retrieve()
                .body(Map.class);
        if (rol == null || rol.get("id") == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Rol '" + rolNombre + "' no existe en Keycloak");
        }
        http.post()
                .uri(serverUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tok)
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(Map.of("id", rol.get("id"), "name", rol.get("name"))))
                .retrieve()
                .toBodilessEntity();
    }
}
