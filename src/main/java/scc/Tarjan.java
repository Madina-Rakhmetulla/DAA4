package scc;

import model.DiGraph;
import model.Edge;
import metrics.Metrics;

import java.util.*;

public class Tarjan {
    private int time;
    private int[] disc, low, compId;
    private boolean[] inStack;
    private Deque<Integer> st;
    private int compCount;
    private final Metrics m;

    public Tarjan(Metrics metrics) { this.m = metrics; }

    public List<List<Integer>> scc(DiGraph g) {
        int n = g.size();
        disc = new int[n]; low = new int[n]; compId = new int[n]; inStack = new boolean[n];
        Arrays.fill(disc, -1);
        st = new ArrayDeque<>();
        compCount = 0; time = 0;
        m.start();
        for (int u=0;u<n;u++) if (disc[u]==-1) dfs(u, g);
        m.stop();

        List<List<Integer>> comps = new ArrayList<>(compCount);
        for (int i=0;i<compCount;i++) comps.add(new ArrayList<>());
        for (int v=0; v<n; v++) comps.get(compId[v]).add(v);
        return comps;
    }

    private void dfs(int u, DiGraph g) {
        disc[u]=low[u]=time++; m.inc("dfsVisits");
        st.push(u); inStack[u]=true;

        for (Edge e: g.out(u)) {
            m.inc("dfsEdges");
            int v = e.to;
            if (disc[v]==-1) {
                dfs(v,g);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
        if (low[u]==disc[u]) {
            while (true) {
                int v = st.pop(); inStack[v]=false;
                compId[v]=compCount;
                if (v==u) break;
            }
            compCount++;
        }
    }

    public int[] componentIds() { return compId; }
    public int componentCount() { return compCount; }
}