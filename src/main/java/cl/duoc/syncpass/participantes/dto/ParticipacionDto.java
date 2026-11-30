package cl.duoc.syncpass.participantes.dto;

/** Una asistencia del Asistente autenticado, para su home. */
public record ParticipacionDto(
        Long eventoId,
        String eventoNombre,
        String proyectoNombre,
        Long fechaHora,
        String recinto,
        String estado,
        Long timestamp
) {
}
