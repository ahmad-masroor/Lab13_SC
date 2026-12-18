package graph;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;
import org.junit.jupiter.api.Test;

/**
 * Tests for the static method Graph.empty().
 *
 * Testing strategy for Graph.empty():
 *   - no inputs; observe vertices() of the result
 *   - result is empty; two calls return independent instances
 */
public class GraphStaticTest {

    @Test
    void testEmptyVerticesEmpty() {
        assertEquals(Collections.emptySet(), Graph.empty().vertices(),
                "expected empty() graph to have no vertices");
    }

    @Test
    void testEmptyGraphsAreIndependent() {
        Graph<String> g1 = Graph.empty();
        Graph<String> g2 = Graph.empty();
        g1.add("A");
        assertTrue(g2.vertices().isEmpty(), "graphs from empty() must not share state");
    }
}
