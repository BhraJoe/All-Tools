package com.darkmatter.nexora.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "search_history")
public class SearchHistoryEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String query;
    public long searchedAt;

    public SearchHistoryEntity(String query, long searchedAt) {
        this.query = query;
        this.searchedAt = searchedAt;
    }
}
