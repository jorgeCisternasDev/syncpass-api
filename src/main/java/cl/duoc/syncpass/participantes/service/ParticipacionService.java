package cl.duoc.syncpass.participantes.service;

import cl.duoc.syncpass.participantes.dto.ParticipacionDto;
import cl.duoc.syncpass.sync.model.Asistencia;
import cl.duoc.syncpass.sync.model.Evento;
import cl.duoc.syncpass.sync.repository.AsistenciaRepository;
import cl.duoc.syncpass.sync.repository.EventoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/** Historial de participaciones del Asistente autenticado. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ParticipacionService {

    private final AsistenciaRepository asistenciaRepository;
    private final EventoRepository eventoRepository;

    public List<ParticipacionDto> misParticipaciones(String usuarioUuid) {
        if (usuarioUuid == null || usuarioUuid.isBlank()) {
            return List.of();
        }
        return asistenciaRepository.findByUsuarioUuidOrderByTimestampDesc(usuarioUuid)
                .stream()
                .map(this::toDto)
                .filter(Objects::nonNull)
                .toList();
    }

    private ParticipacionDto toDto(Asistencia asistencia) {
        Evento evento = eventoRepository.findById(asistencia.getId().getEventoId()).orElse(null);
        if (evento == null) {
            return null;
        }
        return new ParticipacionDto(
                evento.getId(),
                evento.getNombre(),
                evento.getProyecto().getTitulo(),
                evento.getFechaHora(),
                evento.getRecinto(),
                asistencia.getEstado().name(),
                asistencia.getTimestamp()
        );
    }
}
