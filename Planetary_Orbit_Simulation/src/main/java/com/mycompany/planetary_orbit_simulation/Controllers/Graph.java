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

//    public Graph(LineChart<Number, Number> velocityGraph, LineChart<Number, Number> accelerationGraph, double orbitalPeriod) {
//        this.velocityGraph = velocityGraph;
//        this.accelerationGraph = accelerationGraph;
//        this.orbitalPeriod = orbitalPeriod;
//        
//        velocitySeries = new XYChart.Series<>();
//        accelerationSeries = new XYChart.Series<>();
//    }
//    
//    /**
//     * Change graphs data according to time
//     * @param planet planet with velocity and acceleration data
//     * @param dt elapsed time
//     */
//    public void updateGraphs(Planet planet, double dt) {
//        elapsedTime += dt;
//
//        if (elapsedTime >= orbitalPeriod) {     // reset graph after one full revolution
//            elapsedTime = elapsedTime - orbitalPeriod;      // keep track of time even when graph is disabled   
//            resetGraph();
//        }
//
//        double vx = planet.getVx();
//        double vy = planet.getVy();
//
//        double velocity = Math.hypot(vx, vy);
//
//        double ax = planet.getAx();
//        double ay = planet.getAy();
//
//        double acceleration = Math.hypot(ax, ay);
//
//        velocitySeries.getData().add(new XYChart.Data<>(elapsedTime, velocity));
//        accelerationSeries.getData().add(new XYChart.Data<>(elapsedTime, acceleration));
//    }
//    
//    /**
//     * Clears acceleration and velocity graph data
//     */
//    public void resetGraph() {
//        accelerationSeries.getData().clear();
//        velocitySeries.getData().clear();
//        elapsedTime = 0;
//    }
//    
//    /**
//     * Shows the 
//     */
//    public void displayGraph() {
//        velocityGraph.getData().clear();
//        accelerationGraph.getData().clear();
//
//        velocityGraph.getData().add(velocitySeries);
//        accelerationGraph.getData().add(accelerationSeries);
//    }
}
