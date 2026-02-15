# Fraud Detection

This project is a complete solution that can detect and visualize fraudulent nodes in a social network. It is a web application that uses a Spring Boot backend to compute graph algorithm processing and a TypeScript-based frontend to render the graph using WebGL, which is a high-performance rendering technology.

## System Architecture

### Backend Specifications

The project is written in Java 21 and utilizes the Spring Boot framework. The system has a custom implementation of the adjacency list to store the graph data, which is memory-efficient. The system has the following components:

*   **Graph Engine**: The graph processing component, which is used to manage the vertices and edges of the graph. The graph is directed and weighted.
*   **Analysis Controller**: The component is a RESTful controller that has a parameterized endpoint to receive dynamic inputs from the user, such as the number of PageRank iterations, decay factor, and threshold value.
*   **Data Transformation**: The component is used to transform the graph data from the graph processing component to a custom Data Transfer Object (DTO).

### Frontend Specifications

The project is written using Vite and TypeScript, and it utilizes the Sigma.js and Graphology ecosystem.
*   **Rendering Engine**: It utilizes WebGL to achieve high frame rates and render thousands of edges.
*   **Layout Algorithm**: It employs the Force Atlas 2 algorithm, which positions the nodes based on physical attraction and repulsion forces, making clusters and hubs easily identifiable.
*   **Dynamic Controls**: It has a dedicated control system that allows the user to input the file path and algorithm variables, eliminating the need to reboot the system.

## Installation and Deployment

### Prerequisites

*   Java Development Kit (JDK) 21 or later
*   Gradle 8.10
*   Node.js and npm

### Backend Setup

1.  Start by opening the project using the IntelliJ IDEA IDE.
2.  Verify that the Gradle wrapper is set to version 8.10.
3.  Run the GraphApplication class. The server will start and listen at http://localhost:8080.
### Frontend Setup

1. Change to the web project directory.
2. Install the required packages: `npm install`.
3. Start the development server: `npm run dev`.
4. The interface will be accessible through the URL provided in the terminal, usually `http://localhost:5173`.

## Operation Guide

1. Enter the absolute system path for the text file containing the edge list in the "File Path" input box.
2. Enter the required parameters for the PageRank algorithm.
    * **Iterations**: The number of times the ranking will be propagated.
    * **Decay Factor**: The damping factor for the random jump probability.
    * **Threshold**: The sensitivity threshold for marking the node suspicious.
3. Choose the mode for the fraud detection. The manual mode allows for the input of specific IDs, while the automatic mode will use the Top-K ranks computed by the algorithm.
4. Click "Run Analysis" to start the backend computation and update the visual graph.

## Data Format Requirements

The system requires the input data to be in the standard edge list format. Lines with symbols such as `#` at the start are ignored. The rest of the lines should be edges represented as pairs of integers.
```text
1 1 2
3 4 1
4 1 2
.
.
.
100 32 1
```

