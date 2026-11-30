package com.ndagani.pos.view;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** The JavaFX application. It opens the login screen first. */
public class PosApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(PosApp.class.getResource("login.fxml"));
        stage.setTitle("Ndagani Agrovet - Login");
        stage.setScene(new Scene(root));
        stage.show();
    }
}