package model;

import java.util.Objects;

public class Edge {
    private final String id;          // ✅ identifiant unique
    private final Node from;
    private final Node to;
    private final double weight;

    public Edge(String id, Node from, Node to, double weight) {
        this.id = id;
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    public String getId() {
        return id;
    }

    public Node getFrom() {
        return from;
    }

    public Node getTo() {
        return to;
    }

    public double getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return id + " : " + from.getId() + " -> " + to.getId() + " (" + weight + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Edge edge)) return false;
        return Objects.equals(id, edge.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
