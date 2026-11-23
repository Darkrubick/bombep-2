# ADR-007: Acceso móvil a asistencias en DEV

Para acceder a asistencias desde la Wi-Fi de desarrollo se usa un proxy Caddy con HTTPS y una autoridad certificadora local. El teléfono debe confiar en esa CA. El proxy se enlaza a la IP Wi-Fi elegida y envía la SPA, las peticiones de asistencia y Keycloak bajo el mismo origen HTTPS. No se eliminan la autenticación ni PKCE.

Keycloak acepta las cabeceras del proxy de desarrollo. El backend valida firmas con las claves de Keycloak y acepta únicamente el emisor local habitual y el emisor HTTPS móvil configurado explícitamente. El cliente de Keycloak debe autorizar la URL móvil concreta. Este acceso es para DEV; no sustituye una configuración de despliegue con dominio y certificado público.
