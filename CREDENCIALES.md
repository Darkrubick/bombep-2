# Credenciales de prueba

Usuarios de Keycloak en el realm `bomerp` (realm-export.json).

## Usuarios

| Rol | Usuario | Contraseña | Observaciones |
|-----|---------|-----------|---------------|
| ADMIN | `admin` | `admin123` | Acceso total al sistema |
| DOCENTE | `docente1` | `docente123` | Aprueba/rechaza asistencias (atributo `carreraId=1`) |
| ESTUDIANTE | `EST-001` | `estudiante123` | Username = código del estudiante (atributo `carreraId=1`) |
| ESTUDIANTE | `estudiante` | `estudiante123` | Usuario demo original |
| VENDEDOR | `vendedor` | `vendedor123` | Legacy, sin uso activo tras la limpieza |

## URLs

- Frontend Angular: http://localhost:4200
- Backend Spring Boot: http://localhost:8080
- Keycloak admin console: http://localhost:38080 (admin / admin123)
- Oracle: localhost:1522 (SYS/123456, APP: BOMERP_APP/123456)

## Qué ve cada rol al entrar al frontend

- **admin**: layout completo — Panel, Asistencias, Aprobar asistencias, Carreras, Estudiantes, Seguimiento, Documentación, Prácticas.
- **docente1**: mismo layout que admin; sin privilegios de escritura en CRUDs administrativos. Ve "Aprobar asistencias".
- **EST-001 / estudiante**: redirige a `/estudiante/asistencia` para registrar su asistencia con foto.

## Reimportar usuarios desde cero

Si Keycloak ya tenía un realm anterior, los cambios de `realm-export.json` no se aplican hasta que se recrea. Para reimportar:

```powershell
cd lp2\bomerp-backend
docker compose -f compose-dev.yml stop keycloak keycloak-db
docker compose -f compose-dev.yml rm -f keycloak keycloak-db
docker volume rm bomerp-backend-dev_keycloak-data bomerp-backend-dev_keycloak-db-data
docker compose -f compose-dev.yml up -d keycloak-db keycloak
```

Verifica que el realm quedó listo con:

```powershell
curl http://localhost:38080/realms/bomerp/.well-known/openid-configuration
```
