package com.fisioterapia.controller;

import com.fisioterapia.model.Asistencia;
import com.fisioterapia.model.Paciente;
import com.fisioterapia.repository.AsistenciaRepository;
import com.fisioterapia.repository.PacienteRepository;
import com.fisioterapia.service.EstadisticasService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/asistencias")
public class AsistenciaController {
    
    @Autowired
    private AsistenciaRepository asistenciaRepository;
    
    @Autowired
    private PacienteRepository pacienteRepository;
    
    @Autowired
    private EstadisticasService estadisticasService;
    
    // Página principal de asistencias
    @GetMapping
    public String listarAsistencias(Model model) {
        List<Asistencia> asistencias = asistenciaRepository.findAsistenciasDeHoy();
        List<Paciente> pacientes = pacienteRepository.findAll();
        
        model.addAttribute("asistencias", asistencias);
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("asistencia", new Asistencia());
        
        return "asistencias/lista";
    }
    
    // Registrar nueva asistencia
    @PostMapping("/registrar")
    public String registrarAsistencia(@RequestParam Long pacienteId,
                                    @RequestParam(defaultValue = "true") boolean asistio,
                                    @RequestParam(required = false) String observaciones) {
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));
        
        Asistencia asistencia = new Asistencia(paciente, asistio, observaciones);
        asistenciaRepository.save(asistencia);
        
        return "redirect:/asistencias?exito=true";
    }
    
    // Reporte de asistencias CON FILTROS
    @GetMapping("/reportes")
    public String mostrarReportes(
            @RequestParam(value = "filter", required = false) String filter, 
            Model model) {
        
        // Obtener todas las asistencias o filtrar
        List<Asistencia> asistencias;
        if ("asistio".equals(filter)) {
            asistencias = asistenciaRepository.findByAsistioTrue();
        } else if ("no-asistio".equals(filter)) {
            asistencias = asistenciaRepository.findByAsistioFalse();
        } else {
            asistencias = asistenciaRepository.findAll();
        }
        
        // Obtener estadísticas
        var estadisticas = estadisticasService.obtenerEstadisticas();
        
        // Obtener resumen por paciente
        var resumenPacientes = estadisticasService.obtenerResumenPorPaciente();
        
        // Calcular estadísticas básicas para compatibilidad
        long totalAsistencias = asistencias.size();
        long asistenciasConfirmadas = asistencias.stream()
                .filter(Asistencia::isAsistio)
                .count();
        long inasistencias = totalAsistencias - asistenciasConfirmadas;
        long conObservaciones = asistencias.stream()
                .filter(a -> a.getObservaciones() != null && !a.getObservaciones().isEmpty())
                .count();
        
        double tasaAsistencia = totalAsistencias > 0 ? 
                (asistenciasConfirmadas * 100.0) / totalAsistencias : 0;

        // Agregar todos los datos al modelo
        model.addAttribute("asistencias", asistencias);
        model.addAttribute("filter", filter);
        
        // Estadísticas del servicio
        model.addAttribute("estadisticas", estadisticas);
        model.addAttribute("resumenPacientes", resumenPacientes);
        
        // Estadísticas básicas para la vista simple
        model.addAttribute("totalAsistencias", totalAsistencias);
        model.addAttribute("asistenciasConfirmadas", asistenciasConfirmadas);
        model.addAttribute("inasistencias", inasistencias);
        model.addAttribute("conObservaciones", conObservaciones);
        model.addAttribute("tasaAsistencia", tasaAsistencia);
        
        return "asistencias/reportes"; // ← CORREGIDO: "reportes" no "reporters"
    }
    
    // Método alternativo simple de reportes (sin filtros)
    @GetMapping("/reportes-simple")
    public String mostrarReportesSimple(Model model) {
        List<Asistencia> todasAsistencias = asistenciaRepository.findAll();
        
        // Calcular estadísticas en Java
        long totalAsistencias = todasAsistencias.size();
        long asistenciasConfirmadas = todasAsistencias.stream()
                .filter(Asistencia::isAsistio)
                .count();
        long inasistencias = totalAsistencias - asistenciasConfirmadas;
        long conObservaciones = todasAsistencias.stream()
                .filter(a -> a.getObservaciones() != null && !a.getObservaciones().isEmpty())
                .count();
        
        double tasaAsistencia = totalAsistencias > 0 ? 
                (asistenciasConfirmadas * 100.0) / totalAsistencias : 0;

        // Agregar datos al modelo
        model.addAttribute("asistencias", todasAsistencias);
        model.addAttribute("totalAsistencias", totalAsistencias);
        model.addAttribute("asistenciasConfirmadas", asistenciasConfirmadas);
        model.addAttribute("inasistencias", inasistencias);
        model.addAttribute("conObservaciones", conObservaciones);
        model.addAttribute("tasaAsistencia", tasaAsistencia);
        
        return "asistencias/reportes";
    }
}