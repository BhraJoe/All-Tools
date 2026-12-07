package com.darkmatter.nexora.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AppDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void setFavourite(FavouriteEntity entity);

    @Query("DELETE FROM favourites WHERE toolId = :toolId")
    void removeFavourite(String toolId);

    @Query("SELECT * FROM favourites ORDER BY createdAt DESC")
    List<FavouriteEntity> getFavourites();

    @Query("SELECT EXISTS(SELECT 1 FROM favourites WHERE toolId = :toolId)")
    boolean isFavourite(String toolId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void setRecent(RecentToolEntity entity);

    @Query("SELECT * FROM recent_tools ORDER BY lastUsedAt DESC LIMIT 12")
    List<RecentToolEntity> getRecents();

    @Insert
    void addSearch(SearchHistoryEntity entity);

    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 20")
    List<SearchHistoryEntity> getSearchHistory();

    @Query("DELETE FROM search_history")
    void clearSearchHistory();

    @Insert
    void addNote(NoteEntity entity);

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    List<NoteEntity> getNotes();

    @Insert
    long addTask(TaskEntity entity);

    @Query("SELECT * FROM tasks ORDER BY completed ASC, createdAt DESC")
    List<TaskEntity> getTasks();

    @Query("UPDATE tasks SET completed = :completed WHERE id = :id")
    void setTaskCompleted(long id, boolean completed);

    @Insert
    void addCalculation(CalculatorHistoryEntity entity);

    @Query("SELECT * FROM calculator_history ORDER BY createdAt DESC")
    List<CalculatorHistoryEntity> getCalculations();

    @Query("DELETE FROM recent_tools")
    void clearHistory();
}
