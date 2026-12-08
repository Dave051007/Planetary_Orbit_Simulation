
package com.mycompany.planetary_orbit_simulation.Controllers;

import javafx.application.Platform;
import javafx.scene.layout.Pane;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.*;

class UIControllerTest {

    @BeforeAll
    static void initializeJavaFX() {
        Platform.startup(() -> {});
    }

    private void setField(Object object, String name, Object value)
            throws Exception {

        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(object, value);
    }

    @Test
    void testStartPauseAndReset() throws Exception {

        FutureTask<Void> task = new FutureTask<>(() -> {

            UIController controller = new UIController();

            AnimationController animation =
                    new AnimationController(new Pane());

            Graph graph = new Graph(
                    new LineChart<>(new NumberAxis(), new NumberAxis()),
                    new LineChart<>(new NumberAxis(), new NumberAxis())
            );

            Button startBtn = new Button();
            Button pauseBtn = new Button();
            Button resetBtn = new Button();

            CheckBox sunCb = new CheckBox();
            sunCb.setSelected(true);

            Label graphLabel = new Label();

            setField(controller, "animationController", animation);
            setField(controller, "graph", graph);
            setField(controller, "startBtn", startBtn);
            setField(controller, "pauseBtn", pauseBtn);
            setField(controller, "resetBtn", resetBtn);
            setField(controller, "sunCb", sunCb);
            setField(controller, "planetNameLabelGraph", graphLabel);

            // Test starting the animation
            controller.startMotion(null);

            assertTrue(animation.isRunning());
            assertTrue(startBtn.isDisabled());
            assertFalse(pauseBtn.isDisabled());
            assertFalse(resetBtn.isDisabled());

            // Test pausing the animation
            controller.pauseAnimation(null);

            assertFalse(animation.isRunning());
            assertEquals("▶Resume", pauseBtn.getText());

            // Test resetting the animation
            controller.resetAnimation(null);

            assertFalse(animation.isRunning());
            assertFalse(startBtn.isDisabled());
            assertTrue(pauseBtn.isDisabled());
            assertTrue(resetBtn.isDisabled());

            assertEquals("", graphLabel.getText());

            return null;
        });

        Platform.runLater(task);
        task.get();
    }
}
