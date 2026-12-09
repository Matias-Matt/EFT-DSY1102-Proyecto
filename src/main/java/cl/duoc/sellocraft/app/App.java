package cl.duoc.sellocraft.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import cl.duoc.sellocraft.controller.MainController;
import cl.duoc.sellocraft.dao.CompradorMYSQLDAO;
import cl.duoc.sellocraft.dao.OrdenSelloMYSQLDAO;
import cl.duoc.sellocraft.repository.CompradorRepository;
import cl.duoc.sellocraft.repository.OrdenSelloRepository;
import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        OrdenSelloRepository ordenRepo = new OrdenSelloRepository(new OrdenSelloMYSQLDAO());
        CompradorRepository compradorRepo = new CompradorRepository(new CompradorMYSQLDAO());

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/sellocraft/main-view.fxml"));
        loader.setControllerFactory(tipo -> new MainController(ordenRepo, compradorRepo));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        stage.setTitle("SelloCraft - Gestión de Órdenes");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(580);
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}