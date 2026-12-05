module com.example.lavanderia_espuma_sur {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens cl.duoc.uc.lavanderia_espuma_sur to javafx.fxml;
    exports cl.duoc.uc.lavanderia_espuma_sur;
}