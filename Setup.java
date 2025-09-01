import java.util.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalTime;


public class Setup {

    static Map<Integer, String> idxToStop;
    static Map<String, Integer> stopToIdx;
    static List<List<Integer>> paths;
    static Graph graph;
    static List<Order> orders;
    static Map<List<Integer>, Integer> pathToPax;


    /**
     * Reads a GTFS stop_times‑like CSV and builds two maps:
     * index → stopId   (e.g. 0 → "108")
     * stopId → index   (e.g. "108" → 0)
     * We use index because graph on n vertices lists vertices as 0 to n - 1
     * Also instantiates an empty Path -> Int map that maps each
     * path to the number of passengers assigned on that path.
     *
     * @param path path to the CSV (with header line)
     * @return the Graph with stations as vertices and a
     * direct route from station A to B as the edge A -> B
     * @throws IOException if the file can’t be read
     */
    public static Graph generateGraph(String path) {
        idxToStop = new HashMap<>();
        stopToIdx = new HashMap<>();

        try {
            BufferedReader br = new BufferedReader(new FileReader(path));

            // skip header
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                // trip_id,stop_id,arrival_time,departure_time,stop_sequence
                String[] parts = line.split(",", 5);
                if (parts.length < 5) {
                    continue;          // malformed line
                }

                String stopId3 = parts[1].substring(0, 3); // first 3 chars
                if (!stopToIdx.containsKey(stopId3)) {
                    int newIdx = stopToIdx.size();
                    stopToIdx.put(stopId3, newIdx);
                    idxToStop.put(newIdx, stopId3);
                }
            }
            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        Graph graph = new Graph(idxToStop.size());
        String oldLine = "";
        try {
            BufferedReader br = new BufferedReader(new FileReader(path));

            // skip header
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                // trip_id,stop_id,arrival_time,departure_time,stop_sequence
                String[] parts = line.split(",", 5);
                if (parts.length < 5) {
                    continue;          // malformed line
                }
                String[] oldParts = oldLine.split(",", 5);
                if (oldParts[0].equals(parts[0])) { //This means it is the same trip ID
                    LocalTime start = LocalTime.parse(oldParts[3]);  // "HH:mm:ss"
                    LocalTime end = LocalTime.parse(parts[2]);
                    int travelTime = (int) Duration.between(start, end).getSeconds();
                    graph.addEdge(stopToIdx.get(oldParts[1].substring(0, 3)),
                            stopToIdx.get(parts[1].substring(0, 3)), travelTime, 200);
                    //To make it realistic, we want to add capacity based on number of train
                    // cars on trip, but hard to find that
                    //So can just add flat 200 for each trip
                }

                oldLine = line;
            }
            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return graph;
    }

    public Setup(List<Order> orders) {
        graph = generateGraph("/Users/rushilpatel/Downloads/stop_times_filtered.csv");

//        Below code was using debugging

//        StringBuilder sb = new StringBuilder();
//        for (int u = 0; u < graph.getSize(); u++) {
//            for (int v : graph.outNeighbors(u)) {
//                Edge edge = graph.getEdge(u, v);
//                String x = idxToStop.get(edge.getX());
//                String y = idxToStop.get(edge.getY());
//                sb.append("x = ").append(x).append(", y = ").append(y).
//                        append(", Travel Time = ").append(edge.getWeight())
//                        .append(", Capacity = ").append(edge.capacity).append("\n");
//
//            }
//        }
//        System.out.println(sb);

        Setup.orders = orders;
        paths = new LinkedList<>();

        //Runs modified Dijkstra on each of the orders that setup is instantiated with
        for (Order order : orders) {
            dijkstra(order);
        }
        pathToPax = new HashMap<>();

    }


    /**
     * Allows the user to add orders even after Setup has been initialized
     *
     * @return number of passengers that still need to be assigned a train
     * (0 means all passengers were assigned a train)
     */
    public int addOrder(Order order) {
        orders.add(order);
        return dijkstra(order);
    }

    /**
     * @return a list of the paths that passengers have been assigned on as of now
     */
    public List<List<Integer>> getPaths() {
        return paths;
    }


//    public class Dijkstra {
//
////    static class Edge {
////        int to;
////        int from;
////        int dist;
////        int capacity;
////
////        Edge(int from, int to, int dist, int capacity) {
////            this.from = from;
////            this.to = to;
////            this.dist = dist;
////            this.capacity = capacity;
////        }
////    }


    /**
     * This class just stores the details of each "order" : which represents
     * an individual request from the client through GUI, or when instantiating
     * Setup
     */
    public static class Order {
        int from;
        int to;
        int capacity;

        Order(int from, int to, int capacity) {
            this.from = from;
            this.to = to;
            this.capacity = capacity;
        }
    }


    /**
     * This class does most of the algorithmic work of assigning passengers to trains
     * This implementation uses a binary min-heap to efficiently store
     * and update the vertex with the lowest distance value.
     * There is a slight modification to the implementation of Dijkstra's that we learnt in class:
     * Basically, instead of directly returning the shortest path in terms of edge weight, this
     * iterates through the shortest path, finds the "bottleneck" edge i.e. the train route
     * with the lowest capacity, and assigns that number of passengers to every train on the path.
     * It updates the remaining capacities of each train on the path accordingly, and calls Dijkstra
     * for the remaining passengers again recursively if the original order wasn't entirely
     * fulfilled.
     * Additionally, to avoid Stack Overflow, Dijkstra's ignores any edges with 0 remaining capacity
     *
     * @param order represents an individual request by the client.
     * @return remaining number of passengers from that order that still need to be accommodated
     */
    public static int dijkstra(Order order) {
        int source = order.from;
        int[] distance = new int[graph.getSize()];
        Integer[] parent = new Integer[graph.getSize()];
        BinaryMinHeapImpl<Integer, Integer> pq = new BinaryMinHeapImpl<>();

        Edge bottleneck = new Edge(-1, -1, -1, Integer.MAX_VALUE);

        for (int node = 0; node < graph.getSize(); node++) {
            distance[node] = Integer.MAX_VALUE;
            pq.add(Integer.MAX_VALUE, node);
        }
        parent[source] = source;
        distance[source] = 0;
        pq.decreaseKey(source, 0);
        int dest = order.to;

        while (!pq.isEmpty() && pq.peek().getValue() != dest) {
            int u = pq.extractMin().getValue();

            for (int neighbor : graph.outNeighbors(u)) {
                Edge edge = graph.getEdge(u, neighbor);
                if (edge.capacity > 0) {
                    int newDist = distance[u] + edge.weight;
                    if (newDist >= 0 && newDist < distance[edge.y] && pq.containsValue(edge.y)) {
                        distance[edge.y] = newDist;
                        parent[edge.y] = u;
                        pq.decreaseKey(edge.y, newDist);
                    }
                }
            }


        }

        int capacity = order.capacity;

        if (distance[dest] == Integer.MAX_VALUE) {
            return capacity;
        }

        List<Integer> path = new LinkedList<>() {
            @Override
            /**
             * Overriding the toString method of this LinkedList so the path
             * is displayed nicely on the GUI
             */
            public String toString() {
                StringBuilder builder = new StringBuilder();
                Iterator<Integer> it = iterator();
                while (it.hasNext()) {
                    builder.append(idxToStop.get(it.next()) + " -> ");
                }
                return builder.toString().substring(0, builder.toString().length() - 4);
            }
        };
        List<Edge> pathEdges = new LinkedList<>();

        int curr = dest;
        while (parent[curr] != curr) {
            int par = parent[curr];
            path.addFirst(curr);

            Edge edge = graph.getEdge(par, curr);
            if (edge.capacity < bottleneck.capacity) {
                bottleneck = edge;
            }
            pathEdges.addFirst(edge);
            curr = par;
        }
        path.addFirst(source);

        int usedCap = Math.min(bottleneck.capacity, capacity);

        for (Edge edge : pathEdges) {
            graph.reduceCapacity(edge.x, edge.y, usedCap);

        }

        paths.addLast(path);
        pathToPax.put(path, usedCap);

        if (usedCap < capacity) {
            int remainingCap = capacity - usedCap;
            Order newOrder = new Order(source, dest, remainingCap);
            orders.addLast(newOrder);
            return dijkstra(newOrder);
        }

        return 0;
    }


    /**
     * @param idx the index (vertex number in the graph)
     * @return the station ID that's matched with the index
     */
    public static String findStationForIdx(int idx) {
        return idxToStop.get(idx);
    }


    /**
     *
     * @return the number of passengers that were assigned to that path in the graph
     */
    public static Map<List<Integer>, Integer> getPathToPax() {
        return pathToPax;
    }


}





