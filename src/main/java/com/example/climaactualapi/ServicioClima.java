package com.example.climaactualapi;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ServicioClima {
    // Base URL de OpenWeatherMap. Usamos 'q=' para buscar por nombre de ciudad.
    private static String urlBase = "https://api.openweathermap.org/data/2.5/weather?q=";

    // Método que recibe la ciudad y la clave, y devuelve el JSON (String) o 'null' si falla.
    public String obtenerClima(String ciudad, String API_KEY) {
        try {
            // Concatenamos las partes para crear la URL final:
            String urlFinal = urlBase + ciudad + "&appid=" + API_KEY;

            // Crear el Cliente y la Solicitud.
            HttpClient cliente = HttpClient.newBuilder().build();
            HttpRequest solicitud = HttpRequest.newBuilder()
                    .uri(URI.create(urlFinal)) // Especifica la URL usando URI.create()
                    .GET()                     // Especifica el método GET
                    .build();                  // Construimos el objeto

            // Ejecutar y Obtener Respuesta El BodyHandler indica que la respuesta se guarde como String.
            HttpResponse<String> response = cliente.send(solicitud, HttpResponse.BodyHandlers.ofString());

            // Devolver el cuerpo JSON.
            return response.body();

        } catch (Exception e) {
            System.err.println("Ocurrió un error al obtener el clima: " + e.getMessage());
            return null;
        }
    }
}
