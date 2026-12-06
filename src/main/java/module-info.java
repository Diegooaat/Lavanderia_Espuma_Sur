module com.example.lavanderia_espuma_sur {
    requires java.sql;
    requires mysql.connector.java;

    opens cl.duoc.uc.lavanderia_espuma_sur.modelo to javafx.base;
    opens cl.duoc.uc.lavanderia_espuma_sur.controller to javafx.fxml;

    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens cl.duoc.uc.lavanderia_espuma_sur to javafx.fxml;
    exports cl.duoc.uc.lavanderia_espuma_sur;
    exports cl.duoc.uc.lavanderia_espuma_sur.modelo;
    exports cl.duoc.uc.lavanderia_espuma_sur.dao;
}