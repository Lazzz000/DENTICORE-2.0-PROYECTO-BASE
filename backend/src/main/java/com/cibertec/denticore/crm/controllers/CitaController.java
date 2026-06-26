package com.cibertec.denticore.crm.controllers;

import com.cibertec.denticore.crm.dto.request.AgendarCitaRequestDTO;
import com.cibertec.denticore.crm.dto.response.HorarioResponseDTO;
import com.cibertec.denticore.crm.services.CitaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    @GetMapping("/disponibilidad")
    public ResponseEntity<List<HorarioResponseDTO>> obtenerDisponibilidad(@RequestParam String fecha) {
        return ResponseEntity.ok(citaService.obtenerDisponibilidad(fecha));
    }

    @PostMapping
    public ResponseEntity<Void> agendarCita(@RequestBody @Valid AgendarCitaRequestDTO request) {
        citaService.agendarCita(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Void> manejarConflicto(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}
