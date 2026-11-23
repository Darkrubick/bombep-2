# ADR-006: Asistencias con fotografía

Se registra código y nombre del estudiante, estado (presente, tardanza o ausente), fecha del servidor y fotografía obligatoria. La fotografía de una ausencia la aporta quien registra. No existe todavía un catálogo de estudiantes.

Los datos y la fotografía JPEG o PNG se guardan juntos en Oracle, en BOM_CATALOGO.ASISTENCIAS, para que el registro y su evidencia se confirmen en una sola transacción. La tabla se instala mediante el script SQL del backend. La API requiere autenticación y limita el tamaño de la imagen. La interfaz solicita la cámara mediante un selector de archivos móvil; el navegador decide si también permite seleccionar una imagen existente.
