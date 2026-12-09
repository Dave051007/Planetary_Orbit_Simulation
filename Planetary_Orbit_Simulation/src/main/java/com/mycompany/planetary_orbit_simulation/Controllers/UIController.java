package com.mycompany.planetary_orbit_simulation.Controllers;

import com.mycompany.planetary_orbit_simulation.Data_Model.Physics;
import com.mycompany.planetary_orbit_simulation.Data_Model.Planet;
import com.mycompany.planetary_orbit_simulation.Data_Model.SolarSystem;
import com.mycompany.planetary_orbit_simulation.Data_Model.Sun;
import java.util.Random;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.LineChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import javafx.scene.input.ScrollEvent;
import javafx.scene.shape.Circle;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

/**
 * Controls the main user interface of the planetary orbit simulation.
 * 
 * Handles user interactions, connects the interface to the animation,
 * physics, graph, and custom planet controllers, and updates the planet
 * information displayed on screen. Listeners for nodes.
 *
 * @author Leo
 */
public class UIController {
    
    @FXML private Pane animationAreaPane;
    @FXML private Pane rootPane;
    
    // Celestial Bodies
    @FXML private CheckBox sunCb;    
    @FXML private CheckBox mercuryCb;
    @FXML private CheckBox venusCb;
    @FXML private CheckBox earthCb;
    @FXML private CheckBox marsCb;
    @FXML private CheckBox jupiterCb;
    @FXML private CheckBox saturnCb;
    @FXML private CheckBox uranusCb;
    @FXML private CheckBox neptuneCb;

    // Planet Parameters
    @FXML private Label planetNameLbl;
    @FXML private Label massLbl;
    @FXML private Label positionLbl;
    @FXML private Label velocityLbl;
    @FXML private Label accelerationLbl;
    @FXML private Label distanceSunLbl;    
    
     // Simulation Settings
    @FXML private Label speedLbl;
    @FXML private Slider speedSlider;
    @FXML private CheckBox planetsShowCb;
    @FXML private CheckBox planetNamesShowCb;
    @FXML private CheckBox trailsShowCb;
    @FXML private CheckBox orbitLinesShowCb;
    
     // Control bar
    @FXML private Label zoomLbl;
    @FXML private Slider zoomSlider;
    @FXML private Button startBtn;
    @FXML private Button pauseBtn;
    @FXML private Button resetBtn;
    @FXML private Button minBtn;
    @FXML private Button plusBtn;
    
    // Custom Planet panel
    @FXML private Circle colorBlue;
    @FXML private Circle colorOrange;
    @FXML private Circle colorPurple;
    @FXML private Circle colorYellow;
    @FXML private Button addButton;
    @FXML private Button removeButton;
    @FXML private Label customDistanceLbl;
    @FXML private Slider customDistanceSlider;
    @FXML private TextField customName;
    @FXML private Button customPlanetBtn;
    @FXML private ListView<String> customPlanetsList;
    @FXML private Label customRadiusLabel;
    @FXML private Slider customRadiusSlider;
    @FXML private Pane customPlanetPane;
    @FXML private TitledPane rightTitledPane;
    
    // Orbit Line Legend
    @FXML private VBox orbitLegendBox;
    
    // Graphs
    @FXML private LineChart<Number, Number> accelerationGraph;
    @FXML private LineChart<Number, Number> velocityGraph;
    @FXML private Label planetNameLabelGraph;
    @FXML private Pane graphPane;
    
    private boolean showingCustomPlanet = false;
    
    private AnimationController animationController;
    private Graph graph;
    private Physics physics;
    private CustomPlanetController customPlanetController;
    
    private Color selectedCustomColor = Color.BLUE;
    private Planet selectedPlanet;
    private boolean sunSelected = false;  
    private boolean graphsLocked = false;
    
    // Background music
    private MediaPlayer backgroundMusic;
    @FXML private Button musicBtn;

    /**
     * Initializes the main interface and connects its components to the
     * animation, graph, physics, and custom planet controllers.
     *
     * Sets up binders and event listeners , checkboxes, sliders, planet selection,
     * graph display, background stars, and background music. 
     */
    public void initialize() {
        addStarBackground();
        playBackgroundMusic();
        animationController = new AnimationController(animationAreaPane);

        // Custom planet code
        customPlanetController = new CustomPlanetController(
            animationController.getSolarSystem(),
            animationController,
            customPlanetsList,
            addButton,
            removeButton
        );
        
        selectedCustomColor = (Color) colorBlue.getFill();
        colorBlue.setOnMouseClicked(e ->
                selectedCustomColor = (Color) colorBlue.getFill()
        );

        colorOrange.setOnMouseClicked(e ->
                selectedCustomColor = (Color) colorOrange.getFill()
        );

        colorPurple.setOnMouseClicked(e ->
                selectedCustomColor = (Color) colorPurple.getFill()
        );

        colorYellow.setOnMouseClicked(e ->
                selectedCustomColor = (Color) colorYellow.getFill()
        );
        
        // Zoom function
        zoomLbl.textProperty().bind(
                zoomSlider.valueProperty().asString("Zoom (%.0fx)"));
        
        zoomSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setZoom(newValue.doubleValue());
        });
        
        zoomSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            double zoomValue = newValue.doubleValue();
            animationController.setZoom(zoomValue);
            zoomLbl.setText(String.format("%.1fx", zoomValue));
        });
        
        // Animation speed function
        speedLbl.textProperty().bind(speedSlider.valueProperty().
                asString("Simulation Speed (%.0fx)"));
        
        speedSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setAnimationSpeed((double) newValue);
        }); 
        
        // Graph
        physics = new Physics();
        
        graph = new Graph(
                velocityGraph,
                accelerationGraph
        );
        
        animationController.setGraph(graph);
        
        minBtn.setOnAction(e -> {
            if (zoomSlider.getValue() > zoomSlider.getMin()) {
                zoomSlider.setValue(zoomSlider.getValue() - 1);
            }
        });
        
        plusBtn.setOnAction(e -> {
            if (zoomSlider.getValue() < zoomSlider.getMax()) {
                zoomSlider.setValue(zoomSlider.getValue() + 1);
            }
        });
        
        // Show planets checbox listener
        planetsShowCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setPlanetsVisible(newValue);
        });
        
        // Show planet name checkbox listener
        planetNamesShowCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setNamesVisible(newValue);
        });
        
        // Show trails checkbox listener
        trailsShowCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setTrailsVisible(newValue);
        });
        
        // Show orbit lines checkbox listener
        orbitLinesShowCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setOrbitLinesVisible(newValue);
        });
        
        // Make body visible checkbox listeners
        sunCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setBodyVisible(
                    animationController.getSolarSystem().getSun().getShape(),
                    newValue
            );
            
            animationController.setSunGravity(newValue);
            
            if (graphsLocked) {
                return;
            }
            
            // Before starting or while paused: graphs can be enabled/disabled
            // During animation: unchecking the Sun locks the graphs
            if (!newValue && animationController.isRunning()) {
                graphsLocked = true;
            }
            
            graph.setGraphsEnabled(newValue);
        });

        mercuryCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setBodyVisible(
                    animationController.getSolarSystem().getPlanet("Mercury").getShape(),
                    newValue
            );
        });

        venusCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setBodyVisible(
                    animationController.getSolarSystem().getPlanet("Venus").getShape(),
                    newValue
            );
        });

        earthCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setBodyVisible(
                    animationController.getSolarSystem().getPlanet("Earth").getShape(),
                    newValue
            );
        });
        
        marsCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setBodyVisible(
                    animationController.getSolarSystem().getPlanet("Mars").getShape(),
                    newValue
            );
        });
        
        jupiterCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setBodyVisible(
                    animationController.getSolarSystem().getPlanet("Jupiter").getShape(),
                    newValue
            );
        });
        
        saturnCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setBodyVisible(
                    animationController.getSolarSystem().getPlanet("Saturn").getShape(),
                    newValue
            );
        });
        
        uranusCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setBodyVisible(
                    animationController.getSolarSystem().getPlanet("Uranus").getShape(),
                    newValue
            );
        });
        
        neptuneCb.selectedProperty().addListener((obs, oldValue, newValue) -> {
            animationController.setBodyVisible(
                    animationController.getSolarSystem().getPlanet("Neptune").getShape(),
                    newValue
            );
        });
        
        // Sync the pane with the checkboxes' initial state
        // The Sun, Mercury, Venus, Earth, and Mars are on AnimationPane by default
        SolarSystem system = animationController.getSolarSystem();
        
        // Orbit Line Legend
        for (Planet planet : system.getPlanets()) {
            Line swatch = new Line(0, 0, 24, 0);
            swatch.setStroke(planet.getColor().deriveColor(0, 1, 1, 0.7));  // same color as the orbit
            swatch.setStrokeWidth(3);

            HBox row = new HBox(8, swatch, new Label(planet.getName()));
            row.setAlignment(Pos.CENTER_LEFT);
            row.visibleProperty().bind(planet.getShape().parentProperty().isNotNull()); // follows planet checkbox
            row.managedProperty().bind(row.visibleProperty());                          // no gaps
            orbitLegendBox.getChildren().add(row);
        }
        
        orbitLegendBox.visibleProperty().bind(orbitLinesShowCb.selectedProperty());     // follows "Show orbit lines"
        
        animationController.setBodyVisible(system.getSun().getShape(), sunCb.isSelected());
        animationController.setBodyVisible(system.getPlanet("Mercury").getShape(), mercuryCb.isSelected());
        animationController.setBodyVisible(system.getPlanet("Venus").getShape(), venusCb.isSelected());
        animationController.setBodyVisible(system.getPlanet("Earth").getShape(), earthCb.isSelected());
        animationController.setBodyVisible(system.getPlanet("Mars").getShape(), marsCb.isSelected());
        animationController.setBodyVisible(system.getPlanet("Jupiter").getShape(), jupiterCb.isSelected());
        animationController.setBodyVisible(system.getPlanet("Saturn").getShape(), saturnCb.isSelected());
        animationController.setBodyVisible(system.getPlanet("Uranus").getShape(), uranusCb.isSelected());
        animationController.setBodyVisible(system.getPlanet("Neptune").getShape(), neptuneCb.isSelected());
        
        // Planets are visible by default as well as their orbit lines
        animationController.setPlanetsVisible(planetsShowCb.isSelected());
        animationController.setOrbitLinesVisible(orbitLinesShowCb.isSelected());
        
        // Let the labels wrap inside the narrow panel
        for (Label lbl : new Label[] {planetNameLbl, massLbl, positionLbl,
                velocityLbl, accelerationLbl, distanceSunLbl}) {
            lbl.setWrapText(true);
            lbl.setPrefHeight(Label.USE_COMPUTED_SIZE);  // let height grow with the text
            lbl.setMinHeight(Label.USE_PREF_SIZE);       // never squash the wrapped lines
        }

        // Click any planet to show its info and its graphs
        for (Planet planet : system.getPlanets()) {
            double orbitalPeriod = physics.calculateOrbitalPeriod(planet);

            planet.getShape().setCursor(Cursor.HAND);
            planet.getShape().setOnMouseClicked(e -> {
                if (!e.isStillSincePress()) {
                    return;         // it was a drag, not a click
                }
                selectPlanet(planet);
                
                if (graphsLocked) {
                    graph.resetGraph();
                    return;
                }
                
                graph.displayGraph(planet, orbitalPeriod);
                planetNameLabelGraph.setText(planet.getName());
                graph.updateCurrentPosition(animationController.getSimulationTime());
            });
        }

        // Click the Sun to show its info
        system.getSun().getShape().setCursor(Cursor.HAND);
        system.getSun().getShape().setOnMouseClicked(e -> {
            if (e.isStillSincePress()) {
                selectSun();
            }
        });

        selectPlanet(system.getPlanet("Earth"));   // default selection

        // Refresh the info panel 10 times per second
        Timeline infoRefresh = new Timeline(
                new KeyFrame(Duration.millis(100), e -> refreshPlanetInfo()));
        infoRefresh.setCycleCount(Timeline.INDEFINITE);
        infoRefresh.play();        
        
        // Initial panel settings
        showingCustomPlanet = false;

        graphPane.setVisible(true);
        graphPane.setManaged(true);

        customPlanetPane.setVisible(false);
        customPlanetPane.setManaged(false);

    }
    
    /**
     * Makes a planet the body shown in the Planet Parameters panel.
     * Clears any previous selection, outlines the planet in white,
     * and refreshes the panel immediately.
     *
     * @param planet the planet to select; if null, nothing is selected
     */
    private void selectPlanet(Planet planet) {
        clearSelection();
        selectedPlanet = planet;
        if (selectedPlanet != null) {
            selectedPlanet.getShape().setStroke(Color.WHITE);
        }
        
        refreshPlanetInfo();
    }

     /**
     * Makes the Sun the body shown in the Planet Parameters panel.
     * Clears any previous selection, outlines the Sun in white,
     * and refreshes the panel immediately.
     */
    private void selectSun() {
        clearSelection();
        sunSelected = true;
        animationController.getSolarSystem().getSun().getShape().setStroke(Color.WHITE);
        refreshPlanetInfo();
    }

     /**
     * Deselects whichever body is currently selected.
     * Removes the white outline from the selected planet and from the Sun,
     * then resets selectedPlanet to null and sunSelected to false. Called at
     * the start of selectPlanet(planet) and selectSun() so only one body is
     * highlighted at a time.
     */
    private void clearSelection() {
        if (selectedPlanet != null) {
            selectedPlanet.getShape().setStroke(null);
        }
        animationController.getSolarSystem().getSun().getShape().setStroke(null);
        selectedPlanet = null;
        sunSelected = false;
    }

    /**
     * The Sun is fixed at the origin in the simulation, so its position,
     * acceleration and distance are shown as zero. Its velocity is the
     * real-life value (about 230 km/s around the Milky Way's center), shown
     * for realism only and not used by the physics code.
     */
    
    private void refreshPlanetInfo() {
        if (sunSelected) {
            Sun sun = animationController.getSolarSystem().getSun();
            planetNameLbl.setText("Name: Sun");
            massLbl.setText(String.format("Mass (kg): %.4e", sun.getMass()));
            positionLbl.setText("Position (x,y) km: (0, 0) (origin)");
            velocityLbl.setText(String.format("Velocity (km/s): ~%.0f (around galaxy)",
                    230.0)); // Sun galactic speed 230.0 km/s
            accelerationLbl.setText("Acceleration (km/s²): 0");
            distanceSunLbl.setText("Distance from Sun (km): 0");
            return;
        }

        if (selectedPlanet == null) {
            return;
        }

        Planet p = selectedPlanet;
        double dxKm = (p.getX() - p.getSun().getSunX()) / 1000.0;
        double dyKm = (p.getY() - p.getSun().getSunY()) / 1000.0;
        double speedKmS = Math.hypot(p.getVx(), p.getVy()) / 1000.0;
        double accKmS2 = Math.hypot(p.getAx(), p.getAy()) / 1000.0;

        planetNameLbl.setText("Name: " + p.getName());
        massLbl.setText(String.format("Mass (kg): %.4e", p.getMass()));
        positionLbl.setText(String.format("Position (x,y) km: (%.3e, %.3e)", dxKm, dyKm));
        velocityLbl.setText(String.format("Velocity (km/s): %.2f", speedKmS));
        accelerationLbl.setText(String.format("Acceleration (km/s²): %.3e", accKmS2));
        distanceSunLbl.setText(String.format("Distance from Sun (km): %.4e", Math.hypot(dxKm, dyKm)));
    }
    
    /**
     * Starts the planetary simulation.
     * @param event the action event triggered by the start button
     */
    @FXML
    void startMotion(ActionEvent event) { 
        animationController.startAnimation();
    
        // checks whether the Sun is unchecked
        if (!sunCb.isSelected()) {
            graphsLocked = true;
            graph.setGraphsEnabled(false);
        }

        pauseBtn.setDisable(false);
        startBtn.setDisable(true);
        resetBtn.setDisable(false);
    }
    
    /**
     * Pauses or resumes the planetary simulation.
     * @param event the action event triggered by the pause button
     */
    @FXML
    void pauseAnimation(ActionEvent event) {
        animationController.pauseAnimation(pauseBtn);
        
        // if the animation has resumed while the Sun is unchecked,
        // permanently disable the graphs until reset.
        if (animationController.isRunning() && !sunCb.isSelected()) {
            graphsLocked = true;
            graph.setGraphsEnabled(false);
        }
    }
    
    /**
     * Resets the planetary simulation and restores the initial interface
     * settings, including the graph controls and Sun gravity.
     * @param event the action event triggered by the reset button
     */
    @FXML
    void resetAnimation(ActionEvent event) {
        animationController.resetAnimation(planetNameLabelGraph);
        pauseBtn.setDisable(true);
        startBtn.setDisable(false);
        resetBtn.setDisable(true);
        
        graphsLocked = false;
        
        sunCb.setSelected(true);
        animationController.setSunGravity(true);
        
        graph.setGraphsEnabled(true);   
    }
    
    /** Draws a fixed field of faint stars behind the whole window. */
    private void addStarBackground() {
        Canvas stars = new Canvas();
        stars.setManaged(false);
        stars.setMouseTransparent(true);
        stars.widthProperty().bind(rootPane.widthProperty());
        stars.heightProperty().bind(rootPane.heightProperty());
        rootPane.getChildren().add(0, stars);        // index 0 = behind everything

        Random rng = new Random(7);
        double[][] star = new double[280][5];       // x%, y%, size, brightness, tint
        for (double[] s : star) {
            s[0] = rng.nextDouble();
            s[1] = rng.nextDouble();
            s[2] = rng.nextDouble() < 0.08 ? 1.3 + rng.nextDouble() : 0.4 + rng.nextDouble() * 0.8;
            s[3] = 0.25 + rng.nextDouble() * 0.75;
            s[4] = rng.nextInt(3);
        }

        Runnable draw = () -> {
            GraphicsContext g = stars.getGraphicsContext2D();
            double w = stars.getWidth();
            double h = stars.getHeight();
            g.clearRect(0, 0, w, h);
            for (double[] s : star) {
                double a = s[3];
                g.setFill(s[4] == 0 ? Color.color(1, 1, 1, a)
                        : s[4] == 1 ? Color.color(0.75, 0.85, 1, a)
                        : Color.color(1, 0.93, 0.8, a));
                g.fillOval(s[0] * w, s[1] * h, s[2] * 2, s[2] * 2);
            }
        };
        stars.widthProperty().addListener(o -> draw.run());
        stars.heightProperty().addListener(o -> draw.run());
    }
    
    private void playBackgroundMusic() {
    URL resource = getClass().getResource(
        "/com/mycompany/planetary_orbit_simulation/music/background.mp3"
    );

    if (resource == null) {
        System.out.println("Music file not found!");
        return;
    }

    Media media = new Media(resource.toExternalForm());

    backgroundMusic = new MediaPlayer(media);
    backgroundMusic.setCycleCount(MediaPlayer.INDEFINITE);
    backgroundMusic.setVolume(0.25);
    backgroundMusic.play();
    }
    
    @FXML
    private void toggleBackgroundMusic() {
        if (backgroundMusic == null) {
            return;
        }

        if (backgroundMusic.getStatus() == MediaPlayer.Status.PLAYING) {
            backgroundMusic.pause();
            musicBtn.setText("♫ Music: Off");
        } else {
            backgroundMusic.play();
            musicBtn.setText("♫ Music: On");
        }
    }

    /**
     * Switches between the graph panel and the custom planet panel.
     *
     * Updates the visibility and managed properties of both panels and
     * changes the button and titled pane labels.
     *
     * @param event the action event triggered by the panel switch button
     */
    @FXML
    void displayCustomPlanetSettings(ActionEvent event) {
        showingCustomPlanet = !showingCustomPlanet;

        graphPane.setVisible(!showingCustomPlanet);
        graphPane.setManaged(!showingCustomPlanet);

        customPlanetPane.setVisible(showingCustomPlanet);
        customPlanetPane.setManaged(showingCustomPlanet);
        
        if (showingCustomPlanet) {
            customPlanetBtn.setText("Graphs");
            rightTitledPane.setText("Custom Planet");
        } else {
            customPlanetBtn.setText("Custom Planet");
            rightTitledPane.setText("Graphs");
        }
    }
    
    /**
     * Creates a custom planet using the name, distance, radius, and color
     * selected by the user.
     *
     * Adds the planet to the simulation, allows it to be selected, and
     * displays its graphs when clicked.
     *
     * @param event the action event triggered by the add planet button
     */
    @FXML
    void addCustomPlanet(ActionEvent event) {
        String name = customName.getText().trim();

        double distance = customDistanceSlider.getValue();
        double radius = customRadiusSlider.getValue();

        boolean added = customPlanetController.addPlanet(
                name,
                distance,
                radius,
                selectedCustomColor
        );

        if (!added) {
            return;
        }

        // Get the newly added planet
        Planet planet = animationController.getSolarSystem().getPlanet(name);

        // Allow clicking the custom planet
        planet.getShape().setCursor(Cursor.HAND);

        // Graphs
        planet.getShape().setOnMouseClicked(e -> {
            selectPlanet(planet);

            if (graphsLocked) {
                graph.resetGraph();
                return;
            }

            double orbitalPeriod = physics.calculateOrbitalPeriod(planet);
            graph.displayGraph(planet, orbitalPeriod);
            planetNameLabelGraph.setText(planet.getName());
            graph.updateCurrentPosition(
                    animationController.getSimulationTime()
            );
        });

        customName.clear();
    }
    
    
    /**
     * Removes the most recently added custom planet.
     * Clears the selection and graph data if the removed planet was selected.
     * @param event the action event triggered by the remove planet button
     */
    @FXML
    void removeCustomPlanet(ActionEvent event) {
        Planet removedPlanet = customPlanetController.removeLastPlanet();

        if (removedPlanet == null) {
            return;
        }

        // Clear selection if the removed planet was selected
        if (selectedPlanet == removedPlanet) {
            clearSelection();
            graph.resetGraph();
            planetNameLabelGraph.setText("");
        }
    }
    
    /**
     * Handles mouse wheel scrolling to adjust the simulation zoom.
     * Updates the zoom slider using the new zoom value.
     * @param event the scroll event containing the mouse wheel movement
     */
    @FXML
    void mouseWheelZoom(ScrollEvent event) {
        double newZoom = animationController.mouseWheelZoom(event.getDeltaY(), zoomSlider.getValue());
        zoomSlider.setValue(newZoom);
    }
    
    /**
    * Makes all children of a pane visible or invisible.
    * Also updates their managed property to prevent empty spaces.
    * @param pane the pane containing the children
    * @param visible true to show children, false to hide them
    */
   private void setPaneChildrenVisible(Pane pane, boolean visible) {
       for (javafx.scene.Node node : pane.getChildren()) {
           node.setVisible(visible);
           node.setManaged(visible);
       }
   }
}