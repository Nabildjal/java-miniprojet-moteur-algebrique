package fr.uvsq.mma.parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Traducteur de fichiers .alg vers .json
 */
public class AlgToJsonTranslator {
    private final ObjectMapper objectMapper;
    private Map<String, String> tableDefinitions;
    private List<String> operations;
    private Map<String, String> variableMap;
    
    public AlgToJsonTranslator() {
        this.objectMapper = new ObjectMapper();
        this.tableDefinitions = new HashMap<>();
        this.operations = new ArrayList<>();
        this.variableMap = new HashMap<>();
    }
    
    /**
     * Traduit un fichier .alg en fichier .json
     */
    public void translate(String algFilePath) throws IOException {
        // Lire le fichier .alg
        List<String> lines = Files.readAllLines(Paths.get(algFilePath));
        
        // Parser le contenu
        parseAlgContent(lines);
        
        // Construire le JSON
        ObjectNode jsonResult = buildJson();
        
        // Écrire le fichier .json
        String jsonFilePath = algFilePath.replace(".alg", ".json");
        objectMapper.writerWithDefaultPrettyPrinter()
                   .writeValue(Paths.get(jsonFilePath).toFile(), jsonResult);
        
        System.out.println("Traduction terminee: " + jsonFilePath);
    }
    
    /**
     * Parse le contenu du fichier .alg
     */
    private void parseAlgContent(List<String> lines) {
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            if (line.contains(":")) {
                // Définition de table: "users: users.csv"
                parseTableDefinition(line);
            } else if (line.contains("=")) {
                // Opération: "R1 = SELECT users age < 25"
                parseOperation(line);
            }
        }
    }
    
    /**
     * Parse une définition de table
     */
    private void parseTableDefinition(String line) {
        String[] parts = line.split(":");
        if (parts.length == 2) {
            String tableName = parts[0].trim();
            String csvFile = parts[1].trim();
            tableDefinitions.put(tableName, csvFile);
        }
    }
    
    /**
     * Parse une opération
     */
  private void parseOperation(String line) {
    operations.add(line);
    
    // Extraire le nom de variable (ex: "R1" dans "R1 = SELECT users age < 25")
    String[] parts = line.split("=");
    if (parts.length == 2) {
        String variable = parts[0].trim();
        String operation = parts[1].trim();
        variableMap.put(variable, operation);
        
        // Si l'opération référence une table définie, l'ajouter aussi
        String[] opTokens = operation.split("\\s+");
        if (opTokens.length > 1 && tableDefinitions.containsKey(opTokens[1])) {
            // C'est une opération sur une table directe
        }
    }
}
    
    /**
     * Construit l'objet JSON à partir des opérations parsées
     */
    private ObjectNode buildJson() {
        ObjectNode root = objectMapper.createObjectNode();
        
        // Section tables
        ObjectNode tablesNode = objectMapper.createObjectNode();
        for (Map.Entry<String, String> entry : tableDefinitions.entrySet()) {
            tablesNode.put(entry.getKey(), entry.getValue());
        }
        root.set("tables", tablesNode);
        
        // Section plan (on prend la dernière opération comme plan principal)
        if (!operations.isEmpty()) {
            String lastOperation = operations.get(operations.size() - 1);
            String[] parts = lastOperation.split("=");
            if (parts.length == 2) {
                String resultVar = parts[0].trim();
                ObjectNode planNode = buildPlanNode(resultVar);
                root.set("plan", planNode);
            }
        }
        
        return root;
    }
    
    /**
     * Construit récursivement le nœud de plan
     */
    private ObjectNode buildPlanNode(String operationRef) {
        // Si c'est une référence à une variable (R1, R2, etc.)
        if (variableMap.containsKey(operationRef)) {
            String operation = variableMap.get(operationRef);
            return buildPlanNodeFromOperation(operation);
        }
        
        // Sinon, c'est une opération directe
        return buildPlanNodeFromOperation(operationRef);
    }
    
   
    private ObjectNode buildPlanNodeFromOperation(String operation) {
    String[] tokens = operation.trim().split("\\s+");
    
    if (tokens.length < 1) {
        throw new IllegalArgumentException("Operation invalide: " + operation);
    }
    
    String operator = tokens[0].toUpperCase();
    
    switch (operator) {
        case "SELECT":
            return buildSelectNode(tokens);
        case "PROJ":
            return buildProjectNode(tokens);
        case "JOIN":
            return buildJoinNode(tokens);
        default:
            // Si ce n'est pas un opérateur, c'est probablement une table (SCAN)
            // Vérifier si c'est une table définie ou une variable
            if (tableDefinitions.containsKey(operation.trim()) || variableMap.containsKey(operation.trim())) {
                return buildScanNode(operation.trim());
            } else {
                throw new IllegalArgumentException("Operation ou table inconnue: " + operation);
            }
    }
}
    
    private ObjectNode buildScanNode(String tableName) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("type", "SCAN");
        node.put("table", tableName);
        return node;
    }
    
    private ObjectNode buildSelectNode(String[] tokens) {
        
        if (tokens.length < 5) {
            throw new IllegalArgumentException("SELECT invalide: " + String.join(" ", tokens));
        }
        
        ObjectNode node = objectMapper.createObjectNode();
        node.put("type", "SELECT");
        
      
        String predicate = tokens[2] + " " + tokens[3] + " " + tokens[4];
        node.put("predicate", predicate);
        
        
        ObjectNode inputNode = buildPlanNode(tokens[1]);
        node.set("input", inputNode);
        
        return node;
    }
    
    private ObjectNode buildProjectNode(String[] tokens) {
        
        if (tokens.length < 3) {
            throw new IllegalArgumentException("PROJ invalide: " + String.join(" ", tokens));
        }
        
        ObjectNode node = objectMapper.createObjectNode();
        node.put("type", "PROJECT");
        
        // Colonnes
        List<String> columns = new ArrayList<>();
        for (int i = 2; i < tokens.length; i++) {
            columns.add(tokens[i]);
        }
        node.putPOJO("columns", columns);
        
        // Input
        ObjectNode inputNode = buildPlanNode(tokens[1]);
        node.set("input", inputNode);
        
        return node;
    }
    
    private ObjectNode buildJoinNode(String[] tokens) {
        // Format: JOIN table1 table2 column1 column2
        if (tokens.length < 5) {
            throw new IllegalArgumentException("JOIN invalide: " + String.join(" ", tokens));
        }
        
        ObjectNode node = objectMapper.createObjectNode();
        node.put("type", "JOIN");
        
        // Left input
        ObjectNode leftNode = buildPlanNode(tokens[1]);
        node.set("left", leftNode);
        
        // Right input  
        ObjectNode rightNode = buildPlanNode(tokens[2]);
        node.set("right", rightNode);
        
        node.put("onLeft", tokens[3]);
        node.put("onRight", tokens[4]);
        
        return node;
    }
}