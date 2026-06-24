package com.leadsnic.api.controller;

import com.leadsnic.api.model.Lead;
import com.leadsnic.api.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leads")
@CrossOrigin(origins = "*")
public class LeadController {

    @Autowired
    private LeadRepository leadRepository;

    // Herramienta inyectada para activar los envíos de correos automáticos
    @Autowired
    private JavaMailSender mailSender;

    // Obtener todos los leads (GET)
    @GetMapping
    public List<Lead> obtenerLeads() {
        return leadRepository.findAll();
    }

    // Crear un nuevo lead (POST)
    @PostMapping
    public Lead crearLead(@RequestBody Lead lead) {
        return leadRepository.save(lead);
    }

    // Actualizar un lead existente (PUT)
    @PutMapping("/{id}")
    public Lead updateLead(@PathVariable Long id, @RequestBody Lead leadDetails) {
        // 1. Buscamos al paciente en la base de datos usando "leadRepository"
        Lead leadExistente = leadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

        // 2. Actualizamos sus datos con lo que mandó el celular
        leadExistente.setNombrePaciente(leadDetails.getNombrePaciente());
        leadExistente.setTratamiento(leadDetails.getTratamiento());
        leadExistente.setEstado(leadDetails.getEstado());
        leadExistente.setTelefono(leadDetails.getTelefono());
        leadExistente.setEmail(leadDetails.getEmail());
        leadExistente.setNotas(leadDetails.getNotas());

        // 3. Guardamos los cambios
        return leadRepository.save(leadExistente);
    }

    // Borrar un lead (DELETE) blindado
    @DeleteMapping("/{id}")
    @CrossOrigin(origins = "*")
    public void deleteLead(@PathVariable Long id) {
        try {
            if (leadRepository.existsById(id)) {
                leadRepository.deleteById(id);
                System.out.println("Lead borrado con éxito: " + id);
            }
        } catch (Exception e) {
            System.out.println("Error al borrar el lead: " + e.getMessage());
        }
    }

    // NUEVA RUTA EMPRESARIAL PARA MANDAR CORREOS AUTOMÁTICOS DESDE EL SERVIDOR
    @PostMapping("/enviar-correo")
    @CrossOrigin(origins = "*")
    public void enviarCorreo(@RequestBody Map<String, String> payload) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(payload.get("destinatario"));
            message.setSubject(payload.get("asunto"));
            message.setText(payload.get("cuerpo"));
            mailSender.send(message);
            System.out.println("¡Correo automático invisible enviado con éxito a la clínica!");
        } catch (Exception e) {
            System.out.println("Error al enviar el correo automático: " + e.getMessage());
        }
    }
}