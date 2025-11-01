import model.DiGraph;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import scc.Tarjan;
import metrics.SimpleMetrics;
import topo.TopoSort;
import util.Condensation;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GraphTests {
    @Test
    void scc_and_condensation() {
        JSONObject in = new JSONObject("""
        {"nodes":["A","B","C","D"],
         "edges":[
           {"from":"A","to":"B","weight":1},
           {"from":"B","to":"A","weight":1},
           {"from":"B","to":"C","weight":1},
           {"from":"C","to":"D","weight":1}
         ]}""");
        DiGraph g = DiGraph.fromJson(in);
        var tarjan = new Tarjan(new SimpleMetrics());
        List<List<Integer>> comps = tarjan.scc(g);
        assertTrue(comps.size()>=2);
        var dag = Condensation.buildCondensed(g, tarjan.componentIds(), tarjan.componentCount());
        var topo = new TopoSort(new SimpleMetrics()).kahn(dag);
        assertEquals(dag.size(), topo.size());
    }
}