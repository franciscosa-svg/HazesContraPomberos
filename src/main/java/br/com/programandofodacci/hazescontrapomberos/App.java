package br.com.programandofodacci.hazescontrapomberos;

import br.com.programandofodacci.hazescontrapomberos.utils.AlterFX;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Platform;
import br.com.programandofodacci.hazescontrapomberos.utils.CRL;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import java.io.IOException;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;

/**
 * JavaFX App
 */
public class App extends GameApplication {
    private static VBox menuPincipal;
    private static Scene scene;
    private static final  AlterFX AFX = new AlterFX();


    
    @Override
    protected void initGame() {
        CRL.setInfoLog("INICIANDO JOGO");
    }

    @Override
    protected void initUI() {
        CRL.setDebugLog("INICIANDO MENU PRINCIPAL");
        Image imgTitulo = new Image(
            getClass().getResource("/br/com/programandofodacci/hazescontrapomberos/imagens").toString()
        );
        
        Button jogar = AFX.botaoDinamico("BotaoGenerico.png", "JOGAR");
        Button opc = AFX.botaoDinamico("BotaoGenerico.png", "OPÇÕES");
        Platform.runLater(
            () -> {
                getGameScene().
                    setCursor(Cursor.DEFAULT);
            });
        
        menuPincipal = new VBox(10, new Node[]{jogar, opc});
        menuPincipal.setAlignment(Pos.CENTER);
        
        menuPincipal.setPrefSize(300, 220);

        double x = (getAppWidth() - 300) / 2;
        double y = (getAppHeight() - 220) / 2;
        
        addUINode(menuPincipal, x, y);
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
            for(String arg : args){
                CRL.setDebugLog(arg);
            }
            CRL.setInfoLog(System.getProperty("user.dir") + "/");
            launch(args);
        }
        catch(Exception e){
            CRL.setErrorLog(e.getMessage());
        }
    }

}