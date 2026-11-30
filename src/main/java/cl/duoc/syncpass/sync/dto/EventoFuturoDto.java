package cl.duoc.syncpass.sync.dto;

/**
 * Evento futuro con su ocupación actual, para el home del Asistente y el aviso
 * de cupo lleno antes de escanear.
 */
public record EventoFuturoDto(
        Long eventoId,
        Long proyectoId,
        String proyectoNombre,
        String nombre,
        Long fechaHora,
        Long fechaTermino,
        Integer cuposMax,
        long ocupados,
        long disponibles,
        String recinto,
        Double latitud,
        Double longitud,
        Integer radioMetros
) {
}
