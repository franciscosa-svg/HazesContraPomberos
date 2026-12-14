package br.com.programandofodacci.hazescontrapomberos;

import br.com.programandofodacci.hazescontrapomberos.utils.AlterFX;
import javafx.fxml.FXMLLoader;
import static com.almasb.fxgl.dsl.FXGL.*;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.SceneFactory;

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
            getClass().getResource("/br/com/programandofodacci/hazescontrapomberos/imagens").toExternalForm()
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
        
        menuPincipal.setPrefSize(600, 200);

        double x = (getAppWidth() - 600) / 2;
        double y = (getAppHeight() - 200) / 2;
        
        addUINode(menuPincipal, x, y);
        
    }

    
    @Override
    protected void initSettings(GameSettings gs) {
        gs.setWidth(1280);
        gs.setHeight(720);
        gs.setTitle("Hazes Contra Pomberos");
        gs.setVersion("1.0");
        
        gs.setMainMenuEnabled(false);
        
    }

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