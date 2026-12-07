module cl.luzescena.app.luzescena {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;


    opens cl.luzescena.app to javafx.fxml;
    exports cl.luzescena.app;
}
