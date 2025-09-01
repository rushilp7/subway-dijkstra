import java.util.*;

/**
 * Represents a directed graph where each edge has an associated weight and capacity.
 * Internally, the graph is stored as an adjacency list: an array of hash maps,
 * where graph[u].get(v) returns the Edge from u to v, if it exists.
 */
public class Graph {
    /**
     * Adjacency representation: for each vertex u, graph[u] maps a neighbor v to the Edge (u,v).
     */
    private final HashMap<Integer, Edge>[] graph;

    /**
     * Sum of weights of all edges ever added; can serve as an upper bound
     * on the maximum possible path length in the graph.
     */

    /**
     * Constructs a Graph with the specified number of vertices.
     *
     * @param n the number of vertices in the graph
     * @throws IllegalArgumentException if {@code n <= 0}
     */
    @SuppressWarnings("unchecked")
    public Graph(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException(
                    "Graph cannot be constructed with 0 or less vertices");
        }
        graph = new HashMap[n];
        for (int i = 0; i < n; i++) {
            graph[i] = new HashMap<>();
        }
    }

    /**
     * Returns the number of vertices in the graph.
     *
     * @return the size of the graph (number of vertices)
     */
    public int getSize() {
        return graph.length;
    }

    /**
     * Checks whether there is an edge from vertex {@code u} to vertex {@code v}.
     *
     * @param u the source vertex
     * @param v the destination vertex
     * @return {@code true} if an edge (u,v) exists; {@code false} otherwise
     * @throws IllegalArgumentException if {@code u} or {@code v} is out of range
     */
    public boolean hasEdge(int u, int v) {
        if (u < 0 || u >= graph.length || v < 0 || v >= graph.length) {
            throw new IllegalArgumentException("Vertex does not exist in graph");
        }
        return graph[u].containsKey(v);
    }

    /**
     * Retrieves the {@link Edge} object representing the edge from {@code u} to {@code v}.
     *
     * @param u the source vertex
     * @param v the destination vertex
     * @return the {@code Edge} from u to v
     * @throws NoSuchElementException   if no such edge exists
     * @throws IllegalArgumentException if {@code u} or {@code v} is out of range
     */
    public Edge getEdge(int u, int v) {
        if (hasEdge(u, v)) {
            return graph[u].get(v);
        } else {
            throw new NoSuchElementException(
                    "Edge from " + u + " to " + v + " does not exist");
        }
    }

    /**
     * Adds a directed edge from {@code u} to {@code v} with the given weight and capacity.
     * If an edge already exists, its capacity is increased by {@code capacity} and
     * the method returns {@code false}.
     *
     * @param u        the source vertex
     * @param v        the destination vertex
     * @param weight   the weight (e.g., travel time) of the edge
     * @param capacity the capacity of the edge
     * @return {@code true} if the edge was newly added; {@code false} if the edge already existed
     * @throws IllegalArgumentException if {@code u == v}, or if either vertex is invalid
     */
    public boolean addEdge(int u, int v, int weight, int capacity) {
        if (hasEdge(u, v)) {
            // Edge exists: assume same weight, so just increase capacity
            increaseCapacity(u, v, capacity);
            return false;
        }
        if (u < 0 || u >= graph.length || v < 0 || v >= graph.length) {
            throw new IllegalArgumentException("Vertex does not exist in graph");
        }
        if (u == v) {
            throw new IllegalArgumentException("Vertices " + u + " and " + v + " are equal.");
        }
        graph[u].put(v, new Edge(u, v, weight, capacity));
        return true;
    }

    /**
     * Returns the set of all vertices reachable directly from {@code v}.
     *
     * @param v the vertex whose outgoing neighbors are requested
     * @return a {@code Set<Integer>} of neighbors w such that an edge (v,w) exists
     * @throws IllegalArgumentException if {@code v} is out of range
     */
    public Set<Integer> outNeighbors(int v) {
        if (v < 0 || v >= graph.length) {
            throw new IllegalArgumentException("Vertex does not exist in graph");
        }
        return Collections.unmodifiableSet(graph[v].keySet());
    }

    /**
     * Decreases the capacity of the edge from {@code u} to {@code v} by {@code toSubtract}.
     *
     * @param u          the source vertex
     * @param v          the destination vertex
     * @param toSubtract the amount to subtract from the current capacity
     * @return the old capacity before subtraction
     * @throws IllegalArgumentException if the edge does not exist,
     *                                  if {@code toSubtract} is negative,
     *                                  or if it would make the capacity negative
     */
    public int reduceCapacity(int u, int v, int toSubtract) {
        Edge edge = graph[u].get(v);
        if (edge == null) {
            throw new IllegalArgumentException("Edge does not exist in graph");
        }
        if (toSubtract < 0) {
            throw new IllegalArgumentException("Can't subtract negative");
        }
        if (edge.capacity < toSubtract) {
            throw new IllegalArgumentException("New capacity would be negative");
        }
        int oldCapacity = edge.capacity;
        edge.capacity -= toSubtract;
        return oldCapacity;
    }

    /**
     * Increases the capacity of the edge from {@code u} to {@code v} by {@code toAdd}.
     *
     * @param u     the source vertex
     * @param v     the destination vertex
     * @param toAdd the amount to add to the current capacity
     * @return the old capacity before addition
     * @throws IllegalArgumentException if the edge does not exist
     *                                  or if {@code toAdd} is negative
     */
    public int increaseCapacity(int u, int v, int toAdd) {
        Edge edge = graph[u].get(v);
        if (edge == null) {
            throw new IllegalArgumentException("Edge does not exist in graph");
        }
        if (toAdd < 0) {
            throw new IllegalArgumentException("Can't add negative");
        }
        int oldCapacity = edge.capacity;
        edge.capacity += toAdd;
        return oldCapacity;
    }
}
