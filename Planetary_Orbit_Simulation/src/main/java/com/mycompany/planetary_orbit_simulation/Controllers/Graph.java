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
    
    private double elapsedTime = 0;
    private double orbitalPeriod;

    public Graph(LineChart<Number, Number> velocityGraph, LineChart<Number, Number> accelerationGraph, double orbitalPeriod) {
        this.velocityGraph = velocityGraph;
        this.accelerationGraph = accelerationGraph;
        this.orbitalPeriod = orbitalPeriod;
        
        velocitySeries = new XYChart.Series<>();
        accelerationSeries = new XYChart.Series<>();
        
        velocityGraph.getData().clear();
        accelerationGraph.getData().clear();
        
        velocityGraph.getData().add(velocitySeries);
        accelerationGraph.getData().add(accelerationSeries);
    }
    
    public void updateGraphs(Planet planet, double dt) {
        elapsedTime += dt;

        if (elapsedTime >= orbitalPeriod) {     // reset graph after one full revolution
            elapsedTime = elapsedTime - orbitalPeriod;      // keep track of time even when graph is disabled   
            velocitySeries.getData().clear();
            accelerationSeries.getData().clear();
        }

        double vx = planet.getVx();
        double vy = planet.getVy();

        double velocity = Math.hypot(vx, vy);

        double ax = planet.getAx();
        double ay = planet.getAy();

        double acceleration = Math.hypot(ax, ay);

        velocitySeries.getData().add(new XYChart.Data<>(elapsedTime, velocity));
        accelerationSeries.getData().add(new XYChart.Data<>(elapsedTime, acceleration));
    }
    
    public void resetGraph() {
        accelerationSeries.getData().clear();
        velocitySeries.getData().clear();
        elapsedTime = 0;
    }
}
