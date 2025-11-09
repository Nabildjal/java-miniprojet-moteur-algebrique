package com.uvsq.mma.engine;

import com.uvsq.mma.model.Row;
import com.uvsq.mma.model.Table;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Project extends Operator {
    private final Operator input;
    private final List<String> selectedColumns;

    public Project(Operator input, List<String> selectedColumns) {
        this.input = input;
        this.selectedColumns = selectedColumns;
    }

    @Override
    public Table execute() {
        Table inputTable = input.execute();
        List<Row> projectedRows = inputTable.getRows().stream()
                .map(row -> new Row(
                        row.getValues().entrySet().stream()
                                .filter(e -> selectedColumns.contains(e.getKey()))
                                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
                ))
                .collect(Collectors.toList());
        return new Table(selectedColumns, projectedRows);
    }
}
