/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.planetary_orbit_simulation.Controllers;

import com.mycompany.planetary_orbit_simulation.Data_Model.Planet;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;


/**
 *
 * @author Admin
 */
public class Graph {
    private LineChart<Number, Number> velocityGraph;
    private LineChart<Number, Number> accelerationGraph;

    private XYChart.Series<Number, Number> velocitySeries;
    private XYChart.Series<Number, Number> accelerationSeries;
    
    public void updateVelocityGraph(Planet planet) {
        
    }
    
    public void updateAccelerationGraph(Planet planet) {
        
    }
    
    public void updateGraphs (Planet planet) {
        updateVelocityGraph(planet);
        updateAccelerationGraph(planet);
    }
}
