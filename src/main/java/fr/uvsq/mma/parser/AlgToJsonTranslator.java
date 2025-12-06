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
    
    
    public void translate(String algFilePath) throws IOException {
        
        List<String> lines = Files.readAllLines(Paths.get(algFilePath));
        
        
        parseAlgContent(lines);
        
        
        ObjectNode jsonResult = buildJson();
        
        
        String jsonFilePath = algFilePath.replace(".alg", ".json");
        objectMapper.writerWithDefaultPrettyPrinter()
                   .writeValue(Paths.get(jsonFilePath).toFile(), jsonResult);
        
        System.out.println("Traduction terminee: " + jsonFilePath);
    }
    
    
    private void parseAlgContent(List<String> lines) {
    for (String line : lines) {
        line = line.trim();
        
        
        if (line.isEmpty()) {
            continue;
        }
        
        
        if (line.contains(":")) {
            // Définition de table: "users: users.csv"
            parseTableDefinition(line);
        } else if (line.contains("=")) {
            // Opération: "R1 = SELECT users age < 25"
            parseOperation(line);
        }
    }
}
private void parseTableDefinition(String line) {
        String[] parts = line.split(":");
        if (parts.length == 2) {
            String tableName = parts[0].trim();
            String csvFile = parts[1].trim();
            tableDefinitions.put(tableName, csvFile);
        }
    }
    
    
  private void parseOperation(String line) {
        operations.add(line);
        String[] parts = line.split("=");
        if (parts.length == 2) {
            String variable = parts[0].trim();
            String operation = parts[1].trim();
            variableMap.put(variable, operation);
        }
    }
    
    
    private ObjectNode buildJson() {
        ObjectNode root = objectMapper.createObjectNode();
        
        
        ObjectNode tablesNode = objectMapper.createObjectNode();
        for (Map.Entry<String, String> entry : tableDefinitions.entrySet()) {
            tablesNode.put(entry.getKey(), entry.getValue());
        }
        root.set("tables", tablesNode);
        
        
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
    
   
    private ObjectNode buildPlanNode(String operationRef) {
        // Si c'est une référence à une variable (R1, R2, etc.)
        if (variableMap.containsKey(operationRef)) {
            String operation = variableMap.get(operationRef);
            return buildPlanNodeFromOperation(operation);
        }
        
        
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
        
        
        List<String> columns = new ArrayList<>();
        for (int i = 2; i < tokens.length; i++) {
            columns.add(tokens[i]);
        }
        node.putPOJO("columns", columns);
        
        
        ObjectNode inputNode = buildPlanNode(tokens[1]);
        node.set("input", inputNode);
        
        return node;
    }
    
    private ObjectNode buildJoinNode(String[] tokens) {
        
        if (tokens.length < 5) {
            throw new IllegalArgumentException("JOIN invalide: " + String.join(" ", tokens));
        }
        
        ObjectNode node = objectMapper.createObjectNode();
        node.put("type", "JOIN");
        
        
        ObjectNode leftNode = buildPlanNode(tokens[1]);
        node.set("left", leftNode);
        
        ObjectNode rightNode = buildPlanNode(tokens[2]);
        node.set("right", rightNode);
        
        node.put("onLeft", tokens[3]);
        node.put("onRight", tokens[4]);
        
        return node;
    }
}
