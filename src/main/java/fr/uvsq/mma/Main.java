package fr.uvsq.mma;

import java.nio.file.Path;
import java.nio.file.Paths;

import fr.uvsq.mma.io.CsvWriter;
import fr.uvsq.mma.model.Table;
import fr.uvsq.mma.operators.Operator;
import fr.uvsq.mma.parser.AlgToJsonTranslator;
import fr.uvsq.mma.parser.JsonQueryParser;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java -jar mma.jar <fichier-requete>");
            System.out.println("Exemple: java -jar mma.jar requete.json");
            System.out.println("Exemple: java -jar mma.jar requete.alg");
            return;
        }
        
        String filename = args[0];
        System.out.println("Traitement du fichier: " + filename);
        
        try {
            if (filename.endsWith(".json")) {
                processJsonQuery(filename);
            } else if (filename.endsWith(".alg")) {
                processAlgQuery(filename);
            } else {
                System.out.println("Format non supporte: " + filename);
                System.out.println("Formats supportes: .json, .alg");
            }
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void processJsonQuery(String filename) {
        try {
            System.out.println("Parsing de la requete JSON: " + filename);
            
            JsonQueryParser parser = new JsonQueryParser();
            Operator queryPlan = parser.parseQuery(filename);
            
            System.out.println("Execution du plan de requete...");
            Table result = queryPlan.execute();
            
            System.out.println("Resultat: " + result.getRowCount() + " lignes");
            
            // Creer le dossier results s'il n'existe pas
            Path resultsDir = Paths.get("results");
            if (!resultsDir.toFile().exists()) {
                resultsDir.toFile().mkdirs();
            }
            
            // Ecrire le resultat
            Path outputPath = Paths.get("results/output.csv");
            CsvWriter writer = new CsvWriter();
            writer.writeTable(result, outputPath);
            
            System.out.println("Resultat ecrit dans: " + outputPath);
            System.out.println("Requete executee avec succes !");
            
        } catch (Exception e) {
            System.err.println("Erreur lors du traitement JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void processAlgQuery(String filename) {
        try {
            System.out.println("Traduction du fichier ALG: " + filename);
            
            AlgToJsonTranslator translator = new AlgToJsonTranslator();
            translator.translate(filename);
            
            String jsonFilename = filename.replace(".alg", ".json");
            System.out.println("Traduction terminee: " + jsonFilename);
            System.out.println("Le fichier JSON a ete cree. Utilisez-le pour executer la requete.");
            
        } catch (Exception e) {
            System.err.println("Erreur lors de la traduction ALG: " + e.getMessage());
            e.printStackTrace();
        }
    }
}