module com.submarinehunter {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires org.json;

    opens com.submarinehunter to javafx.fxml;
    opens com.submarinehunter.ui to javafx.fxml;
    exports com.submarinehunter;
    exports com.submarinehunter.model;
    exports com.submarinehunter.engine;
    exports com.submarinehunter.ui;
    exports com.submarinehunter.util;
}
