package com.transportes.backendguias.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class JwtUtils {

    /**
     * Obtiene el token JWT actual del contexto de seguridad.
     * @return El token JWT, o null si no está presente.
     */
    public Jwt getCurrentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken) {
            return ((JwtAuthenticationToken) authentication).getToken();
        }
        return null;
    }

    /**
     * Extrae un claim del token JWT actual.
     * @param claimName Nombre del claim a extraer (ej. "extension_consultaRole").
     * @return El valor del claim, o null si no existe.
     */
    public String getClaimFromCurrentJwt(String claimName) {
        Jwt jwt = getCurrentJwt();
        if (jwt != null) {
            return jwt.getClaimAsString(claimName);
        }
        return null;
    }

    /**
     * Obtiene el rol del usuario desde el token JWT.
     * @return El rol del usuario (ej. "consulta" o "admin").
     */
    public String getCurrentUserRole() {
        return getClaimFromCurrentJwt("extension_consultaRole");
    }

    /**
     * Obtiene el email del usuario desde el token JWT.
     * @return El email del usuario.
     */
    public String getCurrentUserEmail() {
        // Intentar obtener de "emails" o "email"
        Jwt jwt = getCurrentJwt();
        if (jwt != null) {
            // Puede venir como "emails" (array) o "email" (string)
            if (jwt.getClaim("emails") != null) {
                return jwt.getClaimAsStringList("emails").get(0);
            }
            return jwt.getClaimAsString("email");
        }
        return null;
    }

    /**
     * Obtiene el nombre del usuario desde el token JWT.
     * @return El nombre del usuario.
     */
    public String getCurrentUserName() {
        return getClaimFromCurrentJwt("name");
    }

    /**
     * Valida si el token contiene un rol específico.
     * @param role El rol a validar (ej. "admin").
     * @return true si el usuario tiene el rol, false en caso contrario.
     */
    public boolean hasRole(String role) {
        String currentRole = getCurrentUserRole();
        return role != null && role.equals(currentRole);
    }

    /**
     * Verifica si el usuario actual tiene rol "admin".
     * @return true si es admin, false en caso contrario.
     */
    public boolean isAdmin() {
        return hasRole("admin");
    }

    /**
     * Verifica si el usuario actual tiene rol "consulta".
     * @return true si es consulta, false en caso contrario.
     */
    public boolean isConsulta() {
        return hasRole("consulta");
    }
}