package com.fisioterapia.repository;

import com.fisioterapia.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    
    // Buscar pacientes por nombre (ignorando mayúsculas/minúsculas)
    List<Paciente> findByNombreContainingIgnoreCase(String nombre);
    
    // Buscar paciente por DNI
    Optional<Paciente> findByDni(String dni);
    
    // Verificar si existe un paciente con el DNI
    boolean existsByDni(String dni);
    
    // Buscar pacientes por DNI (parcial)
    List<Paciente> findByDniContaining(String dni);
}