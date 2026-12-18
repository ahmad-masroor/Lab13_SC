package graph;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Tests for ConcreteVerticesGraph (inherits all GraphInstanceTest tests).
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing ConcreteVerticesGraph.toString():
     *   - empty graph; vertices only; vertices with edges
     */

    @Test
    void testToStringEmpty() {
        assertEquals("Graph{}", new ConcreteVerticesGraph().toString());
    }

    @Test
    void testToStringVerticesOnly() {
        Graph<String> g = new ConcreteVerticesGraph();
        g.add("B");
        g.add("A");
        assertEquals("Graph{A; B}", g.toString());
    }

    @Test
    void testToStringWithEdges() {
        Graph<String> g = new ConcreteVerticesGraph();
        g.set("A", "B", 3);
        g.set("A", "C", 1);
        assertEquals("Graph{A [A -> B (3), A -> C (1)]; B; C}", g.toString());
    }

    /*
     * Testing Vertex:
     *   - getLabel; setTarget new / update / invalid weight;
     *     removeTarget present / absent; getTargets is a copy; toString
     */

    @Test
    void testVertexLabel() {
        assertEquals("A", new Vertex("A").getLabel());
    }

    @Test
    void testVertexSetTarget() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 2));
        assertEquals(2, v.setTarget("B", 5));
        assertEquals(Map.of("B", 5), v.getTargets());
    }

    @Test
    void testVertexSetTargetNonPositiveThrows() {
        Vertex v = new Vertex("A");
        assertThrows(IllegalArgumentException.class, () -> v.setTarget("B", 0));
        assertThrows(IllegalArgumentException.class, () -> v.setTarget("B", -3));
    }

    @Test
    void testVertexRemoveTarget() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 4);
        assertEquals(4, v.removeTarget("B"));
        assertEquals(0, v.removeTarget("B"));
        assertTrue(v.getTargets().isEmpty());
    }

    @Test
    void testVertexGetTargetsIsCopy() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 1);
        v.getTargets().put("C", 9);
        assertEquals(Map.of("B", 1), v.getTargets());
    }

    @Test
    void testVertexToString() {
        Vertex v = new Vertex("A");
        assertEquals("A", v.toString());
        v.setTarget("B", 2);
        assertEquals("A [A -> B (2)]", v.toString());
    }
}
