module cl.luzescena.app.luzescena {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.luzescena.app to javafx.fxml;
    exports cl.luzescena.app;
}