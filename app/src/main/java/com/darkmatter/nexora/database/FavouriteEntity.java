package com.darkmatter.nexora.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "favourites")
public class FavouriteEntity {
    @PrimaryKey
    @NonNull
    public String toolId;
    public long createdAt;

    public FavouriteEntity(String toolId, long createdAt) {
        this.toolId = toolId;
        this.createdAt = createdAt;
    }
}
