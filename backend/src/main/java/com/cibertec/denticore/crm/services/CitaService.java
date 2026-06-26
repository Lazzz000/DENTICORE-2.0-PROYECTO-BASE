package com.cibertec.denticore.crm.services;

import com.cibertec.denticore.crm.dto.request.AgendarCitaRequestDTO;
import com.cibertec.denticore.crm.dto.response.HorarioResponseDTO;

import java.util.List;

public interface CitaService {

    List<HorarioResponseDTO> obtenerDisponibilidad(String fecha);

    void agendarCita(AgendarCitaRequestDTO request);
}
