package fr.uvsq.mma.parser;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.uvsq.mma.io.CsvReader;
import fr.uvsq.mma.model.Table;
import fr.uvsq.mma.operators.Join;
import fr.uvsq.mma.operators.Operator;
import fr.uvsq.mma.operators.Project;
import fr.uvsq.mma.operators.Scan;
import fr.uvsq.mma.operators.Select;

/**
 * Parse les fichiers JSON de requêtes et construit le plan d'exécution.
 */
public class JsonQueryParser {
    private final ObjectMapper objectMapper;
    private final CsvReader csvReader;
    private Map<String, Table> loadedTables;
    
    public JsonQueryParser() {
        this.objectMapper = new ObjectMapper();
        this.csvReader = new CsvReader();
        this.loadedTables = new HashMap<>();
    }
    
    /**
     * Parse un fichier JSON de requête et retourne l'opérateur racine.
     */
    public Operator parseQuery(String jsonFilePath) throws IOException {
        JsonNode rootNode = objectMapper.readTree(Paths.get(jsonFilePath).toFile());
        
        // Charger les tables
        loadTables(rootNode.get("tables"));
        
        // Construire le plan d'exécution
        JsonNode planNode = rootNode.get("plan");
        return buildOperator(planNode);
    }
    
    /**
     * Charge toutes les tables mentionnées dans la section "tables".
     */
    private void loadTables(JsonNode tablesNode) throws IOException {
        Iterator<Map.Entry<String, JsonNode>> fields = tablesNode.fields();
        
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            String tableName = entry.getKey();
            String csvFile = entry.getValue().asText();
            
            Table table = csvReader.readTable(tableName, Paths.get(csvFile));
            loadedTables.put(tableName, table);
        }
    }
    
    /**
     * Construit récursivement l'opérateur à partir d'un nœud JSON.
     */
    private Operator buildOperator(JsonNode node) {
        String type = node.get("type").asText();
        
        switch (type) {
            case "SCAN":
                return buildScanOperator(node);
                
            case "SELECT":
                return buildSelectOperator(node);
                
            case "PROJECT":
                return buildProjectOperator(node);
                
            case "JOIN":
                return buildJoinOperator(node);
                
            default:
                throw new IllegalArgumentException("Type d'opérateur non supporté: " + type);
        }
    }
    
    private Operator buildScanOperator(JsonNode node) {
        String tableName = node.get("table").asText();
        Table table = loadedTables.get(tableName);
        
        if (table == null) {
            throw new IllegalArgumentException("Table non trouvée: " + tableName);
        }
        
        return new Scan(table);
    }
    
    private Operator buildSelectOperator(JsonNode node) {
        Operator input = buildOperator(node.get("input"));
        String predicate = node.get("predicate").asText();
        
        // Parser le prédicat (ex: "age < 25")
        String[] parts = parsePredicate(predicate);
        String column = parts[0];
        String operator = parts[1];
        String value = parts[2];
        
        return new Select(input, column, operator, value);
    }
    
    private Operator buildProjectOperator(JsonNode node) {
        Operator input = buildOperator(node.get("input"));
        
        List<String> columns = new ArrayList<>();
        JsonNode columnsNode = node.get("columns");
        if (columnsNode.isArray()) {
            for (JsonNode columnNode : columnsNode) {
                columns.add(columnNode.asText());
            }
        }
        
        return new Project(input, columns);
    }
    
    private Operator buildJoinOperator(JsonNode node) {
        Operator left = buildOperator(node.get("left"));
        Operator right = buildOperator(node.get("right"));
        String onLeft = node.get("onLeft").asText();
        String onRight = node.get("onRight").asText();
        
        return new Join(left, right, onLeft, onRight);
    }
    
    /**
     * Parse un prédicat simple comme "age < 25" en [column, operator, value].
     */
    private String[] parsePredicate(String predicate) {
        // Supprimer les espaces
        predicate = predicate.replaceAll("\\s+", " ").trim();
        
        // Chercher les opérateurs
        String[] operators = {"<=", ">=", "=", "<", ">"};
        
        for (String op : operators) {
            int index = predicate.indexOf(op);
            if (index != -1) {
                String column = predicate.substring(0, index).trim();
                String value = predicate.substring(index + op.length()).trim();
                
                // Nettoyer les guillemets simples autour des strings
                if (value.startsWith("'") && value.endsWith("'")) {
                    value = value.substring(1, value.length() - 1);
                }
                
                return new String[]{column, op, value};
            }
        }
        
        throw new IllegalArgumentException("Prédicat non valide: " + predicate);
    }
}