module cl.duoc.fotolumen {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.fotolumen to javafx.fxml;
    opens cl.duoc.fotolumen.controller to javafx.fxml;
    opens cl.duoc.fotolumen.model to javafx.base;

    exports cl.duoc.fotolumen;
    exports cl.duoc.fotolumen.controller;
    exports cl.duoc.fotolumen.model;
}