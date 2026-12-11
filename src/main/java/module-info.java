module com.example.praktikum7 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    opens com.example.praktikum7.model to javafx.base;
    opens com.example.praktikum7 to javafx.fxml;
    exports com.example.praktikum7;
    exports com.example.praktikum7.controller;
    opens com.example.praktikum7.controller to javafx.fxml;
}