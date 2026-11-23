# Cómo ejecutar BomERP en cualquier PC

Guía de arranque completo: base de datos Oracle, Keycloak, backend Spring Boot y
frontend Angular.

> Cada bloque de comandos asume que abres una terminal nueva en la raíz del
> repositorio (`bomerp/`). Si ya cambiaste de carpeta, vuelve a la raíz antes
> de continuar.

---

## 1. Requisitos

| Herramienta | Versión | Verificar con |
|---|---|---|
| Git | cualquiera reciente | `git --version` |
| Docker Desktop | con Docker Compose v2 | `docker --version` y `docker compose version` |
| Java JDK | **21** | `java -version` |
| Node.js | **22 LTS** (o 20.19+) | `node -v` |
| npm | incluido con Node | `npm -v` |

En Windows, Docker Desktop debe estar iniciado y con WSL2 habilitado.

---

## 2. Puertos que usa el proyecto

| Servicio | URL / puerto |
|---|---|
| Frontend Angular | http://localhost:4200 |
| Backend Spring Boot | http://localhost:8080 |
| Keycloak | http://localhost:38080 |
| Oracle | localhost:1522 |
| PostgreSQL seguridad | localhost:5431 |
| PostgreSQL Keycloak | localhost:35432 |
| Oracle EM Express (opcional) | http://localhost:5500 |

Verifica que estén libres antes de empezar.

---

## 3. Clonar el repositorio

```bash
git clone https://github.com/262ciclo4/bomerp.git
cd bomerp
```

---

## 4. Levantar la infraestructura con Docker

```bash
cd lp2/bomerp-backend
docker compose -f compose-dev.yml up -d
```

Esto levanta:

- `bomerp-oracle` → Oracle Free 23 (puerto 1522)
- `bomerp-keycloak` → Keycloak 26.8 (puerto 38080, importa el realm `bomerp`)
- `bomerp-keycloak-db` → PostgreSQL de Keycloak
- `bomerp-seguridad-db` → PostgreSQL de seguridad

La primera vez descarga imágenes y Oracle puede tardar 1–2 minutos en quedar
listo. Verifica el estado:

```bash
docker compose -f compose-dev.yml ps
```

Espera a que `bomerp-oracle` aparezca como `healthy`. También puedes revisar:

```bash
docker inspect --format="{{.State.Health.Status}}" bomerp-oracle
```

---

## 5. Inicializar la base de datos Oracle (solo la primera vez)

Ejecuta los scripts **en este orden** con `sqlplus` dentro del contenedor.
Esto crea los esquemas, tablas, permisos y datos de prueba.

### Windows (PowerShell)

```powershell
cd lp2\bomerp-backend

Get-Content sql\init.sql | docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba"

# Ajuste del esquema de asistencias al estado actual del backend
@"
ALTER TABLE BOM_CATALOGO.ASISTENCIAS MODIFY (FOTO BLOB NULL);
ALTER TABLE BOM_CATALOGO.ASISTENCIAS ADD (FOTO_NOMBRE VARCHAR2(80 CHAR));
EXIT;
"@ | docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba"

$scripts = @(
  'docentes.sql',
  'empresas-ampliar.sql',
  'asistencias-aprobacion.sql',
  'justificaciones.sql',
  'practicas-docente.sql',
  'keycloak-user-id.sql'
)
foreach ($s in $scripts) {
  Get-Content "sql\$s" | docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba"
}
```

### macOS / Linux (bash)

```bash
cd lp2/bomerp-backend

docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba" < sql/init.sql

docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba" <<'SQL'
ALTER TABLE BOM_CATALOGO.ASISTENCIAS MODIFY (FOTO BLOB NULL);
ALTER TABLE BOM_CATALOGO.ASISTENCIAS ADD (FOTO_NOMBRE VARCHAR2(80 CHAR));
EXIT;
SQL

for s in docentes.sql empresas-ampliar.sql asistencias-aprobacion.sql \
         justificaciones.sql practicas-docente.sql keycloak-user-id.sql; do
  docker exec -i bomerp-oracle sqlplus -s "sys/123456@localhost:1521/FREEPDB1 as sysdba" < "sql/$s"
done
```

> Si el volumen de Oracle ya existía de una ejecución anterior, **no repitas**
> estos scripts (fallarían por tablas/columnas duplicadas). Para empezar de cero
> usa el paso 9.

---

## 6. Ejecutar el backend

Abre una terminal nueva:

```bash
cd lp2/bomerp-backend

# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

La primera ejecución descarga Maven y las dependencias. Espera el mensaje
`Started BomerpBackendApplication`.

Comprueba que responde:

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

---

## 7. Ejecutar el frontend

Abre otra terminal nueva:

```bash
cd lp2/bomerp-frontend
npm install
npm start
```

Abre http://localhost:4200 en el navegador. Te redirigirá a Keycloak para
iniciar sesión.

---

## 8. Credenciales de prueba

| Rol | Usuario | Contraseña |
|---|---|---|
| ADMIN | `admin` | `admin123` |
| DOCENTE | `docente1` | `docente123` |
| ESTUDIANTE | `EST-001` | `estudiante123` |
| ESTUDIANTE | `estudiante` | `estudiante123` |

Keycloak Admin Console: http://localhost:38080 (`admin` / `admin123`).

Cada rol entra a su propio panel:

- **ADMIN** → panel completo de gestión.
- **DOCENTE** → `/docente`: Inicio, Asistencias, Aprobar, Reporte, Seguimiento y Documentación.
- **ESTUDIANTE** → `/estudiante`: Inicio, Registrar asistencia, Historial y Justificaciones.

---

## 9. Detener el proyecto

```bash
cd lp2/bomerp-backend
docker compose -f compose-dev.yml down
```

Los datos se conservan en los volúmenes de Docker.

Para borrar también la base de datos y empezar de cero:

```bash
docker compose -f compose-dev.yml down -v
```

Después vuelve a ejecutar desde el paso 4.

---

## 10. Solución de problemas

**Un puerto está ocupado**
Cambia el puerto en `compose-dev.yml` y actualiza `application-dev.yml` o
`src/app/core/auth/keycloak.ts` según corresponda.

**Oracle tarda o no arranca**
```bash
docker logs bomerp-oracle --tail 100
```

**Keycloak no importó el realm `bomerp`**
Recrea los volúmenes de Keycloak:
```bash
docker compose -f compose-dev.yml stop keycloak keycloak-db
docker compose -f compose-dev.yml rm -f keycloak keycloak-db
docker volume rm bomerp-backend-dev_keycloak-data bomerp-backend-dev_keycloak-db-data
docker compose -f compose-dev.yml up -d keycloak-db keycloak
```

**El backend falla al arrancar por tablas o columnas**
Revisa que ejecutaste todos los scripts del paso 5 en el orden indicado.

**El login redirige en bucle o da error de CORS**
Usa siempre `http://localhost:4200` (no `127.0.0.1` ni otra IP). El realm y el
backend están configurados para `localhost`.

**Quiero acceder desde otro dispositivo de la red**
Revisa la sección "Asistencias por Wi-Fi en DEV" de
`lp2/bomerp-backend/README.md`; requiere ajustar la IP en `application-dev.yml`,
Keycloak y el proxy móvil.

---

## Resumen rápido

```bash
# 1. Infraestructura (desde la raíz)
cd lp2/bomerp-backend
docker compose -f compose-dev.yml up -d

# 2. Base de datos (solo la primera vez; ver comandos del paso 5)

# 3. Backend (terminal 1, desde la raíz)
cd lp2/bomerp-backend
.\mvnw.cmd spring-boot:run        # Windows
./mvnw spring-boot:run            # macOS/Linux

# 4. Frontend (terminal 2, desde la raíz)
cd lp2/bomerp-frontend
npm install
npm start
```

Frontend: http://localhost:4200
