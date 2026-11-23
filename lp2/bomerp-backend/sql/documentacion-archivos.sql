-- Para instalaciones que ya ejecutaron seguimiento-documentacion.sql.
ALTER TABLE BOM_CATALOGO.TIPOS_DOCUMENTO ADD (ARCHIVO_NOMBRE VARCHAR2(255 CHAR), ARCHIVO BLOB);
