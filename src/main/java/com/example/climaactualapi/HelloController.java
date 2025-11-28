package com.example.climaactualapi;

import com.google.gson.Gson;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class HelloController {

    // 1. Define la constante API_KEY aquí (private static final String)
    private static final String API_KEY = "6e2ecdd2de05e5c64ae6ddae0be22208";

    // 2. Instancia de ServicioClima (private final ServicioClima)
    private final ServicioClima servicioClima = new ServicioClima();

    @FXML
    private TextField ciudadInput;

    @FXML
    private Label resultadoLabel;

    @FXML
    public void buscarClima(ActionEvent actionEvent) {
        final String ciudad = ciudadInput.getText();

        if (ciudad.isBlank()) { // Verifica si es nulo, vacío, o solo espacios
            resultadoLabel.setText("Por favor, ingresa el nombre de una ciudad.");
            return; // Detiene la ejecución del método
        }

        resultadoLabel.setText("Buscando el clima para " + ciudad + "...");

        Task<ClimaDatos> task = new Task<ClimaDatos>() {
            @Override
            protected ClimaDatos call() throws Exception {
                // Obtener JSON (Paso Lento de Red)
                String datosJson = servicioClima.obtenerClima(ciudad, API_KEY);

                // Manejo de Error de Red/Ciudad Inválida
                if (datosJson == null) {
                    throw new RuntimeException("No se pudo obtener el clima para la ciudad.");
                }

                // Analizar el JSON (Paso Rápido)
                Gson gson = new Gson();
                ClimaDatos clima = gson.fromJson(datosJson, ClimaDatos.class);

                // Devolver el objeto (el resultado que verá la UI)
                return clima;
            }
        };

        Thread thread = new Thread(task);
        thread.setDaemon(true); // Permite que el programa termine si solo queda este hilo
        thread.start(); // Comienza la ejecución del método call() en el fondo.

        task.setOnSucceeded(e -> {
            ClimaDatos climaDatos = task.getValue();
            double temperaturaKelvin = climaDatos.main.temp;
            double temperaturaCelsius = temperaturaKelvin - 273.15;

            String resultadoFinal = "Ciudad: " + climaDatos.name + "\n";
            resultadoFinal += "------------------------\n";
            resultadoFinal += "Temperatura: " + String.format("%.2f K", temperaturaKelvin) + "\n";
            resultadoFinal += "Temperatura: " + String.format("%.2f °C", temperaturaCelsius);

            resultadoLabel.setText(resultadoFinal);
        });

        task.setOnFailed(e -> {
            // Raíz de la excepción lanzada en el método call()
            Throwable error = task.getException();

            // Error en la consola para debugging.
            System.err.println("La tarea de búsqueda falló: " + error.getMessage());

            // Mensaje claro al usuario en la interfaz
            resultadoLabel.setText("Error al buscar el clima: Ciudad no encontrada o problema de red.");
        });
    }
}
