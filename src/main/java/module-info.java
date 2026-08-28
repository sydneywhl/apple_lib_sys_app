module com.apple.apple_lib_sys {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires java.desktop;
    requires javafx.base;


    opens com.apple.apple_lib_sys to javafx.fxml;
    exports com.apple.apple_lib_sys;
}