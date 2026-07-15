module bank {
    requires javafx.controls;
    requires javafx.graphics;

    opens bank to javafx.graphics, javafx.fxml;
}