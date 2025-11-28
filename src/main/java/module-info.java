module com.example.climaactualapi {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.google.gson;


    opens com.example.climaactualapi to javafx.fxml;
    exports com.example.climaactualapi;
}