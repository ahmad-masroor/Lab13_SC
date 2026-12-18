package graph;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tests for ConcreteEdgesGraph (inherits all GraphInstanceTest tests).
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph.toString():
     *   - empty graph; vertices only; vertices with edges
     */

    @Test
    void testToStringEmpty() {
        assertEquals("Vertices: []; Edges: []", new ConcreteEdgesGraph().toString());
    }

    @Test
    void testToStringVerticesOnly() {
        Graph<String> g = new ConcreteEdgesGraph();
        g.add("B");
        g.add("A");
        assertEquals("Vertices: [A, B]; Edges: []", g.toString());
    }

    @Test
    void testToStringWithEdges() {
        Graph<String> g = new ConcreteEdgesGraph();
        g.set("A", "B", 3);
        g.set("B", "C", 4);
        assertEquals("Vertices: [A, B, C]; Edges: [A -> B (3), B -> C (4)]", g.toString());
    }

    /*
     * Testing Edge:
     *   - constructor: valid; null source/target; negative weight; zero weight
     *   - getters, toString
     */

    @Test
    void testEdgeGetters() {
        Edge e = new Edge("A", "B", 5);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(5, e.getWeight());
    }

    @Test
    void testEdgeToString() {
        assertEquals("A -> B (5)", new Edge("A", "B", 5).toString());
    }

    @Test
    void testEdgeZeroWeightAllowed() {
        assertEquals(0, new Edge("A", "B", 0).getWeight());
    }

    @Test
    void testEdgeNullSourceThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Edge(null, "B", 1));
    }

    @Test
    void testEdgeNullTargetThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Edge("A", null, 1));
    }

    @Test
    void testEdgeNegativeWeightThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Edge("A", "B", -1));
    }
}
