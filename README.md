# Planetary Orbit Simulation

## Description

The **Planetary Orbit Simulation** is an interactive 2D model that allows users to explore the movement of the eight planets in our solar system. The project combines concepts from astronomy and physics to demonstrate planetary motion, orbital trajectories, gravitational forces, and the relationship between a planet's position, velocity, and acceleration.

## Main Features

1. **Planetary Orbit Simulation** – Visualizes the movement of the eight planets orbiting the Sun in a 2D environment.

2. **Realistic Physics** – Applies Newton's law of universal gravitation to calculate gravitational acceleration, velocity, and planetary motion.

3. **Adjustable Simulation Speed** – Allows users to increase or decrease the simulation speed.

4. **Play, Pause, and Reset Controls** – Allows users to start, pause, resume, and reset the simulation to its initial state.

5. **Orbital Trajectories** – Displays the orbital paths of planets, allowing users to observe their movement around the Sun.

6. **Zoom and Pan Controls** – Allows users to zoom in, zoom out, and navigate around the simulation.

7. **Planet Information** – Displays information about individual planets, including their mass, orbital radius, velocity, and other properties.

8. **Planet Visibility Controls** – Allows users to show or hide individual planets.

9. **Planet Names and Labels** – Allows users to display or hide planet names for easier identification.

10. **Interactive Settings** – Provides options to customize the simulation, including gravitational settings and orbital trail visibility.

11. **Data Visualization** – Uses graphs to illustrate changes in planetary properties, such as velocity and acceleration, over time.

12. **Custom Planet Creation** – Allows users to create and add custom planets by specifying their name, mass, distance from the Sun, and color.

13. **Interactive Navigation** – Allows users to click and drag the animation pane to move around and adjust their view of the simulation.

## Objective

Our goal is to encourage interest in astronomy and planetary science by providing an interactive way to explore our solar system. Whether users are beginners or already familiar with astronomy, the simulation allows them to observe planetary movements, experiment with different settings, and develop a better understanding of how planets orbit the Sun and how gravity influences their motion.

## Repository

**GitHub:** [Planetary Orbit Simulation](https://github.com/Dave051007/Planetary_Orbit_Simulation)

**Developers:** [Dave051007](https://github.com/Dave051007) / [Leo](https://github.com/Lewl07)

## Team Member Contributions

### Dave

- **Animation Control** – Implemented the animation logic, including the Start, Pause, Resume, and Reset functionalities.
- **Simulation Speed** – Developed the functionality for adjusting the animation speed.
- **Custom Planet Management** – Implemented the functionality to add and remove custom planets from the simulation.
- **Physics Implementation** – Developed the physics calculations using mathematical formulas, including gravitational acceleration, initial velocity, and planetary motion.
- **Data Model** – Created the `SolarSystem`, `Planet`, and `Sun` classes to represent and manage the main components of the simulation.
- **Graph Implementation** – Developed the graphs displaying planetary data, including retrieving the necessary data and implementing the moving vertical marker to track the planets' progress throughout their orbits.

### Leo

- **Orbital Paths** – Implemented the visualization of planetary orbital paths.
- **Planet Visibility Controls** – Developed the checkboxes that allow users to show or hide individual planets.
- **Planetary Trails** – Implemented the functionality to display planetary movement trails.
- **Planet Names and Labels** – Developed the functionality to show or hide planet names.
- **Zoom and Panning** – Implemented zooming, panning, and click-and-drag controls to navigate around the simulation.
- **Testing** – Performed testing to identify issues and verify the functionality of the application.
- **Application Design** – Designed the application's interface and styling using CSS.
- **Planet Images** – Integrated images to visually represent the planets and improve the overall appearance of the simulation.

## How to Run the Application

### Requirements
- JDK 17
- Apache NetBeans IDE (recommended)
- Maven (included with Apache NetBeans)

### Steps (Using Apache NetBeans)
1. Download or clone the repository from GitHub.
2. Extract the ZIP file if you downloaded the project.
3. Open Apache NetBeans.
4. Select **File → Open Project**.
5. Locate and open the `Planetary_Orbit_Simulation` project folder.
7. Right-click the project and select **Clean and Build**.
8. After the build completes successfully, right-click the project and select **Run**.
9. The application should launch.
