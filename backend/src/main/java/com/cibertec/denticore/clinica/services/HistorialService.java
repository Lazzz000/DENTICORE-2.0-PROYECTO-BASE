package com.cibertec.denticore.clinica.services;

import com.cibertec.denticore.clinica.dto.response.HistorialResponseDTO;

public interface HistorialService {

    HistorialResponseDTO obtenerHistorialPorPaciente(Integer idPaciente);
}
