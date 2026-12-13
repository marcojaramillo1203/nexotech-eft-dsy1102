package cl.nexotech;

import cl.nexotech.controller.MainController;
import cl.nexotech.dao.ClienteDAO;
import cl.nexotech.dao.ClienteDAOImpl;
import cl.nexotech.dao.EquipoDAO;
import cl.nexotech.dao.EquipoDAOImpl;
import cl.nexotech.repository.ClienteRepository;
import cl.nexotech.repository.EquipoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/nexotech/view/main-view.fxml"));
        Parent root = loader.load();

        EquipoDAO equipoDAO = new EquipoDAOImpl();
        ClienteDAO clienteDAO = new ClienteDAOImpl();
        EquipoRepository equipoRepository = new EquipoRepository(equipoDAO);
        ClienteRepository clienteRepository = new ClienteRepository(clienteDAO);

        MainController controller = loader.getController();
        controller.configurarRepositorios(equipoRepository, clienteRepository);

        Scene scene = new Scene(root, 1120, 680);
        scene.getStylesheets().add(getClass().getResource("/cl/nexotech/css/estilos.css").toExternalForm());

        stage.setTitle("NexoTech - Gestion de Equipos y Ventas");
        stage.setMinWidth(980);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
