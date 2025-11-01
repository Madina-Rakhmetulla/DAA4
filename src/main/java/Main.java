import metrics.Metrics;
import metrics.SimpleMetrics;
import model.DiGraph;
import org.json.*;
import scc.Tarjan;
import topo.TopoSort;
import util.Condensation;
import dagsp.DagShortestPath;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {
        String inputPath = (args.length > 0) ? args[0] : "src/main/resources/tasks.json";
        String outputPath = (args.length > 1) ? args[1] : "src/main/resources/output.json";
        String jsonText = Files.readString(Path.of(inputPath));
        JSONObject root = new JSONObject(jsonText);

        if (!root.has("graphs")) {
            throw new IllegalArgumentException("Input JSON must contain an array 'graphs'");
        }

        JSONArray graphs = root.getJSONArray("graphs");
        JSONArray allResults = new JSONArray();
        for (int i = 0; i < graphs.length(); i++) {
            JSONObject gObj = graphs.getJSONObject(i);
            int graphId = gObj.getInt("id");
            String category = gObj.getString("category");
            System.out.println("\n▶ Running Graph ID " + graphId + " (" + category + ")...");

            DiGraph g = DiGraph.fromJson(gObj);

            Metrics mScc = new SimpleMetrics();
            Tarjan tarjan = new Tarjan(mScc);
            var comps = tarjan.scc(g);
            int[] compId = tarjan.componentIds();
            int compCount = tarjan.componentCount();

            DiGraph dag = util.Condensation.buildCondensed(g, compId, compCount);

            Metrics mTopo = new SimpleMetrics();
            TopoSort topo = new TopoSort(mTopo);
            List<Integer> order = topo.kahn(dag);

            int src = pickSource(dag);

            Metrics mSp = new SimpleMetrics();
            var sp = DagShortestPath.shortestPathsDAG(dag, order, src, true, mSp);

            Metrics mCp = new SimpleMetrics();
            var cp = DagShortestPath.criticalPathByNegation(dag, order, src, true, mCp);

            JSONObject out = new JSONObject();
            out.put("graph_id", graphId);
            out.put("category", category);

            out.put("input_stats", new JSONObject()
                    .put("vertices", g.size())
                    .put("edges", countEdges(g)));

            out.put("scc", util.Condensation.componentsToJson(comps, g));

            JSONArray topoArr = new JSONArray();
            for (int c : order) topoArr.put("C" + c);
            out.put("topo_order_components", topoArr);

            out.put("metrics", new JSONObject()
                    .put("scc", new JSONObject().put("time_ms", mScc.timeMillis()).put("dfsVisits", mScc.get("dfsVisits")).put("dfsEdges", mScc.get("dfsEdges")))
                    .put("topo", new JSONObject().put("time_ms", mTopo.timeMillis()).put("push", mTopo.get("push")).put("pop", mTopo.get("pop")).put("checks", mTopo.get("relaxCheck")))
                    .put("dag_sp", new JSONObject().put("time_ms", mSp.timeMillis()).put("relax", mSp.get("relax")).put("skip", mSp.get("skip")))
                    .put("critical_path", new JSONObject().put("time_ms", mCp.timeMillis()).put("relax", mCp.get("relax")).put("skip", mCp.get("skip")))
            );

            JSONObject distObj = new JSONObject();
            for (int j = 0; j < dag.size(); j++) distObj.put("C" + j, sp.dist()[j]);
            out.put("shortest_distances", new JSONObject()
                    .put("source_component", "C" + sp.source())
                    .put("dist", distObj));

            JSONObject cpObj = new JSONObject();
            for (int j = 0; j < dag.size(); j++) cpObj.put("C" + j, cp.dist()[j]);
            out.put("critical_path_length", new JSONObject()
                    .put("source_component", "C" + cp.source())
                    .put("length", cpObj));

            allResults.put(out);
        }

        JSONObject finalOut = new JSONObject();
        finalOut.put("results", allResults);
        Files.writeString(Path.of(outputPath), finalOut.toString(2));
        System.out.println("\nAll graphs processed. Output → " + outputPath);
    }

    private static int pickSource(DiGraph dag) {
        int n = dag.size();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) for (var e : dag.out(u)) indeg[e.to]++;
        for (int i = 0; i < n; i++) if (indeg[i] == 0) return i;
        return 0;
    }

    private static int countEdges(DiGraph g) {
        int m = 0;
        for (int u = 0; u < g.size(); u++) m += g.out(u).size();
        return m;
    }
}