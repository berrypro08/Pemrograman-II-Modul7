
package com.example.praktikum7;

import com.example.praktikum7.controller.Controller;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        Controller controller = new Controller();

        Scene scene = new Scene(controller.getView(), 900, 550);

        stage.setTitle("Praktikum 7 - Sistem Penjualan Buku");
        stage.setScene(scene);
        stage.setMinWidth(750);
        stage.setMinHeight(450);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
