package com.leadsnic.api.config;

import com.leadsnic.api.model.Lead;
import com.leadsnic.api.repository.LeadRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(LeadRepository repository) {
        return args -> {
            // Solo insertamos datos si la base de datos está completamente vacía
            if (repository.count() == 0) {

                Lead lead1 = new Lead();
                lead1.setNombrePaciente("Pedro G.");
                lead1.setTratamiento("Brackets (Ortodoncia)");
                lead1.setEstado("Nuevos");

                Lead lead2 = new Lead();
                lead2.setNombrePaciente("María L.");
                lead2.setTratamiento("Dolor Muela");
                lead2.setEstado("Contactados");

                Lead lead3 = new Lead();
                lead3.setNombrePaciente("Carlos R.");
                lead3.setTratamiento("Implantes");
                lead3.setEstado("Citas Agendadas");

                // Guardamos los pacientes en PostgreSQL
                repository.save(lead1);
                repository.save(lead2);
                repository.save(lead3);
            }
        };
    }
}