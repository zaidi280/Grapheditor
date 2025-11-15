package strategy;

import model.Graph;
import model.Node;

import java.util.*;

public class DijkstraAlgorithm implements PathFindingStrategy {

    @Override
    public List<String> findShortestPath(Graph graph, String start, String end) {
        Map<String, Double> distances = new HashMap<>();
        Map<String, String> predecessors = new HashMap<>();
        Set<String> visited = new HashSet<>();

        // Initialisation
        for (String nodeId : graph.getNodes().keySet()) {
            distances.put(nodeId, Double.POSITIVE_INFINITY);
        }
        distances.put(start, 0.0);

        PriorityQueue<NodeEntry> queue = new PriorityQueue<>(Comparator.comparingDouble(n -> n.distance));
        queue.add(new NodeEntry(start, 0.0));

        while (!queue.isEmpty()) {
            NodeEntry current = queue.poll();
            String currentId = current.nodeId;

            if (visited.contains(currentId)) continue;
            visited.add(currentId);

            if (currentId.equals(end)) break;

            Node currentNode = graph.getNodes().get(currentId);
            if (currentNode == null) continue;

            for (Map.Entry<Node, Double> neighborEntry : currentNode.getNeighbors().entrySet()) {
                Node neighbor = neighborEntry.getKey();
                double weight = neighborEntry.getValue();
                double newDist = distances.get(currentId) + weight;

                if (newDist < distances.get(neighbor.getId())) {
                    distances.put(neighbor.getId(), newDist);
                    predecessors.put(neighbor.getId(), currentId);
                    queue.add(new NodeEntry(neighbor.getId(), newDist));
                }
            }
        }

        // Reconstruire le chemin
        List<String> path = new LinkedList<>();
        String current = end;
        while (current != null && !current.equals(start)) {
            path.add(0, current);
            current = predecessors.get(current);
        }

        if (current == null) return List.of("Pas de chemin trouvé");
        path.add(0, start);
        return path;
    }

    private static class NodeEntry {
        String nodeId;
        double distance;

        NodeEntry(String nodeId, double distance) {
            this.nodeId = nodeId;
            this.distance = distance;
        }
    }
}
