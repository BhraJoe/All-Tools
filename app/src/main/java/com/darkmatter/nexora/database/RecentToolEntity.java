package com.darkmatter.nexora.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "recent_tools")
public class RecentToolEntity {
    @PrimaryKey
    @NonNull
    public String toolId;
    public long lastUsedAt;

    public RecentToolEntity(String toolId, long lastUsedAt) {
        this.toolId = toolId;
        this.lastUsedAt = lastUsedAt;
    }
}
