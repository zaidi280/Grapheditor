package strategy;

import model.Graph;
import java.util.List;

public interface PathFindingStrategy {
    List<String> findShortestPath(Graph graph, String start, String end);
}
