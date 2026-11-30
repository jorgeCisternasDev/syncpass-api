package cl.duoc.syncpass.sync.dto;

/** Ocupación puntual de un evento para el escáner. */
public record OcupacionDto(
        Long eventoId,
        Integer cuposMax,
        long ocupados,
        long disponibles
) {
}
