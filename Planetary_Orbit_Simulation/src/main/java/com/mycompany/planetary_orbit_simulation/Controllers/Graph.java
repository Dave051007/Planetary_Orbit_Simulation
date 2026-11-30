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

    public Graph(LineChart<Number, Number> velocityGraph, LineChart<Number, Number> accelerationGraph, XYChart.Series<Number, Number> velocitySeries, XYChart.Series<Number, Number> accelerationSeries) {
        this.velocityGraph = velocityGraph;
        this.accelerationGraph = accelerationGraph;
        this.velocitySeries = velocitySeries;
        this.accelerationSeries = accelerationSeries;
        
        this.velocityGraph.getData().add(velocitySeries);
        this.accelerationGraph.getData().add(accelerationSeries);
    }
    
    public void updateVelocityGraph(Planet planet) {
        
    }
    
    public void updateAccelerationGraph(Planet planet) {
        
    }
    
    public void updateGraphs (Planet planet) {
        updateVelocityGraph(planet);
        updateAccelerationGraph(planet);
    }
}
