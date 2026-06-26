package com.cibertec.denticore.clinica.controllers;

import com.cibertec.denticore.clinica.dto.response.HistorialResponseDTO;
import com.cibertec.denticore.clinica.services.HistorialService;
import com.cibertec.denticore.security.entities.Usuario;
import com.cibertec.denticore.security.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/historial")
@RequiredArgsConstructor
public class HistorialController {

    private final HistorialService historialService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping("/paciente")
    public ResponseEntity<HistorialResponseDTO> obtenerHistorialPaciente() {
        String dni = SecurityContextHolder.getContext().getAuthentication().getName();

        Usuario usuario = usuarioRepository.findByDni(dni)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con DNI: " + dni));

        HistorialResponseDTO historial = historialService.obtenerHistorialPorPaciente(usuario.getId());
        return ResponseEntity.ok(historial);
    }
}
