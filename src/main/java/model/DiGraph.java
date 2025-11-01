package model;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

public class DiGraph {
    private final int n;
    private final List<List<Edge>> adj;
    private final int[] vertexWeight;
    private final Map<String,Integer> nameToId = new HashMap<>();
    private final List<String> idToName = new ArrayList<>();

    public DiGraph(int n) {
        this.n = n;
        this.adj = new ArrayList<>(n);
        this.vertexWeight = new int[n];
        for (int i=0;i<n;i++) adj.add(new ArrayList<>());
        for (int i=0;i<n;i++) vertexWeight[i] = 0;
    }

    public static DiGraph fromJson(JSONObject root) {
        JSONArray nodes = root.getJSONArray("nodes");
        JSONArray edges = root.getJSONArray("edges");
        Map<String,Integer> idx = new HashMap<>();
        List<String> names = new ArrayList<>();
        for (int i=0;i<nodes.length();i++) {
            String name = nodes.getString(i);
            idx.put(name,i);
            names.add(name);
        }
        DiGraph g = new DiGraph(nodes.length());
        g.nameToId.putAll(idx);
        g.idToName.addAll(names);

        if (root.has("vertexWeights")) {
            JSONObject vw = root.getJSONObject("vertexWeights"); // {"A":5,"B":2,...}
            for (String k : vw.keySet()) {
                int id = idx.get(k);
                g.vertexWeight[id] = vw.getInt(k);
            }
        }

        for (int i=0;i<edges.length();i++) {
            JSONObject e = edges.getJSONObject(i);
            int u = idx.get(e.getString("from"));
            int v = idx.get(e.getString("to"));
            int w = e.has("weight") ? e.getInt("weight") : 1;
            g.addEdge(u,v,w);
        }
        return g;
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        JSONArray arrNodes = new JSONArray();
        for (String s : idToName) arrNodes.put(s);
        o.put("nodes", arrNodes);
        JSONArray arrEdges = new JSONArray();
        for (int u=0;u<n;u++) for (Edge e: adj.get(u)) {
            JSONObject je = new JSONObject();
            je.put("from", idToName.get(e.from));
            je.put("to", idToName.get(e.to));
            je.put("weight", e.weight);
            arrEdges.put(je);
        }
        o.put("edges", arrEdges);
        JSONObject vw = new JSONObject();
        boolean anyVW=false;
        for (int i=0;i<n;i++) { if (vertexWeight[i]!=0) { anyVW=true; vw.put(idToName.get(i), vertexWeight[i]); } }
        if (anyVW) o.put("vertexWeights", vw);
        return o;
    }

    public void addEdge(int u, int v, int w) { adj.get(u).add(new Edge(u,v,w)); }

    public int size() { return n; }
    public List<List<Edge>> adj() { return adj; }
    public List<Edge> out(int u) { return adj.get(u); }
    public int vertexWeight(int u) { return vertexWeight[u]; }
    public String name(int id) { return idToName.get(id); }
    public Integer id(String name) { return nameToId.get(name); }
    public List<String> names() { return idToName; }
}