package fr.uvsq.mma.parser;

import java.util.Map;

/**
 * Représente une requête complète avec ses tables et son plan d'exécution.
 */
public class QueryPlan {
    private final Map<String, String> tables;
    private final PlanNode plan;
    
    public QueryPlan(Map<String, String> tables, PlanNode plan) {
        this.tables = tables;
        this.plan = plan;
    }
    
    public Map<String, String> getTables() {
        return tables;
    }
    
    public PlanNode getPlan() {
        return plan;
    }
    
    @Override
    public String toString() {
        return "QueryPlan{tables=" + tables + ", plan=" + plan + "}";
    }
}