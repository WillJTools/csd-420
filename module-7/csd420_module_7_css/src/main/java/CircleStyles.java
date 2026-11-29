
/*
 * Author: William Judd II
 * Date: November 29, 2026
 * Course: CSD420 Advanced Java Programming
 * Assignment: Module 7.2
 *
 * Description:
 * This program displays four circles using an external
 * JavaFX CSS stylesheet. Two circles have a white fill
 * and black outline, while the remaining circles are
 * styled using individual red and green CSS identifiers.
 */

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.util.Objects;

public class CircleStyles extends Application {

    /**
     * Creates a circle using the shared CSS style class.
     *
     * @param id Optional CSS identifier
     * @return Configured Circle object
     */
    public static Circle createCircle(String id) {

        Circle circle = new Circle(25);

        // Apply the shared CSS class.
        circle.getStyleClass().add("plaincircle");

        // Apply an individual CSS identifier if provided.
        if (id != null) {
            circle.setId(id);
        }

        return circle;
    }

    /**
     * Creates the JavaFX scene containing four circles.
     *
     * @return Configured JavaFX scene
     */
    public static Scene createScene() {

        // Create the four circles.
        Circle circle1 = createCircle(null);
        Circle circle2 = createCircle(null);
        Circle circle3 = createCircle("redcircle");
        Circle circle4 = createCircle("greencircle");

        // Place the first circle inside a bordered pane.
        StackPane borderedPane = new StackPane(circle1);

        borderedPane.getStyleClass().add("circleborder");

        borderedPane.setPrefWidth(58);
        borderedPane.setMinWidth(58);
        borderedPane.setMaxWidth(58);

        // Arrange the four circles horizontally.
        HBox pane = new HBox(
                5,
                borderedPane,
                circle2,
                circle3,
                circle4
        );

        pane.setAlignment(Pos.CENTER);
        pane.setPadding(new Insets(5));
        pane.setFillHeight(true);

        // Create the application scene.
        Scene scene = new Scene(pane, 240, 210);

        // Load the external CSS stylesheet.
        scene.getStylesheets().add(
                Objects.requireNonNull(
                        CircleStyles.class.getResource(
                                "/mystyle.css"
                        )
                ).toExternalForm()
        );

        return scene;
    }

    /**
     * Configures and displays the application window.
     *
     * @param stage Primary JavaFX stage
     */
    @Override
    public void start(Stage stage) {

        stage.setTitle("Exercise31_01");
        stage.setScene(createScene());
        stage.show();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {

        launch(args);
    }
}
