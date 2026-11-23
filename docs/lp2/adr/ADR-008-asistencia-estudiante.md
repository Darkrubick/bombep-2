# ADR-008: Registro de asistencia por estudiante

El usuario con rol de realm `ESTUDIANTE` dispone de una pantalla separada para subir su fotografía y registrar su propia asistencia como presente. El código proviene de `preferred_username` y el nombre de `name`, ambos incluidos en el token firmado de Keycloak; no se aceptan datos de identidad enviados desde el navegador. La cuenta debe tener nombre y apellido configurados.

El historial, las fotografías de otros estudiantes y el registro administrativo de estados están limitados al rol `ADMIN`. Los estudiantes sin rol ADMIN únicamente pueden usar el endpoint de registro propio dentro de `/api/`. Las cuentas y sus roles se administran en Keycloak; el catálogo de seguimiento no constituye una identidad de acceso.
