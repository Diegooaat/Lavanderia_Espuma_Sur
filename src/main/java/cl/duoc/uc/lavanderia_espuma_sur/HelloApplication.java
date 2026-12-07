    package cl.duoc.uc.lavanderia_espuma_sur;

    import javafx.application.Application;
    import javafx.fxml.FXMLLoader;
    import javafx.scene.Scene;
    import javafx.stage.Stage;

    import java.io.IOException;

    public class HelloApplication extends Application {
        @Override
        public void start(Stage stage) throws IOException {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("principal-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 880, 600);
            stage.setTitle("Lavanderia Espuma sur");
            stage.setScene(scene);
            scene.getStylesheets().add(HelloApplication.class.getResource("estilos.css").toExternalForm());
            stage.show();

        }
    }
