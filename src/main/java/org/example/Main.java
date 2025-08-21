package org.example;
import org.example.DTO.BusquedaNombres;
import org.example.DTO.Persona;
import org.example.DTO.PersonaResponse;
import org.example.Exeption.MSPASApiException;

import javax.net.ssl.*;
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.io.FileInputStream;
import java.security.*;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.LocalDate;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        // Habilitar debug si necesitas ver las respuestas JSON completas
        // System.setProperty("mspas.debug", "true");

        try {
            // Inicializar el servicio
            PersonaService personaService = new PersonaService();

            System.out.println("🚀 Iniciando ejemplos de búsqueda MSPAS/RENAP");
            System.out.println("=".repeat(60));

            // Ejemplo 1: Búsqueda por CUI
            ejemploBusquedaPorCUI(personaService);

            System.out.println("\n" + "=".repeat(60));

            // Ejemplo 2: Búsqueda por nombres completa
            ejemploBusquedaPorNombresCompleta(personaService);

            System.out.println("\n" + "=".repeat(60));

            // Ejemplo 3: Búsqueda simplificada
            ejemploBusquedaSimplificada(personaService);

            System.out.println("\n✅ Ejemplos completados exitosamente");

        } catch (Exception e) {
            System.err.println("❌ Error inicializando el servicio:");
            e.printStackTrace();
        }
    }

    private static void ejemploBusquedaPorCUI(PersonaService service) {
        System.out.println("📋 EJEMPLO 1: Búsqueda por CUI");

        try {
            String cui = "1234567890101"; // CUI de ejemplo
            System.out.println("Buscando CUI: " + cui);

            PersonaResponse response = service.buscarPorCUI(cui);

            mostrarResultados(response);

        } catch (MSPASApiException e) {
            System.err.println("Error en búsqueda por CUI: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }

    private static void ejemploBusquedaPorNombresCompleta(PersonaService service) {
        System.out.println("📋 EJEMPLO 2: Búsqueda por nombres (completa)");

        try {
            BusquedaNombres busqueda = new BusquedaNombres();
            busqueda.setPrimerNombre("JUAN");
            busqueda.setSegundoNombre("PABLO");
            busqueda.setPrimerApellido("GONZALEZ");
            busqueda.setSegundoApellido("PEREZ");
            busqueda.setFechaNacimiento(LocalDate.of(1990, 5, 15));

            System.out.println("Parámetros de búsqueda: " + busqueda);

            PersonaResponse response = service.buscarPorNombres(busqueda);

            mostrarResultados(response);

        } catch (MSPASApiException e) {
            System.err.println("Error en búsqueda por nombres: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }

    private static void ejemploBusquedaSimplificada(PersonaService service) {
        System.out.println("📋 EJEMPLO 3: Búsqueda simplificada");

        try {
            // Búsqueda con fecha
            System.out.println("Búsqueda con fecha de nacimiento:");
            PersonaResponse response1 = service.buscarNombreApellido("MARIA", "LOPEZ", "01/01/1985");
            mostrarResultados(response1);

            System.out.println("\nBúsqueda con segundo nombre:");
            PersonaResponse response2 = service.buscarSegundoNombre("CARLOS", "ANTONIO", "MARTINEZ");
            mostrarResultados(response2);

        } catch (MSPASApiException e) {
            System.err.println("Error en búsqueda simplificada: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }

    private static void mostrarResultados(PersonaResponse response) {
        System.out.println("🔍 Resultado de búsqueda:");
        System.out.println("  - Error: " + (response.isError() ? "Sí" : "No"));
        System.out.println("  - Mensaje: " + response.getMensaje());
        System.out.println("  - Solicitudes restantes: " + response.getSolicitudesRestantes());
        System.out.println("  - Cantidad de resultados: " + response.cantidadResultados());

        if (response.tieneResultados()) {
            System.out.println("\n👥 Personas encontradas:");

            for (int i = 0; i < response.getResultado().size(); i++) {
                Persona persona = response.getResultado().get(i);
                System.out.println("  " + (i + 1) + ". " + mostrarPersona(persona));
            }
        } else {
            System.out.println("  ℹ️  No se encontraron resultados");
        }
    }

    private static String mostrarPersona(Persona persona) {
        StringBuilder sb = new StringBuilder();

        sb.append("CUI: ").append(persona.getCui());
        sb.append(" | Nombre: ").append(persona.getNombreCompleto());
        sb.append(" | Apellidos: ").append(persona.getPrimerApellido());
        sb.append(" | Sexo: ").append(persona.getSexo());
        sb.append(" | Estado Civil: ").append(persona.getEstadoCivil());
        sb.append(" | Fecha Nac: ").append(persona.getFechaNacimiento());

        return sb.toString();
    }
}