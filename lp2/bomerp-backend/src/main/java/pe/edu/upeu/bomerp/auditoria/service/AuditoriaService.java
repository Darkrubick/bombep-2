package pe.edu.upeu.bomerp.auditoria.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bomerp.auditoria.entity.Auditoria;
import pe.edu.upeu.bomerp.auditoria.repository.AuditoriaRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@org.springframework.modulith.NamedInterface
public class AuditoriaService {

    public record Response(Long id, String actor, LocalDateTime fechaHora, String accion, String entidad,
                           Long entidadId, String detalleCambio) {}

    private final AuditoriaRepository repository;

    @Transactional
    public void registrar(String actor, String accion, String entidad, Long entidadId, String detalle) {
        Auditoria a = new Auditoria();
        a.setActor(actor);
        a.setFechaHora(LocalDateTime.now());
        a.setAccion(accion);
        a.setEntidad(entidad);
        a.setEntidadId(entidadId);
        a.setDetalleCambio(detalle);
        repository.save(a);
    }

    @Transactional(readOnly = true)
    public Page<Response> listar(Pageable pageable) {
        return repository.findAllByOrderByFechaHoraDesc(pageable)
                .map(a -> new Response(a.getId(), a.getActor(), a.getFechaHora(), a.getAccion(),
                        a.getEntidad(), a.getEntidadId(), a.getDetalleCambio()));
    }
}