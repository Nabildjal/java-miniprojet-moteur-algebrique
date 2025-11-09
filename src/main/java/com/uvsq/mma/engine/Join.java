package com.uvsq.mma.engine;

import com.uvsq.mma.model.Row;
import com.uvsq.mma.model.Table;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



public class Join extends Operator {
    private final Operator left;
    private final Operator right;
    private final String onLeft;
    private final String onRight;

    public Join(Operator left, Operator right, String onLeft, String onRight) {
        this.left = left;
        this.right = right;
        this.onLeft = onLeft;
        this.onRight = onRight;
    }

    @Override
    public Table execute() {
        Table leftTable = left.execute();
        Table rightTable = right.execute();

        List<String> columns = new ArrayList<>();
        columns.addAll(leftTable.getColumns());
        columns.addAll(rightTable.getColumns());

        List<Row> joinedRows = new ArrayList<>();
        for (Row leftRow : leftTable.getRows()) {
            for (Row rightRow : rightTable.getRows()) {
                if (leftRow.get(onLeft).equals(rightRow.get(onRight))) {
                    Map<String, String> merged = new HashMap<>();
                    merged.putAll(leftRow.getValues());
                    merged.putAll(rightRow.getValues());
                    joinedRows.add(new Row(merged));
                }
            }
        }
        return new Table(columns, joinedRows);
    }
}
