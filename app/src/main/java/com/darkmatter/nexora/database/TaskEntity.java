package com.darkmatter.nexora.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String title;
    public boolean completed;
    public long createdAt;

    public TaskEntity(String title, boolean completed, long createdAt) {
        this.title = title;
        this.completed = completed;
        this.createdAt = createdAt;
    }
}
