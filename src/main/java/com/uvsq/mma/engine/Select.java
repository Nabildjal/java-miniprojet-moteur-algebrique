package com.uvsq.mma.engine;

import com.uvsq.mma.model.Row;
import com.uvsq.mma.model.Table;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Select extends Operator {
    private final Operator input;
    private final Predicate<Row> condition;

    public Select(Operator input, Predicate<Row> condition) {
        this.input = input;
        this.condition = condition;
    }

    @Override
    public Table execute() {
        Table inputTable = input.execute();
        List<Row> filteredRows = inputTable.getRows()
                .stream()
                .filter(condition)
                .collect(Collectors.toList());
        return new Table(inputTable.getColumns(), filteredRows);
    }
}
