package pe.edu.upeu.bomerp.asistencia;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.bomerp.asistencia.service.AsistenciaService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AsistenciaServiceTest {
    @Autowired AsistenciaService service;
    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;

    @Test
    void registraYRecuperaFotoEnOracle() throws Exception {
        byte[] imagen = {(byte) 0xff, (byte) 0xd8, (byte) 0xff, 1, 2, 3};
        String codigo = UUID.randomUUID().toString().substring(0, 20);
        int carreraId = jdbc.queryForObject("SELECT COALESCE(MAX(ID),0)+1 FROM BOM_CATALOGO.CARRERAS", Integer.class);
        jdbc.update("INSERT INTO BOM_CATALOGO.CARRERAS (ID, NOMBRE, CODIGO, ESTADO) VALUES (?, 'Carrera Test', ?, 'ACTIVO')",
                carreraId, "CT-" + codigo.substring(0, 5));
        jdbc.update("INSERT INTO BOM_CATALOGO.ESTUDIANTES (CODIGO, NOMBRE, CARRERA_ID, ESTADO) VALUES (?, 'Estudiante de prueba', ?, 'ACTIVO')",
                codigo, carreraId);
        Long estudianteId = jdbc.queryForObject("SELECT ID FROM BOM_CATALOGO.ESTUDIANTES WHERE CODIGO = ?", Long.class, codigo);
        jdbc.update("INSERT INTO BOM_CATALOGO.PRACTICAS (ESTUDIANTE_ID, CARRERA_ID, FECHA_INICIO, ESTADO) VALUES (?, ?, SYSDATE, 'EN_CURSO')",
                estudianteId, carreraId);
        service.registrar(codigo, "Estudiante de prueba", "PRESENTE", new MockMultipartFile("foto", "foto.jpg", "image/jpeg", imagen));
        var registro = service.listar().stream().filter(r -> r.codigo().equals(codigo)).findFirst().orElseThrow();
        assertEquals("PRESENTE", registro.estado());
        assertArrayEquals(imagen, service.foto(registro.id()).datos());
        assertEquals("image/jpeg", service.foto(registro.id()).tipo());
    }

    @Test
    void rechazaFotoQueNoEsImagen() {
        var foto = new MockMultipartFile("foto", "foto.jpg", "image/jpeg", new byte[]{1, 2, 3});
        assertThrows(ResponseStatusException.class, () -> service.registrar("123", "Estudiante", "PRESENTE", foto));
    }
}
