package pe.edu.upeu.bomerp.e2e;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bomerp.asistencia.service.AsistenciaService;
import pe.edu.upeu.bomerp.auditoria.service.AuditoriaService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class FlujoAsistenciaE2ETest {

    @Autowired AsistenciaService asistenciaService;
    @Autowired AuditoriaService auditoriaService;
    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;

    @Test
    void flujoCreacionYAprobacionConAuditoria() throws Exception {
        String codigo = "E2E-" + java.util.UUID.randomUUID().toString().substring(0, 8);
        int carreraId = jdbc.queryForObject("SELECT COALESCE(MAX(ID),0)+1 FROM BOM_CATALOGO.CARRERAS", Integer.class);
        jdbc.update("INSERT INTO BOM_CATALOGO.CARRERAS (ID, NOMBRE, CODIGO, ESTADO) VALUES (?, 'Carrera E2E', ?, 'ACTIVO')",
                carreraId, "CE-" + codigo);
        jdbc.update("INSERT INTO BOM_CATALOGO.ESTUDIANTES (CODIGO, NOMBRE, CARRERA_ID, ESTADO) VALUES (?, 'Estudiante E2E', ?, 'ACTIVO')",
                codigo, carreraId);
        Long estudianteId = jdbc.queryForObject("SELECT ID FROM BOM_CATALOGO.ESTUDIANTES WHERE CODIGO = ?", Long.class, codigo);
        jdbc.update("INSERT INTO BOM_CATALOGO.PRACTICAS (ESTUDIANTE_ID, CARRERA_ID, FECHA_INICIO, ESTADO) VALUES (?, ?, SYSDATE, 'EN_CURSO')",
                estudianteId, carreraId);

        byte[] imagen = {(byte) 0xff, (byte) 0xd8, (byte) 0xff, 1, 2, 3};
        asistenciaService.registrar(codigo, "Estudiante E2E", "PRESENTE", new MockMultipartFile("foto", "foto.jpg", "image/jpeg", imagen));
        var registro = asistenciaService.listar().stream().filter(r -> r.codigo().equals(codigo)).findFirst().orElseThrow();

        asistenciaService.revisar(registro.id(), "APROBADA", "admin-e2e");

        var actualizado = asistenciaService.listar().stream().filter(r -> r.id() == registro.id()).findFirst().orElseThrow();
        assertEquals("APROBADA", actualizado.estadoAprobacion());

        long auditorias = auditoriaService.listar(org.springframework.data.domain.PageRequest.of(0, 50))
                .getContent().stream().filter(a -> "ASISTENCIA".equals(a.entidad()) && registro.id() == a.entidadId()).count();
        assertTrue(auditorias >= 1);
    }
}