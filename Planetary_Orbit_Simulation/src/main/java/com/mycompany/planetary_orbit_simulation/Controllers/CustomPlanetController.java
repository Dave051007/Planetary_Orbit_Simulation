
package com.mycompany.planetary_orbit_simulation.Controllers;

import com.mycompany.planetary_orbit_simulation.Data_Model.Planet;
import com.mycompany.planetary_orbit_simulation.Data_Model.SolarSystem;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.paint.Color;

/**
 * Controls the creation and removal of custom planets.
 * Manages the custom planet list and updates the add and remove buttons
 * based on the number of planets in the solar system.
 *
 * @author Dave
 */
public class CustomPlanetController {
    private static final int MAX_PLANETS = 5;
    private static final double DEFAULT_MASS = 5.972e24;

    private SolarSystem solarSystem;
    private AnimationController animationController;
    private ListView<String> customPlanetsList;
    private Button addButton;
    private Button removeButton;

    /**
     * Creates custom planet controller object and initializes its references
     * to the solar system, animation controller, list, and buttons.
     *
     * @param solarSystem the solar system that stores the planets
     * @param animationController the controller that manages planetary animation and nodes inside animation pane
     * @param customPlanetsList the list displaying the names of custom planets
     * @param addButton the button used to add custom planets
     * @param removeButton the button used to remove the last custom planet
     */
    public CustomPlanetController(SolarSystem solarSystem, AnimationController animationController, ListView<String> customPlanetsList, Button addButton, Button removeButton) {
        this.solarSystem = solarSystem;
        this.animationController = animationController;
        this.customPlanetsList = customPlanetsList;
        this.addButton = addButton;
        this.removeButton = removeButton;

        updateButtons();
    }
    
    /**
     * Creates and adds a custom planet to the solar system.
     * Checks that the name is valid, that the maximum planet limit
     * has not been reached, and that the name is not already in use.
     * Updates the animation pane and custom planet list after adding.
     *
     * @param name the name of the custom planet
     * @param distance the initial distance from the Sun in meters
     * @param radius the radius of the planet's displayed shape
     * @param color the display color of the planet
     * @return true if the planet was successfully added, false otherwise
     */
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

    /**
     * Removes the most recently added custom planet from the solar system.
     * Updates the animation pane, custom planet list, and button states.
     *
     * @return the removed planet, or null if the list is empty
     */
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
    
    /**
     * The add button is disabled when the maximum number of custom planets
     * has been reached, and the remove button is disabled when the list is empty.
     */
    private void updateButtons() {
        addButton.setDisable(customPlanetsList.getItems().size() >= MAX_PLANETS);

        removeButton.setDisable(customPlanetsList.getItems().isEmpty());
    }
}
