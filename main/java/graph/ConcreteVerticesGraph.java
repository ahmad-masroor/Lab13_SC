package graph;

import java.util.*;

/**
 * An implementation of Graph&lt;String&gt; that stores a list of mutable Vertex
 * objects, each holding its own outgoing edges.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertex labels are the
    //   labels of the Vertex objects in vertices, and which has an edge
    //   u -> v with weight w iff the Vertex labeled u has v -> w in its targets.
    // Representation invariant:
    //   - vertices is non-null and contains no null element
    //   - no two Vertex objects have the same label
    //   - every target label of every Vertex is the label of some Vertex in vertices
    // Safety from rep exposure:
    //   - vertices is private and final; Vertex objects are never returned
    //   - vertices() returns a fresh unmodifiable set of Strings (immutable)
    //   - sources()/targets() return fresh maps

    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        if (vertices == null) throw new IllegalStateException("null rep");
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            if (v == null) throw new IllegalStateException("null vertex");
            if (!labels.add(v.getLabel())) {
                throw new IllegalStateException("duplicate label: " + v.getLabel());
            }
        }
        for (Vertex v : vertices) {
            for (String t : v.getTargets().keySet()) {
                if (!labels.contains(t)) {
                    throw new IllegalStateException("dangling edge target: " + t);
                }
            }
        }
    }

    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) return v;
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        Objects.requireNonNull(vertex, "vertex must not be null");
        if (find(vertex) != null) return false;
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(target, "target must not be null");
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative");
        }
        int previous;
        if (weight == 0) {
            Vertex s = find(source);
            previous = (s == null) ? 0 : s.removeTarget(target);
        } else {
            add(source);
            add(target);
            previous = find(source).setTarget(target, weight);
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex toRemove = find(vertex);
        if (toRemove == null) return false;
        vertices.remove(toRemove);
        for (Vertex v : vertices) {
            v.removeTarget(vertex);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) labels.add(v.getLabel());
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) result.put(v.getLabel(), w);
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        return (v == null) ? new HashMap<>() : v.getTargets();
    }

    @Override
    public String toString() {
        List<Vertex> sorted = new ArrayList<>(vertices);
        sorted.sort(Comparator.comparing(Vertex::getLabel));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) sb.append("; ");
            sb.append(sorted.get(i));
        }
        return "Graph{" + sb + "}";
    }
}

/**
 * A mutable vertex holding its label and its outgoing weighted edges.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = a vertex named label with an outgoing edge to each
    //   key t of targets, having weight targets.get(t)
    // Representation invariant:
    //   label is non-null; targets has no null keys and all values > 0
    // Safety from rep exposure:
    //   label is an immutable final String; targets is private and getTargets()
    //   returns a defensive copy

    public Vertex(String label) {
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        if (label == null) throw new IllegalStateException("null label");
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            if (e.getKey() == null || e.getValue() == null || e.getValue() <= 0) {
                throw new IllegalStateException("bad target entry: " + e);
            }
        }
    }

    public String getLabel() { return label; }

    /** @return a copy of the outgoing edges (target label -> weight) */
    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    /** Set outgoing edge weight (must be > 0); @return previous weight or 0 */
    public int setTarget(String target, int weight) {
        if (weight <= 0) throw new IllegalArgumentException("weight must be positive");
        Integer prev = targets.put(target, weight);
        checkRep();
        return prev == null ? 0 : prev;
    }

    /** Remove outgoing edge; @return previous weight or 0 */
    public int removeTarget(String target) {
        Integer prev = targets.remove(target);
        checkRep();
        return prev == null ? 0 : prev;
    }

    @Override
    public String toString() {
        List<String> parts = new ArrayList<>();
        for (String t : new TreeSet<>(targets.keySet())) {
            parts.add(label + " -> " + t + " (" + targets.get(t) + ")");
        }
        return label + (parts.isEmpty() ? "" : " " + parts);
    }
}
