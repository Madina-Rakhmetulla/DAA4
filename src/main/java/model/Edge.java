package model;

public class Edge {
    public final int from, to;
    public final int weight; // 1 by default if unweighted

    public Edge(int from, int to, int weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    @Override public String toString() {
        return from + "->" + to + "(w=" + weight + ")";
    }
}