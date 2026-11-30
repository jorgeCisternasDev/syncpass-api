package cl.duoc.syncpass.participantes.controller;

import cl.duoc.syncpass.participantes.dto.ParticipanteRequest;
import cl.duoc.syncpass.participantes.dto.ParticipanteResponse;
import cl.duoc.syncpass.participantes.dto.ParticipacionDto;
import cl.duoc.syncpass.participantes.service.ParticipacionService;
import cl.duoc.syncpass.participantes.service.ParticipanteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * {@code POST /api/participantes} (H3-DISENO 2.2).
 * El acceso lo exige {@link cl.duoc.syncpass.config.SecurityConfig}: Bearer con rol
 * Coordinador, Monitor o Asistente.
 */
@RestController
@RequestMapping("/api/participantes")
@RequiredArgsConstructor
public class ParticipanteController {

    private final ParticipanteService participanteService;
    private final ParticipacionService participacionService;

    @GetMapping("/mis-participaciones")
    public List<ParticipacionDto> misParticipaciones(@AuthenticationPrincipal Jwt jwt) {
        return participacionService.misParticipaciones(jwt.getSubject());
    }

    @PostMapping
    public ParticipanteResponse registrar(@Valid @RequestBody ParticipanteRequest request) {
        return participanteService.registrar(request);
    }
}
