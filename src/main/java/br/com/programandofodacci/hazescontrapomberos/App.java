package br.com.programandofodacci.hazescontrapomberos;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import br.com.programandofodacci.hazescontrapomberos.utils.CRL;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends GameApplication {
    private static Scene scene;

    @Override
    protected void initGame() {

    }

    @Override
    protected void initSettings(GameSettings gs) {
        gs.setWidth(1280);
        gs.setHeight(720);
        gs.setTitle("Hazes Contra Pomberos");
        gs.setVersion("1.0");
    }
    
    
    
//    public void start(Stage stage) throws IOException {;
//        scene = new Scene(loadFXML("menus/primary"), 640, 480);
//        stage.setScene(scene);
//        stage.show();
//    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }
    public static void alterarRoot(String fxml) throws IOException{
        setRoot(fxml);
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void setInfo(String texto){
        CRL.setInfoLog(texto);
    }
    public static void setDebug(String texto){
        CRL.setDebugLog(texto);
    }
    public static void setError(String texto){
        CRL.setErrorLog(texto);
    }
    public static void setWarn(String texto){
        CRL.setWarnLog(texto);
    }
    public static void setTrabe(String texto){
        CRL.setTrabeLog(texto);
    }
    
    public static void main(String[] args) {
        try{
            launch(args);
        }
        catch(Exception e){
            CRL.setErrorLog(e.getMessage());
        }
    }

}