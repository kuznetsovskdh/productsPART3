module com.example.client {
    requires javafx.controls;
    requires com.google.gson;
    requires java.net.http;

    exports com.example.client;

    // Открываем для Gson и JavaFX
    opens com.example.client.model to com.google.gson, javafx.base;
}