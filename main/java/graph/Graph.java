package graph;

import java.util.Map;
import java.util.Set;

/**
 * A mutable weighted directed graph with labeled vertices.
 * Vertices have distinct labels of immutable type L.
 * Edges are directed and have a positive weight (int). A missing edge is
 * treated as having weight 0.
 *
 * @param <L> type of vertex labels; must be immutable and usable in hash sets/maps
 */
public interface Graph<L> {

    /** @return a new empty graph with String vertex labels */
    public static Graph<String> empty() {
        return new ConcreteEdgesGraph();
    }

    /**
     * Add a vertex to this graph.
     *
     * @param vertex label for the new vertex
     * @return true if this graph did not already include a vertex with that label
     */
    public boolean add(L vertex);

    /**
     * Add, change, or remove a weighted directed edge in this graph.
     * If weight is nonzero, add an edge or update its weight (adding the
     * vertices first if they are not present). If weight is zero, remove the
     * edge if it exists (vertices are left in place).
     *
     * @param source label of the source vertex
     * @param target label of the target vertex
     * @param weight non-negative weight of the edge
     * @return the previous weight of the edge, or zero if there was no such edge
     * @throws IllegalArgumentException if weight is negative
     */
    public int set(L source, L target, int weight);

    /**
     * Remove a vertex from this graph, along with all edges to and from it.
     *
     * @param vertex label of the vertex to remove
     * @return true if this graph included a vertex with that label
     */
    public boolean remove(L vertex);

    /** @return an unmodifiable view of the set of vertex labels in this graph */
    public Set<L> vertices();

    /**
     * @param target a label
     * @return a map of the vertices that have directed edges to target;
     *         key = source label, value = edge weight (always nonzero).
     *         Empty if target is not in the graph.
     */
    public Map<L, Integer> sources(L target);

    /**
     * @param source a label
     * @return a map of the vertices that are targets of edges from source;
     *         key = target label, value = edge weight (always nonzero).
     *         Empty if source is not in the graph.
     */
    public Map<L, Integer> targets(L source);
}
