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
    
    private XYChart.Series<Number, Number> velocityLineSeries;
    private XYChart.Series<Number, Number> accelerationLineSeries;

    private Physics physics;
    
    private double orbitalPeriod;
    private double velocityMin;
    private double velocityMax;
    private double accelerationMin;
    private double accelerationMax;
    
    private final double GRAVITATIONAL_CONSTANT = 6.6743e-11;
    
    public Graph(LineChart<Number, Number> velocityGraph, LineChart<Number, Number> accelerationGraph) {
        this.velocityGraph = velocityGraph;
        this.accelerationGraph = accelerationGraph;
    }
    
    /**
     * Clears acceleration and velocity graph data
     */
    public void resetGraph() {
        accelerationGraph.getData().clear();
        velocityGraph.getData().clear();
        
        velocityLineSeries = null;
        accelerationLineSeries = null;
    }
    
  /**
     * Displays the selected planet's velocity and acceleration
     * throughout one complete orbital period.
     * @param planet the selected planet
     * @param orbitalPeriod the planet's orbital period in seconds
     */
    public void displayGraph(Planet planet, double orbitalPeriod) {
        this.orbitalPeriod = orbitalPeriod;
        
        XYChart.Series<Number, Number> velocitySeries =
                calculateVelocityTimeSeries(planet, orbitalPeriod
            );

        XYChart.Series<Number, Number> accelerationSeries =
                calculateAccelerationTimeSeries(planet, orbitalPeriod
            );
        
        resetGraph();

        // Calculate the vertical limits of each graph
       velocityMin = getMinimum(velocitySeries);
       velocityMax = getMaximum(velocitySeries);

       accelerationMin = getMinimum(accelerationSeries);
       accelerationMax = getMaximum(accelerationSeries);

       // Create vertical line indicator series
       velocityLineSeries = createVerticalLineSeries(velocityMin, velocityMax);
       accelerationLineSeries = createVerticalLineSeries(accelerationMin, accelerationMax);
       
       // Set graph titles
       velocitySeries.setName(null);
       accelerationSeries.setName(planet.getName());
        
       velocityGraph.getData().add(velocitySeries);
       velocityGraph.getData().add(velocityLineSeries);
       
       accelerationGraph.getData().add(accelerationSeries);
       accelerationGraph.getData().add(accelerationLineSeries);
    }
    
        /**
     * Calculates the planet's velocity throughout one complete orbital period.
     * @param planet the planet being simulated
     * @param orbitalPeriod the time required for one complete orbit (seconds)
     * @return an XY series containing time(h) (x) and velocity (y) in km/h
     */
    public XYChart.Series<Number, Number> calculateVelocityTimeSeries(Planet planet, double orbitalPeriod) {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();

        if (orbitalPeriod <= 0) {
            return series;
        }

        double x = planet.getStartX();
        double y = planet.getStartY();

        double vx = planet.getStartVx();
        double vy = planet.getStartVy();

        double sunMass = planet.getSun().getMass();
        
        // Divide the orbital period into 1000 intervals
        int numberOfSteps = 1000;
        double dt = orbitalPeriod / numberOfSteps;

        double distance = Math.hypot(x, y);

        double ax = -GRAVITATIONAL_CONSTANT * sunMass * x / Math.pow(distance, 3);
        double ay = -GRAVITATIONAL_CONSTANT * sunMass * y / Math.pow(distance, 3);

        series.getData().add(new XYChart.Data<>(0, Math.hypot(vx, vy) * 3.6));

        // Calculate velocity for each 1000 intervals
        for (int i = 1; i <= numberOfSteps; i++) {
            double newX = x + vx * dt + 0.5 * ax * dt * dt;
            double newY = y + vy * dt + 0.5 * ay * dt * dt;

            double newDistance = Math.hypot(newX, newY);

            double newAx = -GRAVITATIONAL_CONSTANT * sunMass * newX / Math.pow(newDistance, 3);
            double newAy = -GRAVITATIONAL_CONSTANT * sunMass * newY / Math.pow(newDistance, 3);

            vx += 0.5 * (ax + newAx) * dt;
            vy += 0.5 * (ay + newAy) * dt;

            x = newX;
            y = newY;
            ax = newAx;
            ay = newAy;

            double speed = Math.hypot(vx, vy) * 3.6;

            // Convert time from seconds to hours
            double time = (i * dt) / 3600.0;
            
            series.getData().add(new XYChart.Data<>(time, speed));
        }

        return series;
    }
    
        /**
     * Calculates the planet's acceleration throughout one complete orbital period.
     * @param planet the planet being simulated
     * @param orbitalPeriod the time required for one complete orbit (seconds)
     * @return an XY series containing time(h)(x) and acceleration (y) in km/h^2
     */
    public XYChart.Series<Number, Number> calculateAccelerationTimeSeries(Planet planet, double orbitalPeriod) {
        XYChart.Series<Number, Number> series =new XYChart.Series<>();

        if (orbitalPeriod <= 0) {
            return series;
        }

        double x = planet.getStartX();
        double y = planet.getStartY();

        double vx = planet.getStartVx();
        double vy = planet.getStartVy();

        double sunMass = planet.getSun().getMass();

        // Divide the orbital period into 1000 intervals
        int numberOfSteps = 1000;
        double dt = orbitalPeriod / numberOfSteps;

        double distance = Math.hypot(x, y);

        double ax = -GRAVITATIONAL_CONSTANT * sunMass * x / Math.pow(distance, 3);
        double ay = -GRAVITATIONAL_CONSTANT * sunMass * y / Math.pow(distance, 3);

        // add data in km/h^2 -> by multiplying 12960
        series.getData().add(new XYChart.Data<>(0, Math.hypot(ax, ay) * 12960));

        // Calculate acceleration per interval
        for (int i = 1; i <= numberOfSteps; i++) {
            double newX = x + vx * dt + 0.5 * ax * dt * dt;
            double newY = y + vy * dt + 0.5 * ay * dt * dt;

            double newDistance = Math.hypot(newX, newY);

            double newAx = -GRAVITATIONAL_CONSTANT * sunMass * newX / Math.pow(newDistance, 3);

            double newAy = -GRAVITATIONAL_CONSTANT * sunMass * newY / Math.pow(newDistance, 3);

            vx += 0.5 * (ax + newAx) * dt;
            vy += 0.5 * (ay + newAy) * dt;

            x = newX;
            y = newY;
            ax = newAx;
            ay = newAy;

            double acceleration = Math.hypot(ax, ay) * 12960;
            
            // covert time from seconds to hours
            double time = (i * dt) / 3600.0;

            series.getData().add(new XYChart.Data<>(time, acceleration));
        }

        return series;
    }
    
    /**
    * Creates a vertical line spanning the specified minimum and
    * maximum Y-axis values, initially positioned at X = 0.
    * @param min the minimum Y-coordinate of the line
    * @param max the maximum Y-coordinate of the line
    * @return the a series containing two data points connected to form a vertical line
    */
    private XYChart.Series<Number, Number> createVerticalLineSeries(double min, double max) {
        XYChart.Series<Number, Number> verticalLine = new XYChart.Series<>();

        verticalLine.setName("");

        verticalLine.getData().add(new XYChart.Data<>(0, min));
        verticalLine.getData().add(new XYChart.Data<>(0, max));

        return verticalLine;
    }
    
    /**
    * Finds the smallest Y-coordinate value in the given data series.
    * @param series the data series to examine
    * @return the minimum Y-coordinate value
    */
    private double getMinimum(XYChart.Series<Number, Number> series) {
        double min = Double.MAX_VALUE;

        for (XYChart.Data<Number, Number> point : series.getData()) {
            min = Math.min(min, point.getYValue().doubleValue());
        }

        return min;
    }

    /**
    * Finds the largest Y-coordinate value in the given data series.
    * @param series the data series to examine
    * @return the maximum Y-coordinate value
    */
    private double getMaximum(XYChart.Series<Number, Number> series) {
        double max = -Double.MAX_VALUE;

        for (XYChart.Data<Number, Number> point : series.getData()) {
            max = Math.max(max, point.getYValue().doubleValue());
        }

        return max;
    }
    
    /**
    * Updates the vertical marker lines on the velocity and acceleration graphs
    * to indicate the planet's current simulation time. The marker positions
    * repeat after each complete orbit and are converted from seconds to hours.
    * @param simulationTimeSeconds the elapsed simulation time in seconds
    */
    public void updateCurrentPosition(double simulationTimeSeconds) {
        if (orbitalPeriod <= 0 || velocityLineSeries == null
                || accelerationLineSeries == null) {
            return;
        }

        // Repeat the graph after one complete orbit
        double currentTime = simulationTimeSeconds % orbitalPeriod;

        // Convert simulation time from seconds to hours
        double timeHours = currentTime / 3600.0;

        // Update velocity Line
        velocityLineSeries.getData().clear();

        velocityLineSeries.getData().add(
                new XYChart.Data<>(timeHours, velocityMin)
        );

        velocityLineSeries.getData().add(
                new XYChart.Data<>(timeHours, velocityMax)
        );

        // Update acceleration line
        accelerationLineSeries.getData().clear();

        accelerationLineSeries.getData().add(
                new XYChart.Data<>(timeHours, accelerationMin)
        );

        accelerationLineSeries.getData().add(
                new XYChart.Data<>(timeHours, accelerationMax)
        );
    }
}
