package graph;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.Test;

/**
 * Abstract test class for instance methods of Graph&lt;String&gt;.
 * Subclasses supply the implementation under test via emptyInstance().
 *
 * Testing strategy:
 *
 * add(v):
 *   - graph empty / non-empty
 *   - vertex new / already present (duplicate)
 *
 * set(s, t, w):
 *   - w == 0 / w > 0 / w < 0 (exception)
 *   - edge absent / present (update returns previous weight)
 *   - w == 0 on absent edge (no-op) and on present edge (removal)
 *   - source / target vertices already present / absent (implicitly added)
 *   - self-loop; opposite-direction edge is independent
 *
 * remove(v):
 *   - vertex present / absent
 *   - vertex has no edges / outgoing / incoming edges (all removed)
 *
 * vertices():
 *   - empty / many vertices; result is unmodifiable;
 *     later changes to the graph are not required to alter an earlier result
 *
 * sources(t) / targets(s):
 *   - vertex absent; vertex present with 0, 1, many edges
 *   - results reflect updates and removals; returned map is a safe copy
 */
public abstract class GraphInstanceTest {

    /** @return a fresh empty instance of the Graph implementation under test */
    public abstract Graph<String> emptyInstance();

    // ---------- creating ----------

    @Test
    void testInitialVerticesEmpty() {
        assertEquals(Collections.emptySet(), emptyInstance().vertices(),
                "expected new graph to have no vertices");
    }

    // ---------- add ----------

    @Test
    void testAddNewVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertEquals(Set.of("A"), g.vertices());
    }

    @Test
    void testAddMultipleVertices() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.add("B"));
        assertTrue(g.add("C"));
        assertEquals(Set.of("A", "B", "C"), g.vertices());
    }

    @Test
    void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertFalse(g.add("A"), "adding a duplicate must return false");
        assertEquals(Set.of("A"), g.vertices());
    }

    @Test
    void testAddDoesNotCreateEdges() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }

    // ---------- set ----------

    @Test
    void testSetNewEdgeAddsVertices() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 5));
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Map.of("B", 5), g.targets("A"));
        assertEquals(Map.of("A", 5), g.sources("B"));
    }

    @Test
    void testSetEdgeBetweenExistingVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 3));
        assertEquals(Map.of("B", 3), g.targets("A"));
    }

    @Test
    void testSetUpdateReturnsPreviousWeight() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 2);
        assertEquals(2, g.set("A", "B", 7));
        assertEquals(Map.of("B", 7), g.targets("A"));
        assertEquals(Map.of("A", 7), g.sources("B"));
        assertEquals(7, g.set("A", "B", 1));
    }

    @Test
    void testSetZeroRemovesEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        assertEquals(4, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
        assertEquals(Set.of("A", "B"), g.vertices(), "vertices stay after edge removal");
    }

    @Test
    void testSetZeroOnAbsentEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
        assertEquals(Set.of("A", "B"), g.vertices());
    }

    @Test
    void testSetZeroOnAbsentVerticesDoesNotAddThem() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("X", "Y", 0));
        assertTrue(g.vertices().isEmpty());
    }

    @Test
    void testSetNegativeWeightThrows() {
        Graph<String> g = emptyInstance();
        assertThrows(IllegalArgumentException.class, () -> g.set("A", "B", -1));
    }

    @Test
    void testSetIsDirected() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "A", 2);
        assertEquals(Map.of("B", 1), g.targets("A"));
        assertEquals(Map.of("A", 2), g.targets("B"));
        g.set("A", "B", 0);
        assertEquals(Map.of("A", 2), g.targets("B"), "reverse edge must be unaffected");
    }

    @Test
    void testSetSelfLoop() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "A", 3));
        assertEquals(Set.of("A"), g.vertices());
        assertEquals(Map.of("A", 3), g.targets("A"));
        assertEquals(Map.of("A", 3), g.sources("A"));
    }

    // ---------- remove ----------

    @Test
    void testRemoveExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertTrue(g.remove("A"));
        assertEquals(Set.of("B"), g.vertices());
    }

    @Test
    void testRemoveAbsentVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse(g.remove("Z"));
        assertEquals(Set.of("A"), g.vertices());
    }

    @Test
    void testRemoveFromEmptyGraph() {
        assertFalse(emptyInstance().remove("A"));
    }

    @Test
    void testRemoveVertexRemovesIncidentEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        g.set("C", "B", 3);
        g.set("A", "C", 4);
        assertTrue(g.remove("B"));
        assertEquals(Set.of("A", "C"), g.vertices());
        assertEquals(Map.of("C", 4), g.targets("A"));
        assertTrue(g.targets("C").isEmpty());
        assertEquals(Map.of("A", 4), g.sources("C"));
        assertTrue(g.sources("B").isEmpty());
        assertTrue(g.targets("B").isEmpty());
    }

    @Test
    void testRemoveThenReAddHasNoOldEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.remove("A");
        g.add("A");
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }

    // ---------- vertices ----------

    @Test
    void testVerticesIsUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        Set<String> vs = g.vertices();
        assertThrows(UnsupportedOperationException.class, () -> vs.add("B"));
        assertThrows(UnsupportedOperationException.class, () -> vs.remove("A"));
        assertEquals(Set.of("A"), g.vertices());
    }

    @Test
    void testVerticesAfterEdgesAndRemovals() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.add("C");
        g.remove("A");
        assertEquals(Set.of("B", "C"), g.vertices());
    }

    // ---------- sources / targets ----------

    @Test
    void testSourcesAndTargetsOfAbsentVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.sources("Z").isEmpty());
        assertTrue(g.targets("Z").isEmpty());
    }

    @Test
    void testTargetsMultiple() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("A", "C", 2);
        g.set("A", "D", 3);
        assertEquals(Map.of("B", 1, "C", 2, "D", 3), g.targets("A"));
        assertTrue(g.sources("A").isEmpty());
    }

    @Test
    void testSourcesMultiple() {
        Graph<String> g = emptyInstance();
        g.set("A", "D", 1);
        g.set("B", "D", 2);
        g.set("C", "D", 3);
        assertEquals(Map.of("A", 1, "B", 2, "C", 3), g.sources("D"));
        assertTrue(g.targets("D").isEmpty());
    }

    @Test
    void testSourcesTargetsAfterUpdateAndDelete() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("C", "B", 2);
        g.set("A", "B", 9);
        g.set("C", "B", 0);
        assertEquals(Map.of("A", 9), g.sources("B"));
        assertEquals(Map.of("B", 9), g.targets("A"));
        assertTrue(g.targets("C").isEmpty());
    }

    @Test
    void testReturnedMapsAreSafeCopies() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        try {
            g.targets("A").put("X", 99);
            g.sources("B").clear();
        } catch (UnsupportedOperationException ignored) {
            // an unmodifiable map is also acceptable
        }
        assertEquals(Map.of("B", 1), g.targets("A"));
        assertEquals(Map.of("A", 1), g.sources("B"));
        assertEquals(Set.of("A", "B"), g.vertices());
    }
}
