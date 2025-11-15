package controller;

import javafx.scene.canvas.Canvas;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.paint.Color;
import logger.Logger;
import model.Graph;
import Observer.PaletteObservable;
import Observer.DrawingObserver;
import strategy.*;
import app.DBConnection;

import java.io.*;
import java.sql.*;
import java.util.ArrayDeque;
import java.util.Deque;

public class GraphController {
    private final Canvas drawingCanvas;
    private final ComboBox<String> algoBox;
    private final TextArea resultDisplay;
    private final Graph graph;
    private final PaletteObservable palette;
    private final DrawingObserver drawingObserver;

    private Connection dbConnection;
    private final Deque<Runnable> undoStack = new ArrayDeque<>();

    public GraphController(Canvas drawingCanvas, ComboBox<String> algoBox, TextArea resultDisplay) {
        this.drawingCanvas = drawingCanvas;
        this.algoBox = algoBox;
        this.resultDisplay = resultDisplay;
        this.graph = new Graph();

        this.palette = new PaletteObservable();
        this.drawingObserver = new DrawingObserver(drawingCanvas, graph);
        this.drawingObserver.setUndoStack(undoStack); // Lien important
        palette.addObserver(drawingObserver);
    }

    public void initialize() {
        dbConnection = DBConnection.getInstance().getConnection();
        if (dbConnection == null) {
            Logger.getInstance().log("Database connection failed. Initialization aborted.");
            return;
        }
        createLogTable();
        Logger.getInstance().log("Application initialized.");
    }

    public void addNode() {
        String message = "Action : Ajouter un nœud";
        Logger.getInstance().log(message);
        insertLog(message);

        drawingObserver.setOnNodeAdded(id -> {
            graph.addNode(id);
        });

        palette.notifyObservers("addNode");
    }

    public void addEdge() {
        String message = "Action : Ajouter un arc";
        Logger.getInstance().log(message);
        insertLog(message);
        
        
      
        palette.notifyObservers("addEdge");
    }

    public void findPath(String from, String to) {
        PathFindingStrategy strategy = switch (algoBox.getValue().trim()) {
            case "Dijkstra" -> new DijkstraAlgorithm();
            case "Ford" -> new FordAlgorithm();
            default -> null;
        };

        if (strategy != null) {
            var path = strategy.findShortestPath(graph, from, to);
            String message = "Chemin trouvé : " + String.join(" -> ", path);
            Logger.getInstance().log(message);
            insertLog(message);
            resultDisplay.setText("Chemin : " + String.join(" → ", path));
        } else {
            String message = "Aucune stratégie sélectionnée";
            Logger.getInstance().log(message);
            insertLog(message);
            resultDisplay.setText("Erreur : aucune stratégie sélectionnée.");
        }
    }

    public void openFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader("graph_data.txt"))) {
            graph.getNodes().clear();
            graph.getEdges().clear();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(" ");
                if (parts[0].equals("NODE")) {
                    graph.addNode(parts[1]);
                    
                } else if (parts[0].equals("EDGE")) {
                    String edgeId = parts[1];
                    String from = parts[2];
                    String to = parts[3];
                    double weight = Double.parseDouble(parts[4]);

                    graph.addEdgeWithId(edgeId, from, to, weight);  // ➕ crée cette méthode dans Graph.java
                }
                
                
            }
            Logger.getInstance().log("Fichier chargé avec succès.");
        } catch (IOException e) {
            Logger.getInstance().log("Erreur lors de l'ouverture : " + e.getMessage());
        }
    }

    public void saveFile() {
        try (PrintWriter writer = new PrintWriter("graph_data.txt")) {
            for (var node : graph.getNodes().values()) {
                writer.println("NODE " + node.getId());
            }
            for (var edge : graph.getEdges()) {
                writer.println("EDGE " + edge.getId() + " " + edge.getFrom().getId() + " " + edge.getTo().getId() + " " + edge.getWeight());
            }

            Logger.getInstance().log("Fichier enregistré avec succès.");
        } catch (IOException e) {
            Logger.getInstance().log("Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    public void undoAction() {
        if (!undoStack.isEmpty()) {
            undoStack.pop().run();
            Logger.getInstance().log("Dernière action annulée.");
        } else {
            Logger.getInstance().log("Aucune action à annuler.");
        }
    }

    public void logAction() {
        Logger.getInstance().log("Journalisation manuelle déclenchée");
    }

    public void setNodeColor(Color fill) {
        drawingObserver.setNodeColor(fill);
    }

    public void setStrokeColor(Color border) {
        drawingObserver.setStrokeColor(border);
    }

    public void setEdgeColor(Color edgeColor) {
        drawingObserver.setEdgeColor(edgeColor);
    }

    private void createLogTable() {
        try (Statement stmt = dbConnection.createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS actions (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    action TEXT NOT NULL,
                    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);
        } catch (SQLException e) {
            Logger.getInstance().log("Failed to create log table: " + e.getMessage());
        }
    }

    private void insertLog(String message) {
        try (PreparedStatement ps = dbConnection.prepareStatement("INSERT INTO actions (action) VALUES (?)")) {
            ps.setString(1, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            Logger.getInstance().log("DB log insert error: " + e.getMessage());
        }
    }
}
