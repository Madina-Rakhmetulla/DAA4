package topo;

import model.DiGraph;
import model.Edge;
import metrics.Metrics;

import java.util.*;

public class TopoSort {
    private final Metrics m;

    public TopoSort(Metrics m) { this.m = m; }

    public List<Integer> kahn(DiGraph dag) {
        int n = dag.size();
        int[] indeg = new int[n];
        for (int u=0;u<n;u++) for (Edge e: dag.out(u)) indeg[e.to]++;

        Deque<Integer> q = new ArrayDeque<>();
        for (int i=0;i<n;i++) if (indeg[i]==0) q.add(i);

        List<Integer> order = new ArrayList<>(n);
        m.start();
        while (!q.isEmpty()) {
            int u = q.removeFirst(); m.inc("pop");
            order.add(u);
            for (Edge e: dag.out(u)) {
                m.inc("relaxCheck");
                if (--indeg[e.to]==0) { q.add(e.to); m.inc("push"); }
            }
        }
        m.stop();
        if (order.size()!=n) throw new IllegalStateException("Graph is not a DAG");
        return order;
    }
}