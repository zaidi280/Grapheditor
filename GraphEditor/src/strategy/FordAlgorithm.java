package strategy;

import model.Graph;
import model.Node;

import java.util.*;

public class FordAlgorithm implements PathFindingStrategy {
    @Override
    public List<String> findShortestPath(Graph graph, String start, String end) {
        Map<String, Double> distance = new HashMap<>();
        Map<String, String> predecessor = new HashMap<>();

        for (String node : graph.getNodes().keySet()) {
            distance.put(node, Double.POSITIVE_INFINITY);
        }
        distance.put(start, 0.0);

        int n = graph.getNodes().size();

        for (int i = 0; i < n - 1; i++) {
            for (var edge : graph.getEdges()) {
                String u = edge.getFrom().getId();
                String v = edge.getTo().getId();
                double weight = edge.getWeight();

                if (distance.get(u) + weight < distance.get(v)) {
                    distance.put(v, distance.get(u) + weight);
                    predecessor.put(v, u);
                }
            }
        }

        // Retour du chemin
        List<String> path = new LinkedList<>();
        String current = end;
        while (current != null && !current.equals(start)) {
            path.add(0, current);
            current = predecessor.get(current);
        }
        if (current == null) return List.of("Pas de chemin trouvé");
        path.add(0, start);
        return path;
    }
}
