package com.mycompany.planetary_orbit_simulation.Controllers;

import javafx.application.Platform;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polyline;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.*;

class AnimationControllerTest {

    @BeforeAll
    static void initializeJavaFX() throws Exception {
        Platform.startup(() -> {});
    }

    private void runOnFXThread(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(() -> {
            action.run();
            return null;
        });

        Platform.runLater(task);
        task.get();
    }

    @Test
    void testConstructor() throws Exception {
        runOnFXThread(() -> {
            AnimationController controller =
                    new AnimationController(new Pane());

            assertNotNull(controller.getSolarSystem());
            assertEquals(0, controller.getSimulationTime());
            assertFalse(controller.isRunning());
        });
    }

    @Test
    void testMouseWheelZoom() throws Exception {
        runOnFXThread(() -> {
            AnimationController controller =
                    new AnimationController(new Pane());

            assertEquals(1.1,
                    controller.mouseWheelZoom(1, 1.0), 0.001);

            assertEquals(1.0,
                    controller.mouseWheelZoom(-1, 1.0), 0.001);

            assertEquals(1.0,
                    controller.mouseWheelZoom(-1, 1.0), 0.001);

            assertEquals(100.0,
                    controller.mouseWheelZoom(1, 100.0), 0.001);

            assertEquals(5.0,
                    controller.mouseWheelZoom(0, 5.0), 0.001);
        });
    }

    @Test
    void testSetBodyVisible() throws Exception {
        runOnFXThread(() -> {
            Pane pane = new Pane();
            AnimationController controller =
                    new AnimationController(pane);

            Circle sun = controller.getSolarSystem()
                    .getSun().getShape();

            controller.setBodyVisible(sun, false);
            assertFalse(pane.getChildren().contains(sun));

            controller.setBodyVisible(sun, true);
            assertTrue(pane.getChildren().contains(sun));
        });
    }

    @Test
    void testSetPlanetsVisible() throws Exception {
        runOnFXThread(() -> {
            AnimationController controller =
                    new AnimationController(new Pane());

            controller.setPlanetsVisible(false);

            controller.getSolarSystem().getPlanets().forEach(
                    planet -> assertFalse(planet.getShape().isVisible())
            );

            controller.setPlanetsVisible(true);

            controller.getSolarSystem().getPlanets().forEach(
                    planet -> assertTrue(planet.getShape().isVisible())
            );
        });
    }

    @Test
    void testSetNamesVisible() throws Exception {
        runOnFXThread(() -> {
            Pane pane = new Pane();
            AnimationController controller =
                    new AnimationController(pane);

            controller.setNamesVisible(true);

            pane.getChildren().stream()
                    .filter(node -> node instanceof Text)
                    .map(node -> (Text) node)
                    .forEach(text -> assertTrue(text.isVisible()));

            controller.setNamesVisible(false);

            pane.getChildren().stream()
                    .filter(node -> node instanceof Text)
                    .map(node -> (Text) node)
                    .forEach(text -> assertFalse(text.isVisible()));
        });
    }

    @Test
    void testSetTrailsVisible() throws Exception {
        runOnFXThread(() -> {
            Pane pane = new Pane();
            AnimationController controller =
                    new AnimationController(pane);

            controller.setTrailsVisible(true);

            pane.getChildren().stream()
                    .filter(node -> node instanceof Polyline)
                    .map(node -> (Polyline) node)
                    .forEach(trail -> assertTrue(trail.isVisible()));

            controller.setTrailsVisible(false);

            pane.getChildren().stream()
                    .filter(node -> node instanceof Polyline)
                    .map(node -> (Polyline) node)
                    .forEach(trail -> assertFalse(trail.isVisible()));
        });
    }

    @Test
    void testSetOrbitLinesVisible() throws Exception {
        runOnFXThread(() -> {
            Pane pane = new Pane();
            AnimationController controller =
                    new AnimationController(pane);

            controller.setOrbitLinesVisible(false);

            pane.getChildren().stream()
                    .filter(node -> node instanceof Circle)
                    .map(node -> (Circle) node)
                    .filter(circle -> Color.TRANSPARENT.equals(circle.getFill()))
                    .forEach(circle -> assertFalse(circle.isVisible()));

            controller.setOrbitLinesVisible(true);

            pane.getChildren().stream()
                    .filter(node -> node instanceof Circle)
                    .map(node -> (Circle) node)
                    .filter(circle -> Color.TRANSPARENT.equals(circle.getFill()))
                    .forEach(circle -> assertTrue(circle.isVisible()));
        });
    }

    @Test
    void testSetZoom() throws Exception {
        runOnFXThread(() -> {
            AnimationController controller =
                    new AnimationController(new Pane());

            double originalRadius = controller.getSolarSystem()
                    .getSun().getShape().getRadius();

            controller.setZoom(4.0);

            assertEquals(originalRadius * 2,
                    controller.getSolarSystem()
                            .getSun().getShape().getRadius(),
                    0.001);
        });
    }
}
