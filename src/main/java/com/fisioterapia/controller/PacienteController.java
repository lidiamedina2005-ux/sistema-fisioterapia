package com.fisioterapia.controller;

import com.fisioterapia.model.Paciente;
import com.fisioterapia.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class PacienteController {
    
    @Autowired
    private PacienteRepository pacienteRepository;
    
    // Listar pacientes
    @GetMapping("/pacientes")
    public String listarPacientes(Model model) {
        List<Paciente> pacientes = pacienteRepository.findAll();
        model.addAttribute("pacientes", pacientes);
        return "pacientes/lista";
    }
    
    // Mostrar formulario para nuevo paciente
    @GetMapping("/pacientes/nuevo")
    public String mostrarFormularioNuevoPaciente(Model model) {
        model.addAttribute("paciente", new Paciente());
        return "pacientes/formulario";
    }
    
    // Guardar nuevo paciente CON VALIDACIÓN DE DNI
    @PostMapping("/pacientes/guardar")
    public String guardarPaciente(@ModelAttribute Paciente paciente, Model model) {
        // Validar que el DNI no exista (excepto cuando se está editando el mismo paciente)
        if (paciente.getId() == null) {
            // Es un nuevo paciente, verificar que el DNI no exista
            if (pacienteRepository.existsByDni(paciente.getDni())) {
                model.addAttribute("error", "El DNI ya está registrado en el sistema");
                model.addAttribute("paciente", paciente);
                return "pacientes/formulario";
            }
        } else {
            // Es una edición, verificar que el DNI no esté usado por otro paciente
            Paciente pacienteExistente = pacienteRepository.findByDni(paciente.getDni()).orElse(null);
            if (pacienteExistente != null && !pacienteExistente.getId().equals(paciente.getId())) {
                model.addAttribute("error", "El DNI ya está registrado por otro paciente");
                model.addAttribute("paciente", paciente);
                return "pacientes/formulario";
            }
        }
        
        pacienteRepository.save(paciente);
        return "redirect:/pacientes?exito=true";
    }
    
    // Editar paciente
    @GetMapping("/pacientes/editar/{id}")
    public String editarPaciente(@PathVariable Long id, Model model) {
        Paciente paciente = pacienteRepository.findById(id).get();
        model.addAttribute("paciente", paciente);
        return "pacientes/formulario";
    }
    
    // Eliminar paciente
    @GetMapping("/pacientes/eliminar/{id}")
    public String eliminarPaciente(@PathVariable Long id) {
        try {
            pacienteRepository.deleteById(id);
            return "redirect:/pacientes?eliminado=true";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/pacientes?error=true";
        }
    }
    
    // Buscar pacientes por nombre
    @GetMapping("/pacientes/buscar")
    public String buscarPacientes(@RequestParam String query, Model model) {
        List<Paciente> pacientes = pacienteRepository.findByNombreContainingIgnoreCase(query);
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("query", query);
        model.addAttribute("tipoBusqueda", "nombre");
        return "pacientes/lista";
    }
    
    // Buscar pacientes por DNI
    @GetMapping("/pacientes/buscar-dni")
    public String buscarPorDni(@RequestParam String dni, Model model) {
        List<Paciente> pacientes = pacienteRepository.findByDniContaining(dni);
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("query", dni);
        model.addAttribute("tipoBusqueda", "dni");
        return "pacientes/lista";
    }
}