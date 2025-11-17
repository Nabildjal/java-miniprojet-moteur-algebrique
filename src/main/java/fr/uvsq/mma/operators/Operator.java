package fr.uvsq.mma.operators;

import fr.uvsq.mma.model.Table;

/**
 * Interface commune pour tous les opérateurs algébriques.
 * Suit l'approche fonctionnelle : chaque opérateur prend une entrée
 * et produit une nouvelle table sans modifier l'originale.
 */
@FunctionalInterface
public interface Operator {
    /**
     * Exécute l'opérateur et retourne une nouvelle table résultat
     */
    Table execute();
}