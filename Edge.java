public class Edge implements Comparable {
    final int x;
    final int y;
    final int weight;
    int capacity;

    /**
     * Instantiates an edge
     * @param x source vertex of the edge
     * @param y destination vertex of the edge
     * @param weight travel time in seconds on that route
     * @param capacity number of passengers that the train can fit in addition
     *                 to the ones it currently has.
     *                 Basically equal to number of remaining seats on the train.
     */
    public Edge(int x, int y, int weight, int capacity) {
        this.x = x;
        this.y = y;
        this.weight = weight;
        this.capacity = capacity;
    }


    /**
     * Compares this edge to another edge for ordering by weight in descending order.
     * <p>
     * This implementation returns a negative integer, zero, or a positive integer
     * as this edge’s weight is greater than, equal to, or less than the other edge’s weight,
     * so that heavier edges sort before lighter ones.
     * </p>
     *
     * @param o the object to be compared with this edge; must be an {@code Edge}
     * @return a negative integer if this edge’s weight is greater than the specified edge’s weight,
     *         zero if the weights are equal,
     *         or a positive integer if this edge’s weight is less than the specified edge’s weight
     * @throws ClassCastException if the specified object is not an {@code Edge}
     */
    @Override
    public int compareTo(Object o) {
        Edge e = (Edge) o;
        if (this.weight == e.weight) {
            return 0;
        }
        if (this.weight < e.weight) {
            return 1;
        }
        return -1;
    }

}
