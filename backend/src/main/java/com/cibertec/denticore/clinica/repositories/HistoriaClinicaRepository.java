package com.cibertec.denticore.clinica.repositories;

import com.cibertec.denticore.clinica.entities.HistoriaClinica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HistoriaClinicaRepository extends JpaRepository<HistoriaClinica, Integer> {

    Optional<HistoriaClinica> findByPacienteIdUsuario(Integer idPaciente);
}