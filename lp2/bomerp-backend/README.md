# bomerp-backend

Backend único de LP2 (BomERP): Spring Boot 4.0.7 + Spring Modulith, sin
reactor multi-módulo. Ver [`../CLAUDE.md`](../CLAUDE.md) para las
convenciones de arquitectura completas y [`../../docs/lp2/adr/`](../../docs/lp2/adr/)
para las decisiones registradas (ADR-001 a ADR-003).

**Estado actual:** S1 completa — scaffold de Spring Initializr
(`BomerpBackendApplication`, `HelloController`, `OpenApiConfig`), paquete
compartido `exception`/`filter` (`GlobalExceptionHandler`,
`CorrelationIdFilter`), módulo `catalogo` (`Categoria`, `Producto`) y
`ModularityTests` en verde.

## Prerrequisitos

- **Java 21** — único requisito local. No instalar Maven aparte: el
  proyecto trae Maven Wrapper (`mvnw` / `mvnw.cmd`), que descarga y cachea
  la versión exacta de Maven (3.9.9) sola.
- **Docker** (para el contenedor Oracle de DEV — ver más abajo).

## Levantar el ambiente DEV

1. Levantar la base de datos Oracle:

   ```bash
   docker compose -f compose-dev.yml up -d
   ```

   Crea el contenedor `bomerp-oracle` (`gvenzl/oracle-free:23-slim`), puerto
   `1521`, con el usuario de aplicación `BOMERP_APP` (contraseña `123456`,
   valor de laptop en texto plano — no es secreto real, ver `../CLAUDE.md`
   sección "Ambientes").

2. Ejecutar la aplicación:

   ```bash
   # Windows
   .\mvnw.cmd spring-boot:run

   # macOS/Linux
   ./mvnw spring-boot:run
   ```

   Usa el perfil `dev` (`application-dev.yml`) por defecto — conecta a
   `jdbc:oracle:thin:@localhost:1521/FREEPDB1`.

## Verificar

```bash
# Windows
.\mvnw.cmd clean test

# macOS/Linux
./mvnw clean test
```

Compila y corre las pruebas, incluida `ModularityTests` (verifica los
límites entre módulos de Spring Modulith) — no requiere Oracle levantado
para ese chequeo estructural. Las pruebas que sí requieren
datos reales necesitan el contenedor Oracle del paso 1.

## Documentación de la API

Con la aplicación corriendo, Swagger UI queda disponible en
`http://localhost:8080/swagger-ui.html` (vía `springdoc-openapi`).

## Avanzar por sesión

Para implementar el incremento de una sesión específica (S1 a S16), usa el
skill `lp2-sesion` (`../.claude/skills/lp2-sesion/SKILL.md`) en vez de
codificar directamente — aplica solo el alcance de esa sesión y verifica
con los comandos de esta misma sección.
# Asistencias desde Android en DEV

La tabla de asistencias se crea una vez ejecutando `sql/asistencias.sql` en
Oracle como propietario de `BOM_CATALOGO`. La instalación local ya existente
puede requerir permisos de administrador para crear la tabla y concederlos a
`BOMERP_APP`. Las pruebas de integración de asistencia requieren esta tabla.
Para los catálogos de seguimiento y documentación se ejecuta igualmente, una
sola vez, `sql/seguimiento-documentacion.sql` con esos mismos permisos.
Si la tabla `TIPOS_DOCUMENTO` ya existía antes de añadir archivos Word, ejecuta
en su lugar `sql/documentacion-archivos.sql` para agregar las columnas nuevas.

Para acceder desde un teléfono Android por USB sin cambiar las direcciones de
Keycloak del proyecto, instala Android Platform Tools en la computadora, activa
la depuración USB y autoriza la conexión en el teléfono. Con el backend,
Keycloak y el frontend en ejecución, ejecuta:

```powershell
adb reverse tcp:4200 tcp:4200
adb reverse tcp:8080 tcp:8080
adb reverse tcp:38080 tcp:38080
```

Abre `http://localhost:4200` en el navegador del teléfono, inicia sesión y
selecciona **Asistencias**. El selector de foto solicitará la cámara según el
navegador. También está disponible el acceso por Wi-Fi descrito abajo.

## Asistencias por Wi-Fi en DEV

Con la IP actual de la computadora, `10.75.186.246`, el acceso es
`https://10.75.186.246:8443/asistencias`. Mantén Oracle, Keycloak, el backend y
el proxy móvil encendidos. La computadora y el teléfono deben estar en la misma
red, que debe permitir conexiones entre dispositivos. Windows debe permitir los
puertos 8443 y 8888 en la red privada.

En el teléfono descarga `http://10.75.186.246:8888/certificado` e instala el
certificado como autoridad certificadora. En Android suele estar en Ajustes >
Seguridad > Cifrado y credenciales > Instalar certificado > Certificado de CA;
en iOS hay que instalar el perfil y activar la confianza total en Ajustes >
General > Información > Ajustes de confianza de certificados. Los nombres
pueden variar según la versión. Verifica la huella SHA-256 del certificado en
la computadora antes de confiar en él, ya que la descarga es por HTTP:

```powershell
node -e "require('http').get('http://10.75.186.246:8888/certificado',r=>{let s='';r.on('data',x=>s+=x);r.on('end',()=>console.log(new (require('crypto').X509Certificate)(s).fingerprint256))})"
```

Para iniciar nuevamente el acceso móvil, compila el frontend con `npm run build`
en `bomerp-frontend` y, desde `bomerp-backend`, ejecuta:

```powershell
docker compose -f compose-dev.yml up -d
$env:BOMERP_MOVIL_IP = '10.75.186.246'
docker compose -f compose-movil-dev.yml up -d
.\mvnw.cmd spring-boot:run
```

El proxy sirve la compilación del frontend y se enlaza solo a la IP indicada.
Si cambia la IP, cambia `BOMERP_MOVIL_IP`, configura la nueva dirección HTTPS
en `bomerp.movil.origen` de `application-dev.yml` (o mediante la variable
`BOMERP_MOVIL_ORIGEN`), reinicia el backend y el proxy, y añade el nuevo origen
y URI de redirección en el cliente `bomerp-frontend` de Keycloak. El acceso
móvil está preparado para asistencias; los demás módulos conservan sus URL de
desarrollo originales.

## Cuentas de estudiantes

En el realm `bomerp` de Keycloak crea una cuenta por estudiante, usando su
código como nombre de usuario. Completa nombre y apellido, asigna una contraseña
y agrega el rol de realm `ESTUDIANTE`. El rol ya existe en el Keycloak de DEV
actual; en otra instalación debe crearse antes de asignarlo. Las personas que
figuran en Seguimiento no crean automáticamente cuentas de acceso.

Al iniciar sesión, el estudiante accede a `/estudiante/asistencia`, donde puede
subir su foto. El backend obtiene el código y el nombre del token y registra la
asistencia como `PRESENTE`. El historial y las fotos se consultan desde la
cuenta con rol `ADMIN`, en `/asistencias`.
