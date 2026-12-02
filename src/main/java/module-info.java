module cl.calidadmolde.calidadmolde {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.calidadmolde.calidadmolde to javafx.fxml;
    exports cl.calidadmolde.calidadmolde;
}