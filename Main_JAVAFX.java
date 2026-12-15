package ph.barangay.birs;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.embed.swing.SwingNode;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.swing.SwingUtilities;
import java.awt.Dimension;

/**
 * Main_JAVAFX - application entry point (run with: mvn clean javafx:run).
 *
 *   JavaFX  -> window (Stage), splash screen and the SwingNode bridge
 *   Swing   -> Page_LOGIN, Page_RESIDENT, Page_BRGYADMIN (all extend Page_BASE, setBounds layout)
 *   AWT     -> layouts, Graphics2D custom painting, colours and fonts
 */
public class Main_JAVAFX extends Application {

    @Override
    public void start(Stage stage) {
        Image logo = new Image(getClass().getResourceAsStream("/images/logo.png"));

        // ---- JavaFX splash screen -------------------------------------------------
        ImageView logoView = new ImageView(logo);
        logoView.setFitWidth(150);
        logoView.setPreserveRatio(true);
        Label title = new Label("Barangay Incident Reporting System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1E222B;");
        Label sub = new Label("Fast. Reliable. Secure.");
        sub.setStyle("-fx-text-fill: #6B7280;");
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(30, 30);
        VBox splash = new VBox(12, logoView, title, sub, spinner);
        splash.setAlignment(Pos.CENTER);
        splash.setPadding(new Insets(30));
        splash.setStyle("-fx-background-color: #F6F7F8;");

        stage.setTitle("e-Barangay Report System (B.I.R.S.)");
        stage.getIcons().add(logo);
        stage.setScene(new Scene(splash, 1100, 700));
        stage.setResizable(false);
        stage.show();

        // ---- Swing content hosted inside JavaFX ------------------------------------
        SwingNode swingNode = new SwingNode();
        SwingUtilities.invokeLater(() -> {
            Page_BASE.root.setPreferredSize(new Dimension(Page_BASE.PAGE_W, Page_BASE.PAGE_H));
            Page_BASE.showPage(new Page_LOGIN());      // flowchart: Start -> Login
            swingNode.setContent(Page_BASE.root);
        });

        // Splash fades out, then the Swing pages fade in (JavaFX animations)
        PauseTransition wait = new PauseTransition(Duration.seconds(1.6));
        wait.setOnFinished(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(350), splash);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(ev -> {
                StackPane pages = new StackPane(swingNode);
                pages.setOpacity(0.0);
                stage.getScene().setRoot(pages);
                FadeTransition fadeIn = new FadeTransition(Duration.millis(450), pages);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.play();
            });
            fadeOut.play();
        });
        wait.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
