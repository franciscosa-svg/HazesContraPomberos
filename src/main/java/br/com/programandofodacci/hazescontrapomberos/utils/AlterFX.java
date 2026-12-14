package br.com.programandofodacci.hazescontrapomberos.utils;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class AlterFX {
    private static final String IMGS = "/br/com/programandofodacci/hazescontrapomberos/imagens/"; 
    
    public Button botaoDinamico(String image, String texto){
        
        Image img = new Image(
            getClass().getResourceAsStream(IMGS + image)
        );
        
        ImageView imgView= new ImageView(img);
        
        imgView.setFitWidth(600);
        imgView.setFitHeight(200);
        imgView.setPreserveRatio(true);
        imgView.setSmooth(false);

        Text textoBtn = new Text(texto);

        textoBtn.setFill(Color.BLACK);
        textoBtn.setFont(Font.font("ARIAL", FontWeight.BOLD, 24));
        
        
        StackPane conteudo = new StackPane(imgView, textoBtn);
        conteudo.setAlignment(Pos.CENTER);
                
        Button btn = new Button();
        btn.setGraphic(conteudo);
        btn.setPadding(Insets.EMPTY);
        btn.setGraphicTextGap(0);
        
        btn.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        btn.setPrefSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
        btn.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        btn.setStyle("""
            -fx-background-color: transparent;
            -fx-background-insets: 0;
            -fx-border-color: transparent;
        """);
        
        return btn;
    }
}
