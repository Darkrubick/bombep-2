# Plan: Roles ADMIN/DOCENTE/ESTUDIANTE con flujo de aprobación de asistencias

Pega esto como primer prompt en una sesión nueva de Claude Code dentro de `C:\Users\crist\Documents\bomerp\bomerp`.

---

## Prompt para la sesión nueva

Implementa roles ADMIN/DOCENTE/ESTUDIANTE en BomERP con flujo de aprobación de asistencias.

### Decisiones ya tomadas

- Renombrar rol **SUPERVISOR → DOCENTE** en Keycloak (`lp2/bomerp-backend/keycloak/realm-export.json`) y en `SecurityConfig.java`.
- Docente ↔ estudiantes: **por carrera**. Añadir `CARRERA_ID` a usuarios docentes/estudiantes vía atributo de Keycloak o tabla `DOCENTE_CARRERAS` (elegir lo más simple).
- **Username Keycloak del estudiante = su código** (`ASISTENCIAS.CODIGO`). Backend lee `preferred_username` del JWT para filtrar.

### Backend (`lp2/bomerp-backend`)

1. Migrar `BOM_CATALOGO.ASISTENCIAS`: agregar
   - `ESTADO_APROBACION VARCHAR2(20) DEFAULT 'PENDIENTE'`
   - `REVISADO_POR VARCHAR2(150)`
   - `FECHA_REVISION TIMESTAMP`

   Guardar DDL en `sql/asistencias-aprobacion.sql` y aplicarlo con:
   ```
   docker exec -i bomerp-oracle sqlplus "sys/123456@localhost:1521/FREEPDB1 as sysdba" < lp2/bomerp-backend/sql/asistencias-aprobacion.sql
   ```

2. `AsistenciaController` / `AsistenciaService`:
   - `POST /api/v1/asistencias` → setear `ESTADO_APROBACION=PENDIENTE` y `CODIGO = preferred_username` del JWT (ignorar el del body si rol = ESTUDIANTE).
   - `GET /api/v1/asistencias/mias` → solo las del estudiante logueado.
   - `GET /api/v1/asistencias/pendientes` → DOCENTE/ADMIN; filtradas por carrera del docente.
   - `POST /api/v1/asistencias/{id}/aprobar` y `/rechazar` → DOCENTE/ADMIN.

3. `SecurityConfig`:
   - `hasRole("ESTUDIANTE")` para POST/mias.
   - `hasAnyRole("DOCENTE","ADMIN")` para pendientes/aprobar/rechazar.
   - Endpoints administrativos restantes: solo ADMIN.

### Keycloak

4. En `realm-export.json`:
   - Renombrar `SUPERVISOR → DOCENTE`.
   - Crear usuarios demo:
     - `docente1` / `docente123` (rol DOCENTE, atributo `carreraId`).
     - `EST-001` / `estudiante123` (rol ESTUDIANTE, username = código).

### Frontend (`lp2/bomerp-frontend`)

5. Guards por rol (leer roles del access token):
   - `admin.guard.ts`
   - `docente.guard.ts`
   - `estudiante.guard.ts`

6. Layouts diferenciados:
   - **ADMIN**: sidebar actual completo.
   - **DOCENTE**: "Inicio" + "Aprobar asistencias" + "Seguimiento estudiantes".
   - **ESTUDIANTE**: "Inicio" + "Mis asistencias" (reutilizar formulario existente) + "Historial".

7. Nueva vista `features/asistencia/aprobacion.ts` para DOCENTE: lista de pendientes con foto, botones **Aprobar** / **Rechazar**.

8. En `features/asistencia/asistencia.ts` (ya existe):
   - Ocultar selector de estudiante si rol = ESTUDIANTE (siempre es él mismo).
   - Mostrar estado PENDIENTE / APROBADA / RECHAZADA en el historial.

9. `app.routes.ts`: aplicar los guards y redirigir después del login según rol.

### No hacer en esta sesión

- No tocar módulos ventas / compras / catálogo.
- No implementar notificaciones push ni email.
- Conservar `ddl-auto: validate` (no cambiar a `update`).

### Verificación

Avanzar por fases. Después de cada fase del backend:

```
lp2\bomerp-backend\mvnw.cmd -f lp2\bomerp-backend\pom.xml test
```

La BD actual ya tiene tablas `BOM_CATALOGO` / `BOM_VENTAS` creadas (ver `sql/init.sql`).
