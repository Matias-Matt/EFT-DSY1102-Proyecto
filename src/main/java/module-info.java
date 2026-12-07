module com.example.sellocraft {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.sellocraft to javafx.fxml;
    exports com.example.sellocraft;
}