package dagsp;

import model.DiGraph;
import model.Edge;
import metrics.Metrics;

import java.util.*;

public class DagShortestPath {

    public record Result(int source, int[] dist, int[] parent, long relaxations, long timeMs) {}
    public static Result shortestPathsDAG(DiGraph dag, List<Integer> topoOrder, int source,
                                          boolean edgeWeights, Metrics m) {
        int n = dag.size();
        final int INF = 1_000_000_000;
        int[] dist = new int[n];
        int[] parent = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[source]=0;

        m.start();
        for (int u : topoOrder) {
            if (dist[u]==INF) continue;
            for (Edge e: dag.out(u)) {
                int w = edgeWeights ? e.weight : dag.vertexWeight(e.to);
                if (dist[e.to] > dist[u] + w) {
                    dist[e.to] = dist[u] + w; parent[e.to]=u; m.inc("relax");
                } else {
                    m.inc("skip");
                }
            }
        }
        m.stop();
        return new Result(source, dist, parent, m.get("relax"), m.timeMillis());
    }
    public static Result criticalPathByNegation(DiGraph dag, List<Integer> topoOrder, int source,
                                                boolean edgeWeights, Metrics m) {
        int n = dag.size();
        final int INF = 1_000_000_000;
        int[] dist = new int[n];
        int[] parent = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[source]=0;

        m.start();
        for (int u : topoOrder) {
            if (dist[u]==INF) continue;
            for (Edge e: dag.out(u)) {
                int w = edgeWeights ? -e.weight : -dag.vertexWeight(e.to);
                if (dist[e.to] > dist[u] + w) {
                    dist[e.to] = dist[u] + w; parent[e.to]=u; m.inc("relax");
                } else {
                    m.inc("skip");
                }
            }
        }
        m.stop();
        for (int i=0;i<n;i++) if (dist[i]<INF) dist[i] = -dist[i];
        return new Result(source, dist, parent, m.get("relax"), m.timeMillis());
    }

    public static List<Integer> reconstructPath(int target, int[] parent) {
        List<Integer> path = new ArrayList<>();
        for (int v=target; v!=-1; v=parent[v]) path.add(v);
        Collections.reverse(path);
        return path;
    }
}