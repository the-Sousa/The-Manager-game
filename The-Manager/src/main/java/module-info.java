module org.example {
    requires javafx.controls;
    requires javafx.fxml;
    exports org.example;
    exports app;
    opens controller to javafx.fxml;
}
