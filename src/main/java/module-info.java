module com.mycompany.exemplojogocartas {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.exemplojogocartas to javafx.fxml;
    exports com.mycompany.exemplojogocartas;
}
