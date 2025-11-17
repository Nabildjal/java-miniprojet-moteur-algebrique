package fr.uvsq.mma.parser;

import java.util.List;

/**
 * Représente un nœud dans l'arbre de plan d'exécution.
 */
public class PlanNode {
    private final String type;
    private final List<String> columns;
    private final String predicate;
    private final String table;
    private final PlanNode input;
    private final PlanNode left;
    private final PlanNode right;
    private final String onLeft;
    private final String onRight;
    
    // Constructeur privé - utiliser le Builder
    private PlanNode(Builder builder) {
        this.type = builder.type;
        this.columns = builder.columns;
        this.predicate = builder.predicate;
        this.table = builder.table;
        this.input = builder.input;
        this.left = builder.left;
        this.right = builder.right;
        this.onLeft = builder.onLeft;
        this.onRight = builder.onRight;
    }
    
    // Getters
    public String getType() { return type; }
    public List<String> getColumns() { return columns; }
    public String getPredicate() { return predicate; }
    public String getTable() { return table; }
    public PlanNode getInput() { return input; }
    public PlanNode getLeft() { return left; }
    public PlanNode getRight() { return right; }
    public String getOnLeft() { return onLeft; }
    public String getOnRight() { return onRight; }
    
    // Builder pattern pour construction facile
    public static class Builder {
        private String type;
        private List<String> columns;
        private String predicate;
        private String table;
        private PlanNode input;
        private PlanNode left;
        private PlanNode right;
        private String onLeft;
        private String onRight;
        
        public Builder type(String type) {
            this.type = type;
            return this;
        }
        
        public Builder columns(List<String> columns) {
            this.columns = columns;
            return this;
        }
        
        public Builder predicate(String predicate) {
            this.predicate = predicate;
            return this;
        }
        
        public Builder table(String table) {
            this.table = table;
            return this;
        }
        
        public Builder input(PlanNode input) {
            this.input = input;
            return this;
        }
        
        public Builder left(PlanNode left) {
            this.left = left;
            return this;
        }
        
        public Builder right(PlanNode right) {
            this.right = right;
            return this;
        }
        
        public Builder onLeft(String onLeft) {
            this.onLeft = onLeft;
            return this;
        }
        
        public Builder onRight(String onRight) {
            this.onRight = onRight;
            return this;
        }
        
        public PlanNode build() {
            return new PlanNode(this);
        }
    }
    
    @Override
    public String toString() {
        return "PlanNode{type='" + type + "'}";
    }
}