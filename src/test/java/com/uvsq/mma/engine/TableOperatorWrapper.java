package com.uvsq.mma.engine;

import com.uvsq.mma.model.Table;

/**
 * Permet d'utiliser une Table existante comme un Operator.
 */
public class TableOperatorWrapper extends Operator {
    private final Table table;

    public TableOperatorWrapper(Table table) {
        this.table = table;
    }

    @Override
    public Table execute() {
        return table;
    }
}
