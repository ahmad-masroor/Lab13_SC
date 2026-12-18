package graph;

import java.util.*;

/**
 * An implementation of Graph&lt;String&gt; that stores a set of vertices and a
 * list of Edge objects.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertex labels
    //   are the elements of vertices and which has, for each Edge e in edges,
    //   a directed edge e.getSource() -> e.getTarget() with weight e.getWeight().
    // Representation invariant:
    //   - vertices and edges are non-null, and vertices contains no null
    //   - every edge's source and target are in vertices
    //   - every edge has weight > 0
    //   - no two edges share the same (source, target) pair
    // Safety from rep exposure:
    //   - vertices and edges are private and final
    //   - Edge is immutable; Strings are immutable
    //   - vertices() returns an unmodifiable view; sources()/targets() return
    //     freshly-built maps, never the rep itself

    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        if (vertices == null || edges == null) {
            throw new IllegalStateException("null rep");
        }
        Set<String> seenPairs = new HashSet<>();
        for (String v : vertices) {
            if (v == null) throw new IllegalStateException("null vertex");
        }
        for (Edge e : edges) {
            if (!vertices.contains(e.getSource()) || !vertices.contains(e.getTarget())) {
                throw new IllegalStateException("edge with unknown vertex: " + e);
            }
            if (e.getWeight() <= 0) {
                throw new IllegalStateException("non-positive weight: " + e);
            }
            if (!seenPairs.add(e.getSource() + "\u0000" + e.getTarget())) {
                throw new IllegalStateException("duplicate edge: " + e);
            }
        }
    }

    @Override
    public boolean add(String vertex) {
        Objects.requireNonNull(vertex, "vertex must not be null");
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(target, "target must not be null");
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative");
        }
        int previous = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                it.remove();
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(vertices);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public String toString() {
        List<String> sortedVertices = new ArrayList<>(vertices);
        Collections.sort(sortedVertices);
        List<String> edgeStrings = new ArrayList<>();
        for (Edge e : edges) {
            edgeStrings.add(e.toString());
        }
        Collections.sort(edgeStrings);
        return "Vertices: " + sortedVertices + "; Edges: " + edgeStrings;
    }
}

/**
 * An immutable weighted directed edge between two String-labeled vertices.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = a directed edge source -> target with the given weight
    // Representation invariant:
    //   source and target are non-null; weight >= 0
    // Safety from rep exposure:
    //   all fields are private, final, and of immutable types (String, int)

    /**
     * @throws IllegalArgumentException if source or target is null or weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        if (source == null || target == null || weight < 0) {
            throw new IllegalStateException("rep invariant violated");
        }
    }

    public String getSource() { return source; }

    public String getTarget() { return target; }

    public int getWeight() { return weight; }

    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
