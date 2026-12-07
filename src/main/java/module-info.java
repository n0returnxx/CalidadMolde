module cl.calidadmolde.calidadmolde {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.calidadmolde.calidadmolde to javafx.fxml;
    opens cl.calidadmolde.calidadmolde.controller to javafx.fxml;
    opens cl.calidadmolde.calidadmolde.model to javafx.base, javafx.fxml;

    exports cl.calidadmolde.calidadmolde;
    exports cl.calidadmolde.calidadmolde.controller;
    exports cl.calidadmolde.calidadmolde.model;
}