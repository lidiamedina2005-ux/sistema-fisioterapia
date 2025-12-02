package com.fisioterapia.repository;

import com.fisioterapia.model.Asistencia;
import com.fisioterapia.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
    
    // Buscar asistencias por paciente
    List<Asistencia> findByPacienteId(Long pacienteId);
    
    // Buscar asistencias por fecha
    List<Asistencia> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);
    
    // Buscar asistencias de hoy
    @Query("SELECT a FROM Asistencia a WHERE DATE(a.fechaHora) = CURRENT_DATE")
    List<Asistencia> findAsistenciasDeHoy();
    
    // Buscar asistencias confirmadas
    List<Asistencia> findByAsistioTrue();
    
    // Buscar inasistencias
    List<Asistencia> findByAsistioFalse();
    
    // MÉTODOS NUEVOS PARA ESTADÍSTICAS ↓
    
    // Contar total de asistencias
    long count();
    
    // Contar asistencias confirmadas
    long countByAsistioTrue();
    
    // Contar inasistencias
    long countByAsistioFalse();
    
    // Contar asistencias con observaciones
    @Query("SELECT COUNT(a) FROM Asistencia a WHERE a.observaciones IS NOT NULL AND a.observaciones <> ''")
    long countByObservacionesIsNotNull();
    
    // Contar asistencias por paciente
    long countByPaciente(Paciente paciente);
    
    // Contar asistencias confirmadas por paciente
    long countByPacienteAndAsistioTrue(Paciente paciente);
}