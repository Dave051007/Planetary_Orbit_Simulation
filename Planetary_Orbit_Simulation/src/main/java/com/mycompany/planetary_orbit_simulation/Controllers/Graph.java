/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.planetary_orbit_simulation.Controllers;

import com.mycompany.planetary_orbit_simulation.Data_Model.Planet;
import com.mycompany.planetary_orbit_simulation.Data_Model.Physics;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;


/**
 *
 * @author Admin
 */
public class Graph {
    private LineChart<Number, Number> velocityGraph;
    private LineChart<Number, Number> accelerationGraph;

    private Physics physics;
    
    public Graph(LineChart<Number, Number> velocityGraph, LineChart<Number, Number> accelerationGraph, Physics physics) {
        this.velocityGraph = velocityGraph;
        this.accelerationGraph = accelerationGraph;
        this.physics = physics;
    }
    
    /**
     * Clears acceleration and velocity graph data
     */
    public void resetGraph() {
        accelerationGraph.getData().clear();
        velocityGraph.getData().clear();
    }
    
  /**
     * Displays the selected planet's velocity and acceleration
     * throughout one complete orbital period.
     * @param planet the selected planet
     * @param orbitalPeriod the planet's orbital period in seconds
     */
    public void displayGraph(Planet planet, double orbitalPeriod) {
        XYChart.Series<Number, Number> velocitySeries = physics.
                calculateVelocityTimeSeries(planet, orbitalPeriod
            );

        XYChart.Series<Number, Number> accelerationSeries = physics.
                calculateAccelerationTimeSeries(planet, orbitalPeriod
            );

        // Set graph titles
        velocitySeries.setName(planet.getName());
        accelerationSeries.setName(planet.getName());

        resetGraph();
        
        velocityGraph.getData().add(velocitySeries);
        accelerationGraph.getData().add(accelerationSeries);
    }
}
