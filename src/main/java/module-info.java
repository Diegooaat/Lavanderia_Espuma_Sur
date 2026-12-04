module com.example.lavanderia_espuma_sur {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens com.example.lavanderia_espuma_sur to javafx.fxml;
    exports com.example.lavanderia_espuma_sur;
}