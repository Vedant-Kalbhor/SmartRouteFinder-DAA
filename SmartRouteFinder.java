import java.util.*;

/**
 * Smart Route Finder using Dijkstra's Algorithm
 * This implementation demonstrates finding the shortest path in a weighted graph
 * 
 * Time Complexity: O((V + E) log V) with Min-Heap
 * Space Complexity: O(V + E)
 */

class RouteNode {
    String name;
    int distance;
    
    public RouteNode(String name, int distance) {
        this.name = name;
        this.distance = distance;
    }
}

class Graph {
    private Map<String, List<RouteEdge>> adjacencyList;
    private Set<String> allNodes;
    
    public Graph() {
        adjacencyList = new HashMap<>();
        allNodes = new HashSet<>();
    }
    
    /**
     * Add a node to the graph
     */
    public void addNode(String nodeName) {
        if (!adjacencyList.containsKey(nodeName)) {
            adjacencyList.put(nodeName, new ArrayList<>());
            allNodes.add(nodeName);
        }
    }
    
    /**
     * Add an edge between two nodes with given weight (bidirectional)
     */
    public void addEdge(String source, String destination, int weight) {
        addNode(source);
        addNode(destination);
        
        adjacencyList.get(source).add(new RouteEdge(destination, weight));
        // For undirected graph, add reverse edge
        adjacencyList.get(destination).add(new RouteEdge(source, weight));
    }
    
    /**
     * Add a directed edge
     */
    public void addDirectedEdge(String source, String destination, int weight) {
        addNode(source);
        addNode(destination);
        adjacencyList.get(source).add(new RouteEdge(destination, weight));
    }
    
    /**
     * Dijkstra's Algorithm - Find shortest path from source to all nodes
     */
    public DijkstraResult dijkstra(String source) {
        if (!adjacencyList.containsKey(source)) {
            throw new IllegalArgumentException("Source node not found in graph");
        }
        
        // Initialize distances
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previousNode = new HashMap<>();
        Set<String> visited = new HashSet<>();
        
        for (String node : allNodes) {
            distances.put(node, Integer.MAX_VALUE);
            previousNode.put(node, null);
        }
        distances.put(source, 0);
        
        // Priority Queue: (distance, node)
        PriorityQueue<RouteNode> minHeap = new PriorityQueue<>(
            Comparator.comparingInt(a -> a.distance)
        );
        minHeap.offer(new RouteNode(source, 0));
        
        int visitedCount = 0;
        
        while (!minHeap.isEmpty()) {
            RouteNode current = minHeap.poll();
            
            // Skip if already visited
            if (visited.contains(current.name)) {
                continue;
            }
            
            visited.add(current.name);
            visitedCount++;
            
            // Skip if current distance is outdated
            if (current.distance > distances.get(current.name)) {
                continue;
            }
            
            // Update neighbors
            for (RouteEdge edge : adjacencyList.get(current.name)) {
                String neighbor = edge.destination;
                
                // Prevent integer overflow
                int currentDist = distances.get(current.name);
                if (currentDist == Integer.MAX_VALUE) continue;
                
                int newDistance = currentDist + edge.weight;
                
                // Relax edge
                if (newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    previousNode.put(neighbor, current.name);
                    minHeap.offer(new RouteNode(neighbor, newDistance));
                }
            }
        }
        
        return new DijkstraResult(distances, previousNode, source, visitedCount);
    }
    
    /**
     * Find shortest path between two specific nodes
     */
    public Path findShortestPath(String source, String destination) {
        DijkstraResult result = dijkstra(source);
        
        if (result.getDistance(destination) == Integer.MAX_VALUE) {
            return new Path(new ArrayList<>(), Integer.MAX_VALUE);
        }
        
        // Reconstruct path
        List<String> path = new ArrayList<>();
        String current = destination;
        
        while (current != null) {
            path.add(0, current);
            current = result.getPreviousNode(current);
        }
        
        return new Path(path, result.getDistance(destination));
    }
    
    /**
     * Get all distances from source
     */
    public Map<String, Integer> getAllDistances(String source) {
        return dijkstra(source).getDistances();
    }
    
    public int getNodeCount() {
        return allNodes.size();
    }
    
    public int getEdgeCount() {
        int totalEdges = 0;
        for (List<RouteEdge> edges : adjacencyList.values()) {
            totalEdges += edges.size();
        }
        // If the graph is mostly undirected (built using addEdge), 
        // we might want to return totalEdges / 2. 
        // But for a general graph representation, total directed edges is safer.
        return totalEdges;
    }
}

class RouteEdge {
    String destination;
    int weight;
    
    public RouteEdge(String destination, int weight) {
        this.destination = destination;
        this.weight = weight;
    }
}

class DijkstraResult {
    private Map<String, Integer> distances;
    private Map<String, String> previousNodes;
    private String source;
    private int visitedCount;
    
    public DijkstraResult(Map<String, Integer> distances, Map<String, String> previousNodes,
                         String source, int visitedCount) {
        this.distances = new HashMap<>(distances);
        this.previousNodes = new HashMap<>(previousNodes);
        this.source = source;
        this.visitedCount = visitedCount;
    }
    
    public int getDistance(String node) {
        return distances.getOrDefault(node, Integer.MAX_VALUE);
    }
    
    public String getPreviousNode(String node) {
        return previousNodes.get(node);
    }
    
    public Map<String, Integer> getDistances() {
        return new HashMap<>(distances);
    }
    
    public String getSource() {
        return source;
    }
    
    public int getVisitedCount() {
        return visitedCount;
    }
}

class Path {
    private List<String> nodes;
    private int totalDistance;
    
    public Path(List<String> nodes, int totalDistance) {
        this.nodes = nodes;
        this.totalDistance = totalDistance;
    }
    
    public List<String> getNodes() {
        return new ArrayList<>(nodes);
    }
    
    public int getTotalDistance() {
        return totalDistance;
    }
    
    @Override
    public String toString() {
        if (nodes.isEmpty()) {
            return "No path found";
        }
        return String.join(" → ", nodes) + " (Distance: " + totalDistance + ")";
    }
}

public class SmartRouteFinder {
    
    /**
     * Example 1: City Navigation
     */
    public static void demonstrateCityNavigation() {
        System.out.println("========== CITY NAVIGATION EXAMPLE ==========\n");
        
        Graph cityGraph = new Graph();
        
        // Add cities (nodes)
        String[] cities = {"A", "B", "C", "D", "E", "F"};
        for (String city : cities) {
            cityGraph.addNode(city);
        }
        
        // Add roads (edges) with distances in km
        cityGraph.addEdge("A", "B", 4);
        cityGraph.addEdge("A", "C", 2);
        cityGraph.addEdge("B", "C", 1);
        cityGraph.addEdge("B", "D", 5);
        cityGraph.addEdge("C", "D", 8);
        cityGraph.addEdge("C", "E", 10);
        cityGraph.addEdge("D", "E", 2);
        cityGraph.addEdge("D", "F", 6);
        cityGraph.addEdge("E", "F", 3);
        
        System.out.println("Graph: " + cityGraph.getNodeCount() + " cities, " 
            + cityGraph.getEdgeCount() + " roads\n");
        
        // Find shortest path from A to F
        Path path = cityGraph.findShortestPath("A", "F");
        System.out.println("Shortest Path from A to F:");
        System.out.println("Route: " + path.toString());
        System.out.println("Path: " + path.getNodes());
        System.out.println("Total Distance: " + path.getTotalDistance() + " km\n");
    }
    
    /**
     * Example 2: Network Routing
     */
    public static void demonstrateNetworkRouting() {
        System.out.println("========== NETWORK ROUTING EXAMPLE ==========\n");
        
        Graph network = new Graph();
        
        // Add servers
        String[] servers = {"Server1", "Server2", "Server3", "Server4", "Server5"};
        for (String server : servers) {
            network.addNode(server);
        }
        
        // Add network links with latency (ms)
        network.addEdge("Server1", "Server2", 10);
        network.addEdge("Server1", "Server3", 25);
        network.addEdge("Server2", "Server3", 5);
        network.addEdge("Server2", "Server4", 15);
        network.addEdge("Server3", "Server4", 8);
        network.addEdge("Server3", "Server5", 20);
        network.addEdge("Server4", "Server5", 12);
        
        // Find optimal route
        Path optimalRoute = network.findShortestPath("Server1", "Server5");
        System.out.println("Optimal Network Route from Server1 to Server5:");
        System.out.println("Route: " + optimalRoute.toString());
        System.out.println("Latency: " + optimalRoute.getTotalDistance() + " ms\n");
        
        // Show distances from Server1 to all other servers
        System.out.println("Latencies from Server1 to all other servers:");
        Map<String, Integer> allDistances = network.getAllDistances("Server1");
        allDistances.forEach((server, distance) -> 
            System.out.println("  " + server + ": " + distance + " ms")
        );
        System.out.println();
    }
    
    /**
     * Example 3: Ride-Sharing Route Optimization
     */
    public static void demonstrateRideSharingRoutes() {
        System.out.println("========== RIDE-SHARING ROUTE OPTIMIZATION ==========\n");
        
        Graph locationGraph = new Graph();
        
        // Add locations
        String[] locations = {"Office", "Home", "Mall", "Park", "Station", "Airport"};
        for (String loc : locations) {
            locationGraph.addNode(loc);
        }
        
        // Add routes with time in minutes
        locationGraph.addEdge("Office", "Home", 15);
        locationGraph.addEdge("Office", "Station", 20);
        locationGraph.addEdge("Home", "Park", 10);
        locationGraph.addEdge("Home", "Station", 25);
        locationGraph.addEdge("Station", "Airport", 30);
        locationGraph.addEdge("Park", "Mall", 8);
        locationGraph.addEdge("Mall", "Airport", 35);
        
        // Calculate fastest routes for different rides
        String[] testPairs = {
            "Office", "Airport",
            "Home", "Airport",
            "Park", "Station"
        };
        
        for (int i = 0; i < testPairs.length; i += 2) {
            Path route = locationGraph.findShortestPath(testPairs[i], testPairs[i+1]);
            System.out.println("Route from " + testPairs[i] + " to " + testPairs[i+1] + ":");
            System.out.println("  " + route.toString());
        }
        System.out.println();
    }
    
    /**
     * Performance analysis
     */
    public static void performanceAnalysis() {
        System.out.println("========== PERFORMANCE ANALYSIS ==========\n");
        
        Graph graph = new Graph();
        
        // Create a larger graph for testing
        int nodeCount = 100;
        System.out.println("Creating graph with " + nodeCount + " nodes...");
        
        for (int i = 0; i < nodeCount; i++) {
            graph.addNode("Node" + i);
        }
        
        // Add random edges
        Random rand = new Random(42);
        for (int i = 0; i < nodeCount - 1; i++) {
            int connections = rand.nextInt(5) + 1;
            for (int j = 0; j < connections; j++) {
                int target = rand.nextInt(nodeCount);
                if (target != i) {
                    int weight = rand.nextInt(100) + 1;
                    graph.addEdge("Node" + i, "Node" + target, weight);
                }
            }
        }
        
        System.out.println("Nodes: " + graph.getNodeCount());
        System.out.println("Edges: " + graph.getEdgeCount());
        
        // Measure execution time
        long startTime = System.nanoTime();
        DijkstraResult result = graph.dijkstra("Node0");
        long endTime = System.nanoTime();
        
        double executionTime = (endTime - startTime) / 1_000_000.0; // Convert to ms
        
        System.out.println("\nDijkstra's Algorithm Performance:");
        System.out.println("  Visited nodes: " + result.getVisitedCount());
        System.out.println("  Execution time: " + String.format("%.4f", executionTime) + " ms");
        System.out.println("  Time per node: " + String.format("%.4f", executionTime / result.getVisitedCount()) + " ms");
        System.out.println();
    }
    
    public static void main(String[] args) {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║     SMART ROUTE FINDER - DIJKSTRA ALGORITHM DEMO            ║");
        System.out.println("║     Design & Analysis of Algorithms (CSUA32233)             ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
        
        // Run demonstrations
        demonstrateCityNavigation();
        demonstrateNetworkRouting();
        demonstrateRideSharingRoutes();
        performanceAnalysis();
        
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║              DEMO COMPLETED SUCCESSFULLY                     ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
    }
}
