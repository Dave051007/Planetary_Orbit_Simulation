/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.planetary_orbit_simulation.Controllers;

import com.mycompany.planetary_orbit_simulation.Data_Model.Physics;
import com.mycompany.planetary_orbit_simulation.Data_Model.Planet;
import com.mycompany.planetary_orbit_simulation.Data_Model.SolarSystem;
import com.mycompany.planetary_orbit_simulation.Data_Model.Sun;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.animation.AnimationTimer;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;


/**
 * Controls the solar system animation.Responsible for showing 
 * the Sun and planets on the screen and updating how they look and where 
 * they appear. 
 * 
 * Handles planet movement, zooming, panning, orbit
 * lines, trails, visibility settings, and animation controls.
 *
 * Communicates with the Physics class to update planetary positions and
 * manages the JavaFX nodes displayed in the animation pane.
 *
 * @author Leo and Dave
 */
public class AnimationController {
    private double SCALE =  1e9;           // 1 pixel = 1 * 10^9 m (temporary)
    private static final double MAX_ORBIT = 4.495e12;   // Neptune's distance (m)
    private static final double MAX_PIXELS = 280;       // how far Neptune is drawn from the Sun

    private static final double MAX_STEP = 3600;    // 1hr
    private double TIME_SCALE = 864000;     // 1 second = 864000 simulation seconds
    private final double INITIAL_TIME_SCALE = 864000;   
    private double simulationTime = 0;

    private Physics physics;

    private final Pane animationPane;
    private final SolarSystem solarSystem;
    private final BooleanProperty orbitLinesVisible = new SimpleBooleanProperty(true);
    private static final int MAX_TRAIL_POINTS = 250;   // longest a trail can get
    private static final int TRAIL_SAMPLE_EVERY = 2;   // record a point every N frames
    private final BooleanProperty trailsVisible = new SimpleBooleanProperty(false);
    private final Map<Planet, Polyline> trails = new HashMap<>();
    private final Map<Planet, List<double[]>> trailPoints = new HashMap<>();
    private int trailFrameCounter = 0;
    private final Map<Planet, Double> trailElapsedTime = new HashMap<>();
    private final Map<Planet, Double> trailSampleIntervals = new HashMap<>();

    private final DoubleProperty zoom = new SimpleDoubleProperty(1.0);
    private final DoubleProperty panX = new SimpleDoubleProperty(0);   // view offset from centre
    private final DoubleProperty panY = new SimpleDoubleProperty(0);
    private double dragStartX, dragStartY, panStartX, panStartY;
    private double sunBaseRadius;     // the Sun's size at 1x zoom

    private boolean namesVisible = false;
    private final Map<Planet, Text> nameTexts = new HashMap<>();

    private AnimationTimer timer;
    private long previousTime;
    private boolean isRunning;

    private Graph graph;

    /**
     * Creates the animation controller and initializes the solar system.
     * Sets up the animation pane, clipping area, planetary physics, Sun,
     * panning, orbit lines, trails, and planets.
     *
     * @param animationPane the JavaFX pane used to display the solar system
     */
    public AnimationController(Pane animationPane) {
        this.animationPane = animationPane;
        this.solarSystem = new SolarSystem(new Sun(0, 0, 18.0, "sun.png"));
        sunBaseRadius = solarSystem.getSun().getShape().getRadius();

        physics = new Physics();

        // Cut off anything drawn outside the animation area (needed when zoomed in)
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(animationPane.widthProperty());
        clip.heightProperty().bind(animationPane.heightProperty());
        animationPane.setClip(clip);

        animationPane.widthProperty().addListener((obs, oldValue, newValue) -> {
            updateAllPlanetPositions();
        });

        animationPane.heightProperty().addListener((obs, oldValue, newValue) -> {
            updateAllPlanetPositions();
        });

        initializePlanetsPhysics();

        initSun();
        initPanning(); 
        initOrbits();
        initTrails();
        initPlanets();
    }
    
    /**
     * Calculates the maximum distance planets can appear from the Sun.
     *
     * @return the maximum distance in pixels
     */
    private double getMaxScreenDistance() {
        return Math.max(
                Math.min(animationPane.getWidth(),
                         animationPane.getHeight()) / 2 - 20, 0
        ) * zoom.get();
    }

    /**
     * Converts a planet's real-world coordinates into screen coordinates
     * and updates its JavaFX circle position.
     *
     * @param planet the planet whose screen position is updated
     */
    private void updatePlanetPosition(Planet planet) {       
        Circle sunShape = solarSystem.getSun().getShape();
        Circle planetShape = planet.getShape();

        double sunX = sunShape.getCenterX();
        double sunY = sunShape.getCenterY();

        double dx = planet.getX() - solarSystem.getSun().getSunX();
        double dy = planet.getY() - solarSystem.getSun().getSunY();

        double realDistance = Math.hypot(dx, dy);

        if (realDistance == 0) {

            planetShape.setCenterX(sunX);
            planetShape.setCenterY(sunY);

            return;
        }

        // convert real distance into screen distance
        double screenDistance = Math.sqrt(
                realDistance / MAX_ORBIT
        ) * getMaxScreenDistance();

        // Keep the planet's real direction, but place it at the screen distance
        double screenX = sunX + dx / realDistance * screenDistance;
        double screenY = sunY + dy / realDistance * screenDistance;

        planetShape.setCenterX(screenX);
        planetShape.setCenterY(screenY);
    }

    /**
     * Updates the screen positions of all planets and redraws their trails.
     */
    private void updateAllPlanetPositions() {
        for (Planet planet : solarSystem.getPlanets()) {
            updatePlanetPosition(planet);
        }

        redrawTrails();
    }

    /**
     * Adds the sun inside of the animation pane
     */
    private void initSun() {
        Circle sunShape = solarSystem.getSun().getShape();
        
        sunShape.centerXProperty().bind(animationPane.widthProperty().divide(2).add(panX));
        sunShape.centerYProperty().bind(animationPane.heightProperty().divide(2).add(panY));
        
        animationPane.getChildren().add(sunShape);
    }

    /**
     * Creates orbit lines for all planets and adds them to the
     * animation pane. 
     */
    private void initOrbits() {
        Circle sunShape = solarSystem.getSun().getShape();

        for (Planet planet : solarSystem.getPlanets()) {
            double r = Math.hypot(planet.getX(), planet.getY());

            Circle orbit = new Circle();
            orbit.setFill(Color.TRANSPARENT);
            orbit.setStroke(planet.getColor().deriveColor(0, 1, 1, 0.7));
            orbit.setMouseTransparent(true);
            orbit.setManaged(false);                       // never stretches the layout
            orbit.centerXProperty().bind(sunShape.centerXProperty());
            orbit.centerYProperty().bind(sunShape.centerYProperty());
            orbit.radiusProperty().bind(Bindings.createDoubleBinding(
                    () -> Math.sqrt(r / MAX_ORBIT) * getMaxScreenDistance(),
                    animationPane.widthProperty(), animationPane.heightProperty(), zoom));
            orbit.visibleProperty().bind(planet.getShape().parentProperty().isNotNull().and(orbitLinesVisible));

            animationPane.getChildren().add(orbit);
        }
    }

    /**
     * Converts real-world coordinates in meters into screen coordinates
     * using the current zoom level and animation pane dimensions.
     *
     * @param realX the real-world horizontal coordinate in meters
     * @param realY the real-world vertical coordinate in meters
     * @return an array containing the screen X and Y coordinates
     */
    private double[] toScreen(double realX, double realY) {
        Circle sunShape = solarSystem.getSun().getShape();
        double sunX = sunShape.getCenterX();
        double sunY = sunShape.getCenterY();

        double dx = realX - solarSystem.getSun().getSunX();
        double dy = realY - solarSystem.getSun().getSunY();
        double realDistance = Math.hypot(dx, dy);

        if (realDistance == 0) {
            return new double[] {sunX, sunY};
        }

        double screenDistance = Math.sqrt(realDistance / MAX_ORBIT) * getMaxScreenDistance();
        return new double[] {
            sunX + dx / realDistance * screenDistance,
            sunY + dy / realDistance * screenDistance
        };
    }

    /**
     * Creates an empty trail line for every planet and adds it to the
     * animation pane. A trail shows only when trails are on, its planet
     * is in the pane, and the planets are shown.
     */
    private void initTrails() {
        for (Planet planet : solarSystem.getPlanets()) {
            Polyline trail = new Polyline();
            trail.setFill(null);
            trail.setStroke(planet.getColor().deriveColor(0, 1, 1, 0.9));
            trail.setStrokeWidth(1.5);
            trail.setMouseTransparent(true);
            trail.setManaged(false);
            trail.visibleProperty().bind(
                    trailsVisible
                    .and(planet.getShape().parentProperty().isNotNull())
                    .and(planet.getShape().visibleProperty()));

            trails.put(planet, trail);
            trailPoints.put(planet, new ArrayList<>());

            trailElapsedTime.put(planet, 0.0);

            double orbitalPeriod = physics.calculateOrbitalPeriod(planet);
            trailSampleIntervals.put(planet, orbitalPeriod / MAX_TRAIL_POINTS);

            animationPane.getChildren().add(trail);
        }
    }

    /**
     * Saves each planet's current real position to its trail history.
     * Keeps only the most recent MAX_TRAIL_POINTS positions.
     */
    private void recordTrailPoints(double step) {
        if (!trailsVisible.get()) {
            return;
        }

        trailFrameCounter++;

        if (trailFrameCounter % TRAIL_SAMPLE_EVERY != 0) {
            return;
        }

        for (Planet planet : solarSystem.getPlanets()) {
            if (!animationPane.getChildren().contains(planet.getShape())
                    || !planet.getShape().isVisible()) {
                continue;
            }


            double elapsed = trailElapsedTime.get(planet) + step;
            double interval = trailSampleIntervals.get(planet);

            if (elapsed >= interval) {
                List<double[]> points = trailPoints.get(planet);

                points.add(new double[]{planet.getX(), planet.getY()});

                if (points.size() > MAX_TRAIL_POINTS) {
                    points.remove(0);
                }

                elapsed -= interval;
            }


            trailElapsedTime.put(planet, elapsed);
        }
    }

    /**
     * Rebuilds every trail line from its saved real positions, using the
     * current zoom and pane size. Does nothing while trails are hidden.
     */
    private void redrawTrails() {
        if (!trailsVisible.get()) {
            return;
        }

        for (Planet planet : solarSystem.getPlanets()) {
            List<Double> screenPoints = new ArrayList<>();

            for (double[] p : trailPoints.get(planet)) {
                double[] s = toScreen(p[0], p[1]);
                screenPoints.add(s[0]);
                screenPoints.add(s[1]);
            }

            // finish the line at the planet's current position
            screenPoints.add(planet.getShape().getCenterX());
            screenPoints.add(planet.getShape().getCenterY());

            trails.get(planet).getPoints().setAll(screenPoints);
        }
    }
    
    /**
     * Forgets all saved trail positions (used on reset).
     */
    private void clearTrails() {
        for (Planet planet : solarSystem.getPlanets()) {
            trailPoints.get(planet).clear();
            trails.get(planet).getPoints().clear();
            trailElapsedTime.put(planet, 0.0);
        }

        trailFrameCounter = 0;
    }

    /**
     * Shows or hides all the planet trails at once.
     */
    public void setTrailsVisible(boolean visible) {
        trailsVisible.set(visible);
        redrawTrails();
    }

    /**
     * Creates the planets and adds it to the animation pane
     * 
     * Initializes mouse interactions for moving the animation view.
     * Allows the user to drag the pane to pan the view and double-click
     * empty space to reset the view to its original position.
     */
    private void initPlanets() {
        for (Planet planet : solarSystem.getPlanets()) {
            Circle planetShape = planet.getShape();
            planetShape.setManaged(false);
            updatePlanetPosition(planet);
            animationPane.getChildren().add(planetShape);
            Text nameText = new Text(planet.getName());
            nameText.setMouseTransparent(true);
            nameText.setManaged(false);
            nameText.setVisible(false);
            nameText.setFill(Color.web("#e6ebf8"));
            nameText.xProperty().bind(planetShape.centerXProperty().add(planetShape.radiusProperty()).add(4));
            nameText.yProperty().bind(planetShape.centerYProperty().subtract(planetShape.radiusProperty()).subtract(2));
            nameTexts.put(planet, nameText);
            animationPane.getChildren().add(nameText);
        }
    }

    /**
     * Make planets names visible
     */
    public void setNamesVisible(boolean visible) {
        namesVisible = visible;
        for (Map.Entry<Planet, Text> entry : nameTexts.entrySet()) {
            // a name shows only if names are on AND its planet is in the pane
            entry.getValue().setVisible(
                    namesVisible
                    && animationPane.getChildren().contains(entry.getKey().getShape())
                    && entry.getKey().getShape().isVisible());
    }
}

    /**
     * Makes a body of the solar system(e.g. Sun, planets) visible in the 
     * animation pane
     * @param bodyShape the shape of the body
     * @param visible true: body is visible, false: not visible
     */
    public void setBodyVisible(Circle bodyShape, boolean visible) {
        if (visible) {
            if (!animationPane.getChildren().contains(bodyShape)) {
                animationPane.getChildren().add(bodyShape);
            }
        } else {
            animationPane.getChildren().remove(bodyShape);
        }

        setNamesVisible(namesVisible);
    }

    /**
     * Assigns all the planet's an initial speed and acceleration
     */
    private void initializePlanetsPhysics() {
        for (Planet planet : solarSystem.getPlanets()) {
            double orbitalRadius = Math.hypot(
                    planet.getX() - solarSystem.getSun().getSunX(),
                    planet.getY() - solarSystem.getSun().getSunY()
            );

            physics.calculateInitialVelocity(planet, orbitalRadius);
            planet.saveInitialValues();
        }

        // Calculate initial gravitational accelerations
        physics.calculateAccelerations(solarSystem);
    }

    /**
     * Starts the planet motion animation
     */
    public void startAnimation() {
        if (timer != null) {
            timer.stop();
        }

        isRunning = true;
        previousTime = 0;

        timer = new AnimationTimer() {

            @Override
            public void handle(long now) {
                if (previousTime == 0) {
                    previousTime = now;
                    return;
                }

                double elapsed = (now - previousTime) / 1e9;

                previousTime = now;

                elapsed = Math.min(elapsed, 0.05);

                double dt = elapsed * TIME_SCALE;

                simulationTime += dt;

                double remainingTime = dt;

                while (remainingTime > 0) {
                    double step = Math.min(remainingTime, MAX_STEP);
                    physics.updatePhysics(solarSystem, step);
                    recordTrailPoints(step);
                    remainingTime -= step;
                }

                
                updateAllPlanetPositions();

                if (graph != null) {
                    graph.updateCurrentPosition(simulationTime);
                }
            }
        };

        timer.start();
    }

    /**
     * Pauses the animation if it is running or resumes it if it is paused.
     * Updates the button text to reflect the current animation state.
     *
     * @param pauseBtn the button used to display the current animation state
     */
    public void pauseAnimation(Button pauseBtn) {
        if (isRunning) {
            timer.stop();
            pauseBtn.setText("▶Resume");
            isRunning = false;
        } else {
            previousTime = 0;
            timer.start();
            pauseBtn.setText("◼Pause");
            isRunning = true;
        }
    }

    /**
     * Stops animation and resets all planets' parameters
     * 
     * Restores all planets to their initial positions.
     * Recalculates their initial velocities and accelerations, clears their
     * trails, and resets the simulation time and graph.
     */
    public void resetAnimation(Label planetName) {
        timer.stop();
        isRunning = false;
        simulationTime = 0;

        for (Planet planet : solarSystem.getPlanets()) {
            planet.resetPosition();

            double orbitalRadius = Math.hypot(
                planet.getX() - solarSystem.getSun().getSunX(),
                planet.getY() - solarSystem.getSun().getSunY()
            );

            physics.calculateInitialVelocity(planet, orbitalRadius);
        }

        physics.calculateAccelerations(solarSystem);

        clearTrails();
        updateAllPlanetPositions(); 
        updateAllPlanetPositions();

        if (graph != null) {
            graph.updateCurrentPosition(simulationTime);
            graph.resetGraph();
            planetName.setText("");
        }

        previousTime = 0;
    }

    /**
     * Changes the simulation speed by adjusting the time scale.
     *
     * @param speed the animation speed multiplier 
     */
    public void setAnimationSpeed(double speed) {
        TIME_SCALE = INITIAL_TIME_SCALE * speed;
    }

     /**
     * Zooms the view, centered on the Sun.
     * Distances scale linearly with zoom, body sizes with its square root.
     * @param newZoom 1 = whole system fits, larger = closer
     */
    public void setZoom(double newZoom) {
        zoom.set(newZoom);

        double bodyScale = Math.sqrt(newZoom);
        solarSystem.getSun().getShape().setRadius(sunBaseRadius * bodyScale);
        for (Planet planet : solarSystem.getPlanets()) {
            planet.getShape().setRadius(planet.getRadius() * bodyScale);
        }

        updateAllPlanetPositions();   // also works while paused
    }

    /**
    * Changes the zoom using the mouse wheel.
    * Scrolling up zooms in, while scrolling down zooms out.
    * @param scrollAmount the vertical scroll amount
    * @param currentZoom the current zoom 
    * @return the new zoom 
    */
    public double mouseWheelZoom(double scrollAmount, double currentZoom) {
        double zoomFactor = 1.1;

        if (scrollAmount > 0) {
            currentZoom *= zoomFactor;
        } else if (scrollAmount < 0) {
            currentZoom /= zoomFactor;
        }

        return Math.max(1.0, Math.min(100.0, currentZoom));
    }

    /**
    * Lets the user drag the animation pane with the mouse to move the view.
    * Double-clicking empty space puts the view back in the centre.
    */
    private void initPanning() {
        animationPane.setCursor(Cursor.OPEN_HAND);
        
        animationPane.setOnMousePressed(e -> {
            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
            panStartX = panX.get();
            panStartY = panY.get();
            animationPane.setCursor(Cursor.CLOSED_HAND);
        });

        animationPane.setOnMouseDragged(e -> {
           double maxX = animationPane.getWidth() / 2;    // keep the Sun from leaving the pane
           double maxY = animationPane.getHeight() / 2;

           panX.set(Math.max(-maxX, Math.min(maxX, panStartX + e.getSceneX() - dragStartX)));
           panY.set(Math.max(-maxY, Math.min(maxY, panStartY + e.getSceneY() - dragStartY)));
           updateAllPlanetPositions();
        });
        
        animationPane.setOnMouseReleased(e -> animationPane.setCursor(Cursor.OPEN_HAND));

        animationPane.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && e.getTarget() == animationPane) {
                resetView();
            }
        });
    }

    /**
     * Puts the view back in the center. 
     */
   public void resetView() {
       panX.set(0);
       panY.set(0);
       updateAllPlanetPositions();
   }
    
    /**
     * Shows or hides all the planets (not the Sun) at once.
     */
    public void setPlanetsVisible(boolean visible) {
        for (Planet planet : solarSystem.getPlanets()) {
            planet.getShape().setVisible(visible);
        }
        setNamesVisible(namesVisible);      // refresh the name labels
    }

    /**
     * Shows or hides all the orbit lines at once.
     */
    public void setOrbitLinesVisible(boolean visible) {
        orbitLinesVisible.set(visible);
    }

    /**
     * Flags whether Sun gravity is active
     * @param on 
     */
    public void setSunGravity(boolean on) {
        physics.setSunGravityOn(on);
    }

    public SolarSystem getSolarSystem() {
        return solarSystem;
    }

    public double getSimulationTime() {
        return simulationTime;
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
    }
    
    public boolean isRunning() {
        return isRunning;
    }

    /**
     * Adds a custom planet to the solar system. Initializes its orbital
     * velocity, acceleration, trail, visual representation, and name label.
     *
     * @param planet the custom planet to add
     */
    public void addCustomPlanet(Planet planet) {
        solarSystem.addPlanet(planet);
        double distance = Math.hypot(planet.getX(), planet.getY());
        physics.calculateInitialVelocity(planet, distance);
        planet.saveInitialValues();

        physics.calculateAccelerations(solarSystem);

        // add the trail
        Polyline trail = new Polyline();

        trail.setFill(null);
        trail.setStroke(planet.getColor());
        trail.setStrokeWidth(1.5);
        trail.setMouseTransparent(true);
        trail.setManaged(false);

        trail.visibleProperty().bind(
                trailsVisible
                .and(planet.getShape().parentProperty().isNotNull())
                .and(planet.getShape().visibleProperty())
        );

        trails.put(planet, trail);
        trailPoints.put(planet, new ArrayList<>());
        trailElapsedTime.put(planet, 0.0);

        double orbitalPeriod = physics.calculateOrbitalPeriod(planet);

        trailSampleIntervals.put(planet, orbitalPeriod / MAX_TRAIL_POINTS);

        animationPane.getChildren().add(trail);

        planet.getShape().setManaged(false);
        updatePlanetPosition(planet);

        animationPane.getChildren().add(planet.getShape());

        // add planet name
        Text nameText = new Text(planet.getName());

        nameText.setMouseTransparent(true);
        nameText.setManaged(false);
        nameText.setFill(Color.web("#e6ebf8"));
        nameText.setVisible(namesVisible);

        nameText.xProperty().bind(planet.getShape().centerXProperty()
                        .add(planet.getShape().radiusProperty())
                        .add(4)
        );

        nameText.yProperty().bind(planet.getShape().centerYProperty()
                        .subtract(planet.getShape().radiusProperty())
                        .subtract(2)
        );

        nameTexts.put(planet, nameText);
        animationPane.getChildren().add(nameText);
    }


    /**
     * Removes a custom planet from the solar system and the animation pane.
     * Also removes its trail and name label, then recalculates gravitational
     * accelerations for the remaining planets.
     *
     * @param planet the custom planet to remove
     */
    public void removeCustomPlanet(Planet planet) {
        // Removes planet from pane
        animationPane.getChildren().remove(planet.getShape());

        // Removes trail
        Polyline trail = trails.remove(planet);

        if (trail != null) {
            trail.visibleProperty().unbind();
            animationPane.getChildren().remove(trail);
        }

        trailPoints.remove(planet);
        trailElapsedTime.remove(planet);
        trailSampleIntervals.remove(planet);

        // Remove planet name
        Text nameText = nameTexts.remove(planet);

        if (nameText != null) {
            nameText.xProperty().unbind();
            nameText.yProperty().unbind();

            animationPane.getChildren().remove(nameText);
        }

        // Remove from solar system
        solarSystem.removePlanet(planet);

        // Recalculate acceleration
        physics.calculateAccelerations(solarSystem);
    }
}
