package pe.edu.upeu.bomerp.asistencia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bomerp.asistencia.service.AsistenciaService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AsistenciaPermisosTest {
    @Autowired MockMvc mvc;
    @MockitoBean AsistenciaService service;

    @Test void estudianteSoloRegistraSuIdentidadDelToken() throws Exception {
        var foto = new MockMultipartFile("foto", "foto.jpg", "image/jpeg", new byte[]{1, 2, 3});
        mvc.perform(multipart("/api/v1/asistencias/mi").file(foto)
                .param("codigo", "otro").param("estudiante", "Otra persona")
                .with(jwt().jwt(token -> token.claim("preferred_username", "202410251").claim("name", "Valeria Quispe"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ESTUDIANTE"))))
                .andExpect(status().isCreated());
        verify(service).registrar(eq("202410251"), eq("Valeria Quispe"), eq("PRESENTE"), any());
    }

    @Test void estudianteNoPuedeVerHistorialNiOtrosModulos() throws Exception {
        var estudiante = jwt().authorities(new SimpleGrantedAuthority("ROLE_ESTUDIANTE"));
        mvc.perform(get("/api/v1/asistencias").with(estudiante)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/asistencias/1/foto").with(estudiante)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/seguimientos").with(estudiante)).andExpect(status().isForbidden());
        mvc.perform(multipart("/api/v1/asistencias").file(new MockMultipartFile("foto", new byte[]{1})).with(estudiante)).andExpect(status().isForbidden());
    }

    @Test void administradorPuedeVerHistorial() throws Exception {
        mvc.perform(get("/api/v1/asistencias").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }

    @Test void registroPropioRequiereAutenticacion() throws Exception {
        mvc.perform(multipart("/api/v1/asistencias/mi").file(new MockMultipartFile("foto", new byte[]{1})))
                .andExpect(status().isUnauthorized());
    }
}
