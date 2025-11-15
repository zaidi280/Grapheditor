// model/Node.java
package model;

import java.util.*;

public class Node {
    private String id;
    private Map<Node, Double> neighbors;

    public Node(String id) {
        this.id = id;
        this.neighbors = new HashMap<>();
    }

    public void addNeighbor(Node node, double weight) {
        neighbors.put(node, weight);
    }

    public String getId() {
        return id;
    }

    public Map<Node, Double> getNeighbors() {
        return neighbors;
    }

    @Override
    public String toString() {
        return id;
    }
}
