
package com.chatui;

import com.chatui.view.ChatView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        ChatView chatView = new ChatView();

        Scene scene = new Scene(
                chatView.getRoot(),
                1150,
                750
        );

        URL stylesheet = getClass()
                .getResource("/styles.css");

        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }

        stage.setTitle("AURA — AI Workspace");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
