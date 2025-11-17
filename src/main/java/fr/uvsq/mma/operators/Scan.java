package fr.uvsq.mma.operators;

import fr.uvsq.mma.model.Table;

/**
 * Opérateur SCAN - lit une table source.
 * C'est l'opérateur feuille dans l'arbre d'exécution.
 */
public class Scan implements Operator {
    private final Table table;
    
    public Scan(Table table) {
        this.table = table;
    }
    
    @Override
    public Table execute() {
        // Retourne la table telle quelle (approche fonctionnelle)
        return table;
    }
    
    public Table getTable() {
        return table;
    }
}