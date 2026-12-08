
package com.mycompany.planetary_orbit_simulation.Controllers;

import com.mycompany.planetary_orbit_simulation.Data_Model.Planet;
import com.mycompany.planetary_orbit_simulation.Data_Model.SolarSystem;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.paint.Color;

public class CustomPlanetController {
    private static final int MAX_PLANETS = 5;
    private static final double DEFAULT_MASS = 5.972e24;

    private SolarSystem solarSystem;
    private AnimationController animationController;
    private ListView<String> customPlanetsList;
    private Button addButton;
    private Button removeButton;

    public CustomPlanetController(SolarSystem solarSystem, AnimationController animationController, ListView<String> customPlanetsList, Button addButton, Button removeButton) {
        this.solarSystem = solarSystem;
        this.animationController = animationController;
        this.customPlanetsList = customPlanetsList;
        this.addButton = addButton;
        this.removeButton = removeButton;

        updateButtons();
    }
    
    // Add a custom planet
    public boolean addPlanet(String name, double distance, double radius, Color color) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }

        if (customPlanetsList.getItems().size() >= MAX_PLANETS) {
            updateButtons();
            return false;
        }

        if (solarSystem.getPlanet(name.trim()) != null) {
            return false;
        }

        Planet planet = new Planet(
                name.trim(),
                DEFAULT_MASS,
                distance,
                0,
                radius,
                color
        );

        animationController.addCustomPlanet(planet);
        customPlanetsList.getItems().add(planet.getName());
        updateButtons();
        return true;
    }

    // Remove the last planet added
    public Planet removeLastPlanet() {
        if (customPlanetsList.getItems().isEmpty()) {
            updateButtons();
            return null;
        }

        int lastIndex = customPlanetsList.getItems().size() - 1;

        String name = customPlanetsList.getItems().get(lastIndex);

        Planet planet = solarSystem.getPlanet(name);

        if (planet != null) {
            animationController.removeCustomPlanet(planet);
        }

        customPlanetsList.getItems().remove(lastIndex);
        updateButtons();
        return planet;
    }
    
    // Enable or disable buttons
    private void updateButtons() {
        addButton.setDisable(customPlanetsList.getItems().size() >= MAX_PLANETS);

        removeButton.setDisable(customPlanetsList.getItems().isEmpty());
    }
}
