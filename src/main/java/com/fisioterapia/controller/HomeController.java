package com.fisioterapia.controller;

import com.fisioterapia.repository.PacienteRepository;
import com.fisioterapia.repository.AsistenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.time.LocalDate;

@Controller
public class HomeController {

    @Autowired
    private PacienteRepository pacienteRepository;
    
    @Autowired
    private AsistenciaRepository asistenciaRepository;

    @GetMapping("/")
    public String home(Model model) {
        try {
            // Obtener estadísticas para la página principal
            long totalPacientes = pacienteRepository.count();
            long totalAsistencias = asistenciaRepository.count();
            
            // Asistencias de hoy (simplificado)
            long asistenciasHoy = asistenciaRepository.findAsistenciasDeHoy().size();
            
            // Calcular tasa de asistencia básica
            long asistenciasConfirmadas = asistenciaRepository.countByAsistioTrue();
            double tasaAsistencia = totalAsistencias > 0 ? 
                (double) asistenciasConfirmadas / totalAsistencias * 100 : 0;

            model.addAttribute("totalPacientes", totalPacientes);
            model.addAttribute("asistenciasHoy", asistenciasHoy);
            model.addAttribute("totalAsistencias", totalAsistencias);
            model.addAttribute("tasaAsistencia", String.format("%.1f%%", tasaAsistencia));
            
        } catch (Exception e) {
            // En caso de error, establecer valores por defecto
            model.addAttribute("totalPacientes", 0);
            model.addAttribute("asistenciasHoy", 0);
            model.addAttribute("totalAsistencias", 0);
            model.addAttribute("tasaAsistencia", "0%");
        }
        
        return "index";
    }
}