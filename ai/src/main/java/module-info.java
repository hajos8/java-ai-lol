module main.ai {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.google.gson;
    requires junit;


    opens main.ai to javafx.fxml;
    exports main.ai;
}