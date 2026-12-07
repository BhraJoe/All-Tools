package com.darkmatter.nexora.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "calculator_history")
public class CalculatorHistoryEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String expression;
    public String result;
    public long createdAt;

    public CalculatorHistoryEntity(String expression, String result, long createdAt) {
        this.expression = expression;
        this.result = result;
        this.createdAt = createdAt;
    }
}
