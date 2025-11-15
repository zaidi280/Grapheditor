package view;

import controller.GraphController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import logger.ConsoleLogger;
import logger.DatabaseLogger;
import logger.FileLogger;
import logger.Logger;

public class GraphEditor extends Application {

    @Override
    public void start(Stage primaryStage) {
        Logger logger = Logger.getInstance();
        logger.setStrategy(new FileLogger());

        BorderPane root = new BorderPane();

        // ---------- Menu ----------
        MenuBar menuBar = new MenuBar();
        Menu menuFichier = new Menu("Fichier");

        MenuItem ouvrirItem = new MenuItem("Ouvrir");
        MenuItem enregistrerItem = new MenuItem("Enregistrer");
        MenuItem annulerItem = new MenuItem("Annuler");
        MenuItem journaliserItem = new MenuItem("Journaliser");

        menuFichier.getItems().addAll(ouvrirItem, enregistrerItem, annulerItem, new SeparatorMenuItem(), journaliserItem);
        menuBar.getMenus().add(menuFichier);
        root.setTop(menuBar);

        // ---------- Canvas ----------
        Canvas canvas = new Canvas(700, 500);
        root.setCenter(canvas);

        // ---------- Panneau gauche ----------
        VBox leftPanel = new VBox(10);
        leftPanel.setStyle("-fx-padding: 10;");

        Label paletteLabel = new Label("Palette :");
        Button nodeButton = new Button("Ajouter un nœud");
        Button edgeButton = new Button("Ajouter un arc");

        Label algoLabel = new Label("Méthode de calcul :");
        ComboBox<String> algoBox = new ComboBox<>();
        algoBox.getItems().addAll("Dijkstra", "Ford");
        algoBox.setValue("Dijkstra");

        Label logLabel = new Label("Type de journalisation :");
        ComboBox<String> logComboBox = new ComboBox<>();
        logComboBox.getItems().addAll("Fichier", "Console" ,"Data Base");
        logComboBox.setValue("Fichier");

        Label fillColorLabel = new Label("Couleur remplissage :");
        ColorPicker fillColorPicker = new ColorPicker(Color.LIGHTBLUE);

        Label strokeColorLabel = new Label("Couleur bordure :");
        ColorPicker strokeColorPicker = new ColorPicker(Color.BLACK);

        Label edgeColorLabel = new Label("Couleur de l'arc :");
        ColorPicker edgeColorPicker = new ColorPicker(Color.GRAY);

        // ---------- Saisie pour recherche de chemin ----------
        Label pathLabel = new Label("Chemin :");
        TextField fromField = new TextField();
        fromField.setPromptText("Départ");

        TextField toField = new TextField();
        toField.setPromptText("Arrivée");

        Button findPathBtn = new Button("Trouver le chemin");

        // ---------- Résultat du chemin ----------
        Label resultLabel = new Label("Résultat :");
        TextArea pathResultArea = new TextArea();
        pathResultArea.setEditable(false);
        pathResultArea.setPrefRowCount(3);

        // ---------- Ajout au panneau gauche ----------
        leftPanel.getChildren().addAll(
            paletteLabel, nodeButton, edgeButton,
            algoLabel, algoBox,
            logLabel, logComboBox,
            fillColorLabel, fillColorPicker,
            strokeColorLabel, strokeColorPicker,
            edgeColorLabel, edgeColorPicker,
            pathLabel, fromField, toField, findPathBtn,
            resultLabel, pathResultArea
        );
        root.setLeft(leftPanel);

        // ---------- Contrôleur ----------
        GraphController controller = new GraphController(canvas, algoBox, pathResultArea);
        controller.initialize();

        nodeButton.setOnAction(e -> controller.addNode());
        edgeButton.setOnAction(e -> controller.addEdge());

        ouvrirItem.setOnAction(e -> controller.openFile());
        enregistrerItem.setOnAction(e -> controller.saveFile());
        annulerItem.setOnAction(e -> controller.undoAction());
        journaliserItem.setOnAction(e -> controller.logAction());

        fillColorPicker.setOnAction(e -> controller.setNodeColor(fillColorPicker.getValue()));
        strokeColorPicker.setOnAction(e -> controller.setStrokeColor(strokeColorPicker.getValue()));
        edgeColorPicker.setOnAction(e -> controller.setEdgeColor(edgeColorPicker.getValue()));

        logComboBox.setOnAction(e -> {
            String selected = logComboBox.getValue();
            if("Data Base".equals(selected))
            {
            	logger.setStrategy(new DatabaseLogger());
            }
            	
            	
            else if  ("Console".equals(selected)) {
                logger.setStrategy(new ConsoleLogger());
            } else {
                logger.setStrategy(new FileLogger());
            }
            logger.log("Stratégie de log changée : " + selected);
        });

        findPathBtn.setOnAction(e -> controller.findPath(fromField.getText().trim(), toField.getText().trim()));

        Scene scene = new Scene(root, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Éditeur Graphique de Design Patterns");
        primaryStage.show();
    }
}