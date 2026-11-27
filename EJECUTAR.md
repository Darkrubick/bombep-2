# Cómo ejecutar BomERP en cualquier PC

Guía completa para clonar, configurar y arrancar el Sistema de Gestión de Prácticas Profesionales (BomERP) en otra computadora: base de datos Oracle, Keycloak, backend Spring Boot y frontend Angular.

> **Importante:** Cada bloque de comandos asume que abres una terminal en la raíz del repositorio clonado (`bombep-2/` o la carpeta donde lo descargues).

---

## 1. Requisitos previos

Instala estos programas en la nueva PC antes de comenzar:

| Herramienta | Versión recomendada | Verificar en terminal |
|---|---|---|
| **Git** | Cualquiera reciente | `git --version` |
| **Docker Desktop** | Con soporte Docker Compose v2 y WSL2 (en Windows) | `docker --version` y `docker compose version` |
| **Java JDK** | **Java 21 LTS** | `java -version` |
| **Node.js** | **v20.x o v22.x LTS** | `node -v` |
| **npm** | Incluido con Node.js (v10+) | `npm -v` |

> [!IMPORTANT]
> En Windows, asegúrate de que **Docker Desktop** esté iniciado y con el icono en verde antes de ejecutar cualquier comando de contenedores.

---

## 2. Puertos de red que utiliza el sistema

Asegúrate de que no haya otros servicios ocupando estos puertos:

| Servicio | URL / Puerto | Descripción |
|---|---|---|
| **Frontend Angular** | `http://localhost:4200` | Interfaz web de usuario |
| **Backend Spring Boot** | `http://localhost:8080` | API REST |
| **Swagger UI** | `http://localhost:8080/swagger-ui.html` | Documentación interactiva de la API |
| **Keycloak** | `http://localhost:38080` | Servidor IAM / OAuth2 / OpenID Connect |
| **Oracle Database** | `localhost:1522` | Base de datos principal (Oracle Free 23c) |
| **PostgreSQL Keycloak**| `localhost:35432` | Base de datos interna de Keycloak |
| **PostgreSQL Seguridad**| `localhost:5431` | Base de datos de soporte seguridad |

---

## 3. Clonar el repositorio

Abre una terminal (PowerShell, CMD o Bash) en la carpeta donde deseas guardar el proyecto:

```bash
git clone https://github.com/Darkrubick/bombep-2.git
cd bombep-2
```

---

## 4. Levantar la infraestructura (Docker)

Desde la raíz del proyecto clonado:

```bash
cd lp2/bomerp-backend
docker compose -f compose-dev.yml up -d
```

Este comando descargará las imágenes y levantará los 4 contenedores necesarios:
1. `bomerp-oracle`: Oracle Database Free 23c.
2. `bomerp-keycloak`: Servidor Keycloak 26 configurado con el realm `bomerp`.
3. `bomerp-keycloak-db`: Base de datos PostgreSQL para Keycloak.
4. `bomerp-seguridad-db`: Base de datos de seguridad.

### Verificar que Oracle esté listo
La primera vez, Oracle puede tardar entre 1 y 2 minutos en inicializarse. Comprueba su estado con:

```bash
docker compose -f compose-dev.yml ps
```
Espera hasta que el contenedor `bomerp-oracle` muestre el estado `(healthy)`.

---

## 5. Inicializar la base de datos Oracle (Solo la primera vez)

Una vez que Oracle esté `healthy`, debes cargar el esquema y las tablas de prácticas, docentes, asistencias y expedientes.

Ejecuta el siguiente bloque de comandos según tu sistema operativo:

### En Windows (PowerShell)
Abre PowerShell en `lp2\bomerp-backend` y corre:

```powershell
# 1. Esquema base y catálogo inicial
Get-Content sql\init.sql | docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba"

# 2. Ajuste de foto en asistencias
@"
ALTER TABLE BOM_CATALOGO.ASISTENCIAS MODIFY (FOTO BLOB NULL);
ALTER TABLE BOM_CATALOGO.ASISTENCIAS ADD (FOTO_NOMBRE VARCHAR2(80 CHAR));
EXIT;
"@ | docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba"

# 3. Módulos de docentes, asistencias, prácticas y Keycloak
$scripts = @(
  'docentes.sql',
  'empresas-ampliar.sql',
  'asistencias-aprobacion.sql',
  'justificaciones.sql',
  'practicas-docente.sql',
  'keycloak-user-id.sql'
)
foreach ($s in $scripts) {
  Write-Host "Ejecutando $s..."
  Get-Content "sql\$s" | docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba"
}
```

### En Linux / macOS (Bash)
Abre la terminal en `lp2/bomerp-backend` y corre:

```bash
# 1. Esquema base
docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba" < sql/init.sql

# 2. Ajuste de foto en asistencias
docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba" <<'SQL'
ALTER TABLE BOM_CATALOGO.ASISTENCIAS MODIFY (FOTO BLOB NULL);
ALTER TABLE BOM_CATALOGO.ASISTENCIAS ADD (FOTO_NOMBRE VARCHAR2(80 CHAR));
EXIT;
SQL

# 3. Módulos de docentes, asistencias, prácticas y Keycloak
for s in docentes.sql empresas-ampliar.sql asistencias-aprobacion.sql \
         justificaciones.sql practicas-docente.sql keycloak-user-id.sql; do
  echo "Ejecutando $s..."
  docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba" < "sql/$s"
done
```

> [!NOTE]
> Los datos persistirán automáticamente en volúmenes de Docker, por lo que **no** tendrás que volver a ejecutar este paso en futuros arranques.

---

## 6. Arrancar el Backend (Spring Boot)

Abre una **nueva terminal**, sitúate en la carpeta del backend y arráncalo:

```bash
cd lp2/bomerp-backend

# En Windows:
.\mvnw.cmd spring-boot:run

# En Linux o macOS:
./mvnw spring-boot:run
```

*La primera vez descargará dependencias de Maven. Cuando veas `Started BomerpBackendApplication`, el backend estará listo y escuchando en el puerto 8080.*

---

## 7. Arrancar el Frontend (Angular)

Abre otra **nueva terminal** para el frontend:

```bash
cd lp2/bomerp-frontend

# 1. Instalar dependencias de Node.js (solo la primera vez)
npm install

# 2. Iniciar servidor de desarrollo
npm start
```

Ingresa desde tu navegador a:
👉 **`http://localhost:4200`**

El sistema te redirigirá automáticamente a Keycloak para autenticarte.

---

## 8. Usuarios y Credenciales de prueba

| Rol en el sistema | Usuario (Username) | Contraseña | ¿Qué puede hacer? |
|---|---|---|---|
| **ADMIN** | `admin` | `admin123` | Gestión completa: catálogo de empresas, convocatorias, asignación de docentes, expedientes y reportes. |
| **DOCENTE** | `docente1` | `docente123` | Panel docente: Mis Practicantes asignados, Aprobación de asistencias y justificaciones, Evaluaciones y Actas PDF. |
| **ESTUDIANTE** | `EST-001` | `estudiante123` | Portal estudiante: Registrar asistencia con geolocalización y foto, Justificaciones, Ver expediente y Carta de presentación. |
| **ESTUDIANTE** | `estudiante` | `estudiante123` | Cuenta secundaria de estudiante para pruebas. |

- Consola de administración de Keycloak: `http://localhost:38080` (Usuario: `admin` / Contraseña: `admin123`).

---

## 9. Detener el sistema

Cuando termines tu sesión de trabajo:

1. Presiona `Ctrl + C` en la terminal del Frontend.
2. Presiona `Ctrl + C` en la terminal del Backend.
3. Para apagar los contenedores de Docker (conservando todos los datos):
   ```bash
   cd lp2/bomerp-backend
   docker compose -f compose-dev.yml down
   ```

*(Opcional)* Si alguna vez deseas **reiniciar todo desde cero y borrar la base de datos**, ejecuta:
```bash
docker compose -f compose-dev.yml down -v
```
*(Luego vuelve a seguir los pasos desde el 4 en adelante).*

---

## 10. Preguntas frecuentes y Solución de problemas

- **Error al clonar o hacer push por permisos:**
  Asegúrate de haber configurado tu cuenta de GitHub autorizada o generado un Personal Access Token.
- **Error "Port 8080 / 4200 / 1522 is already in use":**
  Verifica que no tengas otra instancia de Tomcat, Node u Oracle abierta en segundo plano.
- **Error de CORS o redirección continua en el login:**
  Ingresa siempre utilizando `http://localhost:4200`. No utilices `http://127.0.0.1:4200` porque Keycloak está registrado para el hostname `localhost`.
- **Keycloak no importó los usuarios ni el realm `bomerp`:**
  Ejecuta:
  ```bash
  cd lp2/bomerp-backend
  docker compose -f compose-dev.yml down -v
  docker compose -f compose-dev.yml up -d
  ```
  Y vuelve a ejecutar los scripts de base de datos del paso 5.
