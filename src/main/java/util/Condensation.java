package util;

import model.DiGraph;
import model.Edge;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

public class Condensation {

    public static DiGraph buildCondensed(DiGraph g, int[] compId, int compCount) {
        // map each comp to a node, add edges between components
        DiGraph dag = new DiGraph(compCount);
        Set<Long> seen = new HashSet<>();
        for (int u=0; u<g.size(); u++) {
            for (Edge e: g.out(u)) {
                int cu = compId[u], cv = compId[e.to];
                if (cu!=cv) {
                    long key = (((long)cu)<<32) | (cv & 0xffffffffL);
                    if (seen.add(key)) {
                        dag.addEdge(cu, cv, e.weight);
                    }
                }
            }
        }
        return dag;
    }

    public static JSONObject componentsToJson(List<List<Integer>> comps, DiGraph g) {
        JSONArray arr = new JSONArray();
        for (int i=0;i<comps.size();i++) {
            JSONArray compNames = new JSONArray();
            for (int v: comps.get(i)) compNames.put(g.name(v));
            JSONObject o = new JSONObject();
            o.put("id", i);
            o.put("size", comps.get(i).size());
            o.put("nodes", compNames);
            arr.put(o);
        }
        JSONObject root = new JSONObject();
        root.put("components", arr);
        return root;
    }
}