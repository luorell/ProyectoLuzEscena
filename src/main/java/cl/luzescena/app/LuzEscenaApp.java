package cl.luzescena.app;

import cl.luzescena.dao.OrganizadorDAOMySQL;
import cl.luzescena.dao.ReservaDAOMySQL;
import cl.luzescena.repositorio.SolicitudRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class LuzEscenaApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        SolicitudRepository repository = new SolicitudRepository(
                new ReservaDAOMySQL(), new OrganizadorDAOMySQL());
        FXMLLoader fxmlLoader = new FXMLLoader(LuzEscenaApp.class.getResource("main-view.fxml"));
        fxmlLoader.setControllerFactory(controllerType -> {
            if (controllerType == MainController.class) {
                return new MainController(repository);
            }
            throw new IllegalStateException("Controlador FXML no registrado: " + controllerType.getName());
        });
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("LuzEscena | Gestión de iluminación");
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(680);
        stage.sizeToScene();
        stage.show();
    }
}
