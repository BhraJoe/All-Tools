package com.darkmatter.nexora.database;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class AppRepository {
    private final AppDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public AppRepository(Context context) {
        dao = AllToolsDatabase.getInstance(context).appDao();
    }

    public void addRecent(String toolId) {
        executor.execute(() -> dao.setRecent(new RecentToolEntity(toolId, System.currentTimeMillis())));
    }

    public void setFavourite(String toolId, boolean favourite) {
        executor.execute(() -> {
            if (favourite) dao.setFavourite(new FavouriteEntity(toolId, System.currentTimeMillis()));
            else dao.removeFavourite(toolId);
        });
    }

    public void isFavourite(String toolId, Consumer<Boolean> callback) {
        executor.execute(() -> {
            boolean favourite = dao.isFavourite(toolId);
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(favourite));
        });
    }

    public void toggleFavourite(String toolId, Consumer<Boolean> callback) {
        executor.execute(() -> {
            boolean favourite = dao.isFavourite(toolId);
            if (favourite) {
                dao.removeFavourite(toolId);
            } else {
                dao.setFavourite(new FavouriteEntity(toolId, System.currentTimeMillis()));
            }
            boolean updatedFavourite = !favourite;
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(updatedFavourite));
        });
    }

    public void getFavourites(Consumer<List<FavouriteEntity>> callback) {
        executor.execute(() -> {
            List<FavouriteEntity> favourites = dao.getFavourites();
            new Handler(Looper.getMainLooper()).post(() -> callback.accept(favourites));
        });
    }

    public void addCalculation(String expression, String result) {
        executor.execute(() -> dao.addCalculation(
                new CalculatorHistoryEntity(expression, result, System.currentTimeMillis())));
    }

    public void addNote(String title, String content) {
        executor.execute(() -> dao.addNote(
                new NoteEntity(title, content, System.currentTimeMillis())));
    }

    public void addTask(String title) {
        executor.execute(() -> dao.addTask(
                new TaskEntity(title, false, System.currentTimeMillis())));
    }

    public void clearHistory() {
        executor.execute(() -> dao.clearHistory());
    }

    public void clearSearchHistory() {
        executor.execute(() -> dao.clearSearchHistory());
    }

    public void addSearch(String query) {
        executor.execute(() -> dao.addSearch(
                new SearchHistoryEntity(query, System.currentTimeMillis())));
    }
}
