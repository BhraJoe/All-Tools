package com.darkmatter.nexora.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class NoteEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String title;
    public String content;
    public long updatedAt;

    public NoteEntity(String title, String content, long updatedAt) {
        this.title = title;
        this.content = content;
        this.updatedAt = updatedAt;
    }
}
