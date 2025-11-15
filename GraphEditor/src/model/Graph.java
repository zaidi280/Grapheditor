package model;

import java.util.*;

public class Graph {
    private final Map<String, Node> nodes;
    private final List<Edge> edges;
    private int edgeCounter = 0; // Pour générer des IDs uniques

    public Graph() {
        nodes = new HashMap<>();
        edges = new ArrayList<>();
    }

    public void addNode(String id) {
        nodes.putIfAbsent(id, new Node(id));
    }

    public void addEdge(String from, String to, double weight) {
        Node start = nodes.get(from);
        Node end = nodes.get(to);
        if (start != null && end != null) {
            String edgeId = "E" + edgeCounter++;
            Edge edge = new Edge(edgeId, start, end, weight);
            edges.add(edge);
            start.addNeighbor(end, weight);
        }
    }

    public boolean hasNode(String id) {
        return nodes.containsKey(id);
    }

    public Node getNode(String id) {
        return nodes.get(id);
    }

    public void removeNode(String id) {
        Node removed = nodes.remove(id);
        if (removed != null) {
            edges.removeIf(edge -> edge.getFrom().equals(removed) || edge.getTo().equals(removed));
            for (Node node : nodes.values()) {
                node.getNeighbors().remove(removed);
            }
        }
    }

  
    public Optional<String> getEdgeId(String from, String to) {
        return edges.stream()
            .filter(e -> e.getFrom().getId().equals(from) && e.getTo().getId().equals(to))
            .map(Edge::getId)
            .findFirst();
    }




    public Map<String, Node> getNodes() {
        return nodes;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public void clear() {
        nodes.clear();
        edges.clear();
        edgeCounter = 0;
    }
    
    public Optional<Edge> getEdge(String from, String to) {
        return edges.stream()
            .filter(e -> e.getFrom().getId().equals(from) && e.getTo().getId().equals(to))
            .findFirst();
    }
    public void removeEdge(String edgeId) {
        Edge toRemove = null;
        
        for (Edge edge : edges) {
            if (edge.getId().equals(edgeId)) {
                toRemove = edge;
                break;
            }
        }

        if (toRemove != null) {
            Node from = toRemove.getFrom();
            Node to = toRemove.getTo();
            edges.remove(toRemove);
          
        }
    }

    
    
    
    public void addEdgeWithId(String id, String from, String to, double weight) {
        Node start = nodes.get(from);
        Node end = nodes.get(to);
        if (start != null && end != null) {
            Edge edge = new Edge(id, start, end, weight);
            edges.add(edge);
            start.addNeighbor(end, weight);
            edgeCounter = Math.max(edgeCounter, Integer.parseInt(id.substring(1)) + 1); // 👈 évite conflit d'ID
        }
    }


}