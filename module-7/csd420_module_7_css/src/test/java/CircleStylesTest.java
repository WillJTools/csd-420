/*
 * Author: William Judd II
 * Date: November 29, 2026
 * Course: CSD420 Advanced Java Programming
 * Assignment: Module 7.2
 * Description: Automated tests for JavaFX CSS styling.
 */

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class CircleStylesTest {

    /**
     * Initializes the JavaFX toolkit.
     */
    @BeforeAll
    static void initializeJavaFX() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        Platform.startup(latch::countDown);

        assertTrue(latch.await(10, TimeUnit.SECONDS));
    }

    /**
     * Executes tests on the JavaFX application thread.
     */
    private void runOnFxThread(Runnable action)
            throws Exception {

        FutureTask<Void> task =
                new FutureTask<>(action, null);

        Platform.runLater(task);

        task.get(10, TimeUnit.SECONDS);
    }

    /**
     * Retrieves all four circles, including the circle
     * nested inside the bordered StackPane.
     */
    private Circle[] getCircles(Scene scene) {

        HBox pane = (HBox) scene.getRoot();

        StackPane borderedPane =
                (StackPane) pane.getChildren().get(0);

        return new Circle[] {
            (Circle) borderedPane.getChildren().get(0),
            (Circle) pane.getChildren().get(1),
            (Circle) pane.getChildren().get(2),
            (Circle) pane.getChildren().get(3)
        };
    }

    @Test
    void testCircleCount() throws Exception {

        runOnFxThread(() -> {

            Scene scene = CircleStyles.createScene();

            assertEquals(
                4,
                scene.getRoot()
                     .lookupAll(".plaincircle")
                     .size()
            );
        });
    }

    @Test
    void testStyleClass() throws Exception {

        runOnFxThread(() -> {

            Scene scene = CircleStyles.createScene();

            for (Circle circle : getCircles(scene)) {
                assertTrue(
                    circle.getStyleClass()
                          .contains("plaincircle")
                );
            }
        });
    }

    @Test
    void testCircleIdentifiers() throws Exception {

        runOnFxThread(() -> {

            Circle[] circles =
                getCircles(CircleStyles.createScene());

            assertEquals("redcircle", circles[2].getId());
            assertEquals("greencircle", circles[3].getId());
        });
    }

    @Test
    void testStylesheetLoaded() throws Exception {

        runOnFxThread(() -> {

            Scene scene = CircleStyles.createScene();

            assertEquals(1, scene.getStylesheets().size());

            assertTrue(
                scene.getStylesheets().get(0)
                     .endsWith("mystyle.css")
            );
        });
    }

    @Test
    void testCircleColors() throws Exception {

        runOnFxThread(() -> {

            Scene scene = CircleStyles.createScene();

            scene.getRoot().applyCss();

            Circle[] circles = getCircles(scene);

            assertEquals(Color.WHITE, circles[0].getFill());
            assertEquals(Color.WHITE, circles[1].getFill());
            assertEquals(Color.RED, circles[2].getFill());
            assertEquals(Color.GREEN, circles[3].getFill());
        });
    }

    @Test
    void testCircleStrokes() throws Exception {

        runOnFxThread(() -> {

            Scene scene = CircleStyles.createScene();

            scene.getRoot().applyCss();

            Circle[] circles = getCircles(scene);

            assertEquals(Color.BLACK, circles[0].getStroke());
            assertEquals(Color.BLACK, circles[1].getStroke());

            assertEquals(
                Color.TRANSPARENT,
                circles[2].getStroke()
            );

            assertEquals(
                Color.TRANSPARENT,
                circles[3].getStroke()
            );
        });
    }

    @Test
    void testRectangularBorder() throws Exception {

        runOnFxThread(() -> {

            Scene scene = CircleStyles.createScene();

            scene.getRoot().applyCss();

            HBox pane = (HBox) scene.getRoot();

            StackPane borderedPane =
                (StackPane) pane.getChildren().get(0);

            assertTrue(
                borderedPane.getStyleClass()
                            .contains("circleborder")
            );

            assertNotNull(borderedPane.getBorder());

            var border = borderedPane.getBorder()
                                     .getStrokes().get(0);

            assertEquals(Color.BLACK, border.getTopStroke());

            assertEquals(
                4.0,
                border.getWidths().getTop(),
                0.001
            );
        });
    }
}