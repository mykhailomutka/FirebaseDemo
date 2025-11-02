package aydin.firebasedemo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.google.cloud.firestore.Firestore;
import java.io.IOException;
import java.util.Objects;

public class DemoApp extends Application {

    public static Firestore fstore;
    static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        fstore = new FirestoreContext().firebase();
        scene = new Scene(loadFXML("welcome"), 640, 480);
        String css = Objects.requireNonNull(
                DemoApp.class.getResource("app.css"),
                "app.css not found"
        ).toExternalForm();
        scene.getStylesheets().add(css);
        stage.setTitle("Firebase Demo");
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
        String css = Objects.requireNonNull(
                DemoApp.class.getResource("app.css"),
                "app.css not found"
        ).toExternalForm();
        if (!scene.getStylesheets().contains(css)) {
            scene.getStylesheets().add(css);
        }
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                DemoApp.class.getResource(fxml + ".fxml"),
                fxml + ".fxml not found"
        ));
        return loader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
