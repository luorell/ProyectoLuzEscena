module cl.luzescena.luzescena {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.luzescena to javafx.fxml;
    exports cl.luzescena;
}