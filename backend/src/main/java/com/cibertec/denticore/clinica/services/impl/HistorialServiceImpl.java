package com.cibertec.denticore.clinica.services.impl;

import com.cibertec.denticore.clinica.dto.response.AtencionDTO;
import com.cibertec.denticore.clinica.dto.response.DetalleOdontogramaDTO;
import com.cibertec.denticore.clinica.dto.response.HistorialResponseDTO;
import com.cibertec.denticore.clinica.dto.response.OdontogramaDTO;
import com.cibertec.denticore.clinica.entities.AtencionClinica;
import com.cibertec.denticore.clinica.entities.DetalleOdontograma;
import com.cibertec.denticore.clinica.entities.HistoriaClinica;
import com.cibertec.denticore.clinica.entities.Odontograma;
import com.cibertec.denticore.clinica.repositories.AtencionClinicaRepository;
import com.cibertec.denticore.clinica.repositories.HistoriaClinicaRepository;
import com.cibertec.denticore.clinica.repositories.OdontogramaRepository;
import com.cibertec.denticore.clinica.services.HistorialService;
import com.cibertec.denticore.security.entities.Paciente;
import com.cibertec.denticore.security.entities.Usuario;
import com.cibertec.denticore.security.repositories.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HistorialServiceImpl implements HistorialService {

    private final PacienteRepository pacienteRepository;
    private final HistoriaClinicaRepository historiaClinicaRepository;
    private final AtencionClinicaRepository atencionClinicaRepository;
    private final OdontogramaRepository odontogramaRepository;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    @Transactional(readOnly = true)
    public HistorialResponseDTO obtenerHistorialPorPaciente(Integer idPaciente) {
        Paciente paciente = pacienteRepository.findById(idPaciente)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        Usuario usuario = paciente.getUsuario();
        if (usuario == null) {
            throw new IllegalStateException("El paciente no tiene un usuario asociado");
        }

        HistorialResponseDTO response = new HistorialResponseDTO();
        response.setIdPaciente(paciente.getIdUsuario());
        response.setNombres(usuario.getNombres());
        response.setApellidos(usuario.getApellidos());

        Optional<HistoriaClinica> historiaOpt = historiaClinicaRepository.findByPacienteIdUsuario(idPaciente);
        if (historiaOpt.isEmpty()) {
            response.setCodigoHistorial(null);
            response.setAtenciones(Collections.emptyList());
            return response;
        }

        HistoriaClinica historia = historiaOpt.get();
        response.setCodigoHistorial(historia.getCodigoHistorial());

        List<AtencionClinica> atenciones = atencionClinicaRepository.findByHistoriaClinicaId(historia.getId());
        response.setAtenciones(mapearAtenciones(atenciones));

        return response;
    }

    private List<AtencionDTO> mapearAtenciones(List<AtencionClinica> atenciones) {
        if (atenciones == null || atenciones.isEmpty()) {
            return Collections.emptyList();
        }

        List<AtencionDTO> resultado = new ArrayList<>();
        for (AtencionClinica atencion : atenciones) {
            AtencionDTO dto = new AtencionDTO();
            dto.setId(atencion.getId());
            dto.setFechaAtencion(formatearFecha(atencion.getFechaAtencion()));
            dto.setMotivoConsulta(atencion.getMotivoConsulta());
            dto.setNotasClinicas(atencion.getNotasClinicas());

            Optional<Odontograma> odontogramaOpt = odontogramaRepository.findByAtencionClinicaId(atencion.getId());
            dto.setOdontograma(odontogramaOpt.map(this::mapearOdontograma).orElse(null));

            resultado.add(dto);
        }
        return resultado;
    }

    private OdontogramaDTO mapearOdontograma(Odontograma odontograma) {
        OdontogramaDTO dto = new OdontogramaDTO();
        dto.setId(odontograma.getId());
        dto.setTipo(odontograma.getTipo());
        dto.setDetalles(mapearDetalles(odontograma.getDetalles()));
        return dto;
    }

    private List<DetalleOdontogramaDTO> mapearDetalles(List<DetalleOdontograma> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return Collections.emptyList();
        }

        List<DetalleOdontogramaDTO> resultado = new ArrayList<>();
        for (DetalleOdontograma detalle : detalles) {
            DetalleOdontogramaDTO dto = new DetalleOdontogramaDTO();
            dto.setNumeroPieza(detalle.getNumeroPieza());
            dto.setDiagnostico(detalle.getDiagnostico());
            dto.setEstadoTratamiento(detalle.getEstadoTratamiento());
            resultado.add(dto);
        }
        return resultado;
    }

    private String formatearFecha(LocalDateTime fecha) {
        if (fecha == null) {
            return null;
        }
        return fecha.format(ISO_FORMATTER);
    }
}
