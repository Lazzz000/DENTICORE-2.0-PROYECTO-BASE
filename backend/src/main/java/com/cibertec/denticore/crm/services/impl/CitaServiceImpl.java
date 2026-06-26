package com.cibertec.denticore.crm.services.impl;

import com.cibertec.denticore.catalogo.entities.OdontologoEspecialidad;
import com.cibertec.denticore.catalogo.repositories.OdontologoEspecialidadRepository;
import com.cibertec.denticore.config.RabbitMQConfig;
import com.cibertec.denticore.crm.dto.event.CitaCreadaEvent;
import com.cibertec.denticore.crm.dto.request.AgendarCitaRequestDTO;
import com.cibertec.denticore.crm.dto.response.HorarioResponseDTO;
import com.cibertec.denticore.crm.entities.Cita;
import com.cibertec.denticore.crm.repositories.CitaRepository;
import com.cibertec.denticore.crm.services.CitaService;
import com.cibertec.denticore.security.entities.Odontologo;
import com.cibertec.denticore.security.entities.Paciente;
import com.cibertec.denticore.security.repositories.OdontologoRepository;
import com.cibertec.denticore.security.repositories.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;
    private final OdontologoRepository odontologoRepository;
    private final PacienteRepository pacienteRepository;
    private final OdontologoEspecialidadRepository odontologoEspecialidadRepository;
    private final RabbitTemplate rabbitTemplate;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final LocalTime HORA_INICIO = LocalTime.of(9, 0);
    private static final LocalTime HORA_FIN = LocalTime.of(17, 0);

    @Override
    @Transactional(readOnly = true)
    public List<HorarioResponseDTO> obtenerDisponibilidad(String fecha) {
        LocalDate fechaSolicitada = LocalDate.parse(fecha);
        LocalDateTime inicioDia = fechaSolicitada.atStartOfDay();
        LocalDateTime finDia = fechaSolicitada.atTime(LocalTime.MAX);

        List<Cita> citasDelDia = citaRepository.findAll().stream()
                .filter(c -> !c.getFechaHora().isBefore(inicioDia) && !c.getFechaHora().isAfter(finDia))
                .toList();

        Set<String> citasOcupadas = citasDelDia.stream()
                .map(c -> claveCita(c.getOdontologo().getIdUsuario(), c.getFechaHora()))
                .collect(Collectors.toSet());

        List<Odontologo> odontologosActivos = odontologoRepository.findAll().stream()
                .filter(o -> Boolean.TRUE.equals(o.getActivo()))
                .toList();

        List<OdontologoEspecialidad> relacionesEspecialidad = odontologoEspecialidadRepository.findAll();
        Map<Integer, String> especialidadesPorOdontologo = odontologosActivos.stream()
                .collect(Collectors.toMap(
                        Odontologo::getIdUsuario,
                        o -> relacionesEspecialidad.stream()
                                .filter(re -> re.getOdontologo().getIdUsuario().equals(o.getIdUsuario()))
                                .map(re -> re.getEspecialidad().getNombre())
                                .findFirst()
                                .orElse("General")
                ));

        List<HorarioResponseDTO> horarios = new ArrayList<>();
        int idGenerado = 1;

        for (Odontologo odontologo : odontologosActivos) {
            LocalTime horaActual = HORA_INICIO;
            while (!horaActual.isAfter(HORA_FIN)) {
                LocalDateTime fechaHoraSlot = fechaSolicitada.atTime(horaActual);
                boolean disponible = !citasOcupadas.contains(claveCita(odontologo.getIdUsuario(), fechaHoraSlot));

                HorarioResponseDTO dto = new HorarioResponseDTO();
                dto.setId(idGenerado++);
                dto.setFechaHora(fechaHoraSlot.format(ISO_FORMATTER));
                dto.setIdOdontologo(odontologo.getIdUsuario());
                dto.setNombreOdontologo(obtenerNombreCompleto(odontologo));
                dto.setEspecialidad(especialidadesPorOdontologo.getOrDefault(odontologo.getIdUsuario(), "General"));
                dto.setDisponible(disponible);

                horarios.add(dto);
                horaActual = horaActual.plusHours(1);
            }
        }

        return horarios;
    }

    @Override
    @Transactional
    public void agendarCita(AgendarCitaRequestDTO request) {
        LocalDateTime fechaHora = LocalDateTime.parse(request.getFechaHora(), ISO_FORMATTER);

        Odontologo odontologo = odontologoRepository.findById(request.getIdOdontologo())
                .orElseThrow(() -> new IllegalArgumentException("Odontólogo no encontrado"));

        Paciente paciente = pacienteRepository.findById(request.getIdPaciente())
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        boolean existeCita = citaRepository.findAll().stream()
                .anyMatch(c -> c.getOdontologo().getIdUsuario().equals(odontologo.getIdUsuario())
                        && c.getFechaHora().equals(fechaHora));

        if (existeCita) {
            throw new IllegalStateException("El odontólogo ya tiene una cita agendada en esa fecha y hora");
        }

        Cita cita = new Cita();
        cita.setPaciente(paciente);
        cita.setOdontologo(odontologo);
        cita.setFechaHora(fechaHora);
        cita.setEstado("Pendiente");
        cita.setCanalOrigen("APP_MOVIL");
        cita.setMontoAdelanto(BigDecimal.ZERO);

        Cita citaGuardada = citaRepository.save(cita);

        CitaCreadaEvent evento = new CitaCreadaEvent();
        evento.setIdCita(citaGuardada.getId());
        evento.setIdPaciente(paciente.getIdUsuario());
        evento.setFechaHora(citaGuardada.getFechaHora().format(ISO_FORMATTER));
        evento.setNombreOdontologo(obtenerNombreCompleto(odontologo));

        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_DENTICORE, RabbitMQConfig.ROUTING_KEY_CITA_CREADA, evento);
    }

    private String claveCita(Integer idOdontologo, LocalDateTime fechaHora) {
        return idOdontologo + "#" + fechaHora;
    }

    private String obtenerNombreCompleto(Odontologo odontologo) {
        if (odontologo.getUsuario() == null) {
            return "Odontólogo " + odontologo.getIdUsuario();
        }
        return odontologo.getUsuario().getNombres() + " " + odontologo.getUsuario().getApellidos();
    }
}
