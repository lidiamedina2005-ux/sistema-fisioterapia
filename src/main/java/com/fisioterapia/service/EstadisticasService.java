package com.fisioterapia.service;

import com.fisioterapia.model.Asistencia;
import com.fisioterapia.model.Paciente;
import com.fisioterapia.repository.AsistenciaRepository;
import com.fisioterapia.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstadisticasService {
    
    @Autowired
    private AsistenciaRepository asistenciaRepository;
    
    @Autowired
    private PacienteRepository pacienteRepository;
    
    /**
     * Obtiene estadísticas generales del sistema
     */
    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> estadisticas = new HashMap<>();
        
        try {
            long totalAsistencias = asistenciaRepository.count();
            long asistenciasConfirmadas = asistenciaRepository.countByAsistioTrue();
            long inasistencias = asistenciaRepository.countByAsistioFalse();
            long conObservaciones = asistenciaRepository.countByObservacionesIsNotNull();
            
            double porcentajeAsistencia = totalAsistencias > 0 ? 
                (double) asistenciasConfirmadas / totalAsistencias * 100 : 0;
            
            estadisticas.put("totalAsistencias", totalAsistencias);
            estadisticas.put("asistenciasConfirmadas", asistenciasConfirmadas);
            estadisticas.put("inasistencias", inasistencias);
            estadisticas.put("conObservaciones", conObservaciones);
            estadisticas.put("porcentajeAsistencia", Math.round(porcentajeAsistencia));
            
        } catch (Exception e) {
            // En caso de error, retornar valores por defecto
            estadisticas.put("totalAsistencias", 0);
            estadisticas.put("asistenciasConfirmadas", 0);
            estadisticas.put("inasistencias", 0);
            estadisticas.put("conObservaciones", 0);
            estadisticas.put("porcentajeAsistencia", 0);
        }
        
        return estadisticas;
    }
    
    /**
     * Obtiene un resumen de asistencia por cada paciente
     */
    public List<Map<String, Object>> obtenerResumenPorPaciente() {
        List<Map<String, Object>> resumen = new ArrayList<>();
        
        try {
            List<Paciente> pacientes = pacienteRepository.findAll();
            
            for (Paciente paciente : pacientes) {
                Map<String, Object> datosPaciente = new HashMap<>();
                
                long totalAsistenciasPaciente = asistenciaRepository.countByPaciente(paciente);
                long asistenciasConfirmadasPaciente = asistenciaRepository.countByPacienteAndAsistioTrue(paciente);
                
                double porcentaje = totalAsistenciasPaciente > 0 ? 
                    (double) asistenciasConfirmadasPaciente / totalAsistenciasPaciente * 100 : 0;
                
                datosPaciente.put("pacienteId", paciente.getId());
                datosPaciente.put("pacienteNombre", paciente.getNombre() + " " + paciente.getApellido());
                datosPaciente.put("totalAsistencias", totalAsistenciasPaciente);
                datosPaciente.put("asistenciasConfirmadas", asistenciasConfirmadasPaciente);
                datosPaciente.put("porcentajeAsistencia", Math.round(porcentaje));
                
                resumen.add(datosPaciente);
            }
            
        } catch (Exception e) {
            // Retornar lista vacía en caso de error
            System.err.println("Error al obtener resumen por paciente: " + e.getMessage());
        }
        
        return resumen;
    }
    
    /**
     * Obtiene estadísticas por rango de fechas
     */
    public Map<String, Object> obtenerEstadisticasPorFecha() {
        Map<String, Object> estadisticas = new HashMap<>();
        // Implementación para filtros por fecha
        // Puedes expandir esta funcionalidad según necesites
        
        estadisticas.put("mensaje", "Funcionalidad de filtro por fecha en desarrollo");
        return estadisticas;
    }
}