package com.mycompany.planetary_orbit_simulation.Data_Model;

import javafx.scene.chart.XYChart;

public class Physics {
    private final double GRAVITATIONAL_CONSTANT = 6.6743e-11;
    /**
    * Calculates the orbital period (the time it takes for a planet to make a
    * full revolution around the Sun).
    * @param planet the planet that revolves around the Sun
    * @return orbital period in seconds
    */
    public int calculateOrbitalPeriod(Planet planet) {
       double distance = Math.hypot(planet.getX(), planet.getY());

       double sunMass = planet.getSun().getMass();
       double planetMass = planet.getMass();

       double circularSpeed = Math.sqrt(GRAVITATIONAL_CONSTANT * sunMass / distance);
       double speed = circularSpeed * 0.95;

       // calculate semi-major axis of elliptical orbit
       double semiMajorAxis = 1.0 / (2.0 / distance - (speed * speed)
               / (GRAVITATIONAL_CONSTANT * (sunMass + planetMass))
       );

       // calculate orbital period using Kepler's third law
       double orbitalPeriod = 2 * Math.PI * Math.sqrt(Math.pow(semiMajorAxis, 3)
               / (GRAVITATIONAL_CONSTANT * (sunMass + planetMass))
       );

       return (int) orbitalPeriod;
   }

    /**
     * Calculates the orbital acceleration of a planet based on the planet's parameters.
     */
    public void calculateAccelerations(SolarSystem solarSystem) {
        Sun sun = solarSystem.getSun();

        for (Planet planet : solarSystem.getPlanets()) {
            // Sun is at the origin (0, 0)
            double dx = -planet.getX();
            double dy = -planet.getY();

            double distanceSquared = dx * dx + dy * dy;

            if (distanceSquared == 0) {
                planet.setAcceleration(0, 0);
                continue;
            }

            double distance = Math.sqrt(distanceSquared);

            // Calculate gravitational acceleration
            double acceleration = GRAVITATIONAL_CONSTANT
                    * sun.getMass() / distanceSquared;

            // Calculate angle toward the Sun
            double angle = Math.atan2(dy, dx);

            // Calculate X and Y acceleration
            double ax = acceleration * Math.cos(angle);
            double ay = acceleration * Math.sin(angle);

            planet.setAcceleration(ax, ay);
        }
    }

    /**
     * Calculates the planet's initial velocity when a planet is added.
     * @param planet the planet with initial velocity
     * @param orbitalRadius the physical distance of the planet from the Sun
     */
    public void calculateInitialVelocity(Planet planet, double orbitalRadius) {
        double dx = planet.getX();
        double dy = planet.getY();

        double distance = Math.hypot(dx, dy);

        if (distance == 0 || orbitalRadius <= 0) {
            return;
        }

        double circularSpeed = Math.sqrt(
                GRAVITATIONAL_CONSTANT
                * planet.getSun().getMass()
                / distance
        );

        // 95% of circular speed
        double speed = circularSpeed * 0.95;

        double angle = Math.atan2(dy, dx);

        // calculate velocity perpendicular to the x - axis direction
        double vx = speed * Math.cos(angle + Math.PI / 2);
        double vy = speed * Math.sin(angle + Math.PI / 2);

        planet.setVelocity(vx, vy);
    }

    /**
     * Updates the positions and velocities of all planets.
     */
    public void updatePhysics(SolarSystem solarSystem, double dt) {
        if (dt <= 0) {
            return;
        }

        int numberOfPlanets = solarSystem.getPlanets().size();

        // Calculate initial accelerations
        calculateAccelerations(solarSystem);

        // Save initial accelerations
        double[][] oldAccelerations = new double[numberOfPlanets][2];

        for (int i = 0; i < numberOfPlanets; i++) {
            Planet planet = solarSystem.getPlanets().get(i);

            oldAccelerations[i][0] = planet.getAx();
            oldAccelerations[i][1] = planet.getAy();
        }

        // Update all planet positions
        for (Planet planet : solarSystem.getPlanets()) {
            double newX = planet.getX()
                    + planet.getVx() * dt
                    + 0.5 * planet.getAx() * dt * dt;

            double newY = planet.getY()
                    + planet.getVy() * dt
                    + 0.5 * planet.getAy() * dt * dt;

            planet.setPosition(newX, newY);
        }

        // Calculate new accelerations using new positions
        calculateAccelerations(solarSystem);

        // Update all planet velocities
        for (int i = 0; i < numberOfPlanets; i++) {
            Planet planet = solarSystem.getPlanets().get(i);

            double newVx = planet.getVx()
                    + 0.5 * (oldAccelerations[i][0]
                    + planet.getAx()) * dt;

            double newVy = planet.getVy()
                    + 0.5 * (oldAccelerations[i][1]
                    + planet.getAy()) * dt;

            planet.setVelocity(newVx, newVy);
        }
    }
    
    public void setSunGravityOn(boolean on) {
        sunGravityOn = on;

    /**
     * Assigns all the planets an initial speed and acceleration.
     */
    public void initializePlanetsPhysics(SolarSystem solarSystem) {
        for (Planet planet : solarSystem.getPlanets()) {
            
            double orbitalRadius = Math.hypot(
                    planet.getX(),
                    planet.getY()
            );
            
            calculateInitialVelocity(planet, orbitalRadius);
            
            planet.saveInitialValues();
        }

        calculateAccelerations(solarSystem);
    }
}
