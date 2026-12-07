package com.darkmatter.nexora.database;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDao_Impl implements AppDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FavouriteEntity> __insertionAdapterOfFavouriteEntity;

  private final EntityInsertionAdapter<RecentToolEntity> __insertionAdapterOfRecentToolEntity;

  private final EntityInsertionAdapter<SearchHistoryEntity> __insertionAdapterOfSearchHistoryEntity;

  private final EntityInsertionAdapter<NoteEntity> __insertionAdapterOfNoteEntity;

  private final EntityInsertionAdapter<TaskEntity> __insertionAdapterOfTaskEntity;

  private final EntityInsertionAdapter<CalculatorHistoryEntity> __insertionAdapterOfCalculatorHistoryEntity;

  private final SharedSQLiteStatement __preparedStmtOfRemoveFavourite;

  private final SharedSQLiteStatement __preparedStmtOfClearSearchHistory;

  private final SharedSQLiteStatement __preparedStmtOfSetTaskCompleted;

  private final SharedSQLiteStatement __preparedStmtOfClearHistory;

  public AppDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFavouriteEntity = new EntityInsertionAdapter<FavouriteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `favourites` (`toolId`,`createdAt`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final FavouriteEntity entity) {
        if (entity.toolId == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.toolId);
        }
        statement.bindLong(2, entity.createdAt);
      }
    };
    this.__insertionAdapterOfRecentToolEntity = new EntityInsertionAdapter<RecentToolEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `recent_tools` (`toolId`,`lastUsedAt`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final RecentToolEntity entity) {
        if (entity.toolId == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.toolId);
        }
        statement.bindLong(2, entity.lastUsedAt);
      }
    };
    this.__insertionAdapterOfSearchHistoryEntity = new EntityInsertionAdapter<SearchHistoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `search_history` (`id`,`query`,`searchedAt`) VALUES (nullif(?, 0),?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final SearchHistoryEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.query == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.query);
        }
        statement.bindLong(3, entity.searchedAt);
      }
    };
    this.__insertionAdapterOfNoteEntity = new EntityInsertionAdapter<NoteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `notes` (`id`,`title`,`content`,`updatedAt`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final NoteEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.title == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.title);
        }
        if (entity.content == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.content);
        }
        statement.bindLong(4, entity.updatedAt);
      }
    };
    this.__insertionAdapterOfTaskEntity = new EntityInsertionAdapter<TaskEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `tasks` (`id`,`title`,`completed`,`createdAt`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final TaskEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.title == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.title);
        }
        final int _tmp = entity.completed ? 1 : 0;
        statement.bindLong(3, _tmp);
        statement.bindLong(4, entity.createdAt);
      }
    };
    this.__insertionAdapterOfCalculatorHistoryEntity = new EntityInsertionAdapter<CalculatorHistoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `calculator_history` (`id`,`expression`,`result`,`createdAt`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CalculatorHistoryEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.expression == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.expression);
        }
        if (entity.result == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.result);
        }
        statement.bindLong(4, entity.createdAt);
      }
    };
    this.__preparedStmtOfRemoveFavourite = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM favourites WHERE toolId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearSearchHistory = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM search_history";
        return _query;
      }
    };
    this.__preparedStmtOfSetTaskCompleted = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tasks SET completed = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearHistory = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM recent_tools";
        return _query;
      }
    };
  }

  @Override
  public void setFavourite(final FavouriteEntity entity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfFavouriteEntity.insert(entity);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void setRecent(final RecentToolEntity entity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfRecentToolEntity.insert(entity);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void addSearch(final SearchHistoryEntity entity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfSearchHistoryEntity.insert(entity);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void addNote(final NoteEntity entity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfNoteEntity.insert(entity);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long addTask(final TaskEntity entity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfTaskEntity.insertAndReturnId(entity);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void addCalculation(final CalculatorHistoryEntity entity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfCalculatorHistoryEntity.insert(entity);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void removeFavourite(final String toolId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfRemoveFavourite.acquire();
    int _argIndex = 1;
    if (toolId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, toolId);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfRemoveFavourite.release(_stmt);
    }
  }

  @Override
  public void clearSearchHistory() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfClearSearchHistory.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfClearSearchHistory.release(_stmt);
    }
  }

  @Override
  public void setTaskCompleted(final long id, final boolean completed) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfSetTaskCompleted.acquire();
    int _argIndex = 1;
    final int _tmp = completed ? 1 : 0;
    _stmt.bindLong(_argIndex, _tmp);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfSetTaskCompleted.release(_stmt);
    }
  }

  @Override
  public void clearHistory() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfClearHistory.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfClearHistory.release(_stmt);
    }
  }

  @Override
  public List<FavouriteEntity> getFavourites() {
    final String _sql = "SELECT * FROM favourites ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfToolId = CursorUtil.getColumnIndexOrThrow(_cursor, "toolId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final List<FavouriteEntity> _result = new ArrayList<FavouriteEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final FavouriteEntity _item;
        final String _tmpToolId;
        if (_cursor.isNull(_cursorIndexOfToolId)) {
          _tmpToolId = null;
        } else {
          _tmpToolId = _cursor.getString(_cursorIndexOfToolId);
        }
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item = new FavouriteEntity(_tmpToolId,_tmpCreatedAt);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public boolean isFavourite(final String toolId) {
    final String _sql = "SELECT EXISTS(SELECT 1 FROM favourites WHERE toolId = ?)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (toolId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, toolId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final boolean _result;
      if (_cursor.moveToFirst()) {
        final int _tmp;
        _tmp = _cursor.getInt(0);
        _result = _tmp != 0;
      } else {
        _result = false;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<RecentToolEntity> getRecents() {
    final String _sql = "SELECT * FROM recent_tools ORDER BY lastUsedAt DESC LIMIT 12";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfToolId = CursorUtil.getColumnIndexOrThrow(_cursor, "toolId");
      final int _cursorIndexOfLastUsedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastUsedAt");
      final List<RecentToolEntity> _result = new ArrayList<RecentToolEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final RecentToolEntity _item;
        final String _tmpToolId;
        if (_cursor.isNull(_cursorIndexOfToolId)) {
          _tmpToolId = null;
        } else {
          _tmpToolId = _cursor.getString(_cursorIndexOfToolId);
        }
        final long _tmpLastUsedAt;
        _tmpLastUsedAt = _cursor.getLong(_cursorIndexOfLastUsedAt);
        _item = new RecentToolEntity(_tmpToolId,_tmpLastUsedAt);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<SearchHistoryEntity> getSearchHistory() {
    final String _sql = "SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 20";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfQuery = CursorUtil.getColumnIndexOrThrow(_cursor, "query");
      final int _cursorIndexOfSearchedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "searchedAt");
      final List<SearchHistoryEntity> _result = new ArrayList<SearchHistoryEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final SearchHistoryEntity _item;
        final String _tmpQuery;
        if (_cursor.isNull(_cursorIndexOfQuery)) {
          _tmpQuery = null;
        } else {
          _tmpQuery = _cursor.getString(_cursorIndexOfQuery);
        }
        final long _tmpSearchedAt;
        _tmpSearchedAt = _cursor.getLong(_cursorIndexOfSearchedAt);
        _item = new SearchHistoryEntity(_tmpQuery,_tmpSearchedAt);
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<NoteEntity> getNotes() {
    final String _sql = "SELECT * FROM notes ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final List<NoteEntity> _result = new ArrayList<NoteEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final NoteEntity _item;
        final String _tmpTitle;
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _tmpTitle = null;
        } else {
          _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
        }
        final String _tmpContent;
        if (_cursor.isNull(_cursorIndexOfContent)) {
          _tmpContent = null;
        } else {
          _tmpContent = _cursor.getString(_cursorIndexOfContent);
        }
        final long _tmpUpdatedAt;
        _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        _item = new NoteEntity(_tmpTitle,_tmpContent,_tmpUpdatedAt);
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<TaskEntity> getTasks() {
    final String _sql = "SELECT * FROM tasks ORDER BY completed ASC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "completed");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final List<TaskEntity> _result = new ArrayList<TaskEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final TaskEntity _item;
        final String _tmpTitle;
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _tmpTitle = null;
        } else {
          _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
        }
        final boolean _tmpCompleted;
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfCompleted);
        _tmpCompleted = _tmp != 0;
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item = new TaskEntity(_tmpTitle,_tmpCompleted,_tmpCreatedAt);
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<CalculatorHistoryEntity> getCalculations() {
    final String _sql = "SELECT * FROM calculator_history ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfExpression = CursorUtil.getColumnIndexOrThrow(_cursor, "expression");
      final int _cursorIndexOfResult = CursorUtil.getColumnIndexOrThrow(_cursor, "result");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final List<CalculatorHistoryEntity> _result = new ArrayList<CalculatorHistoryEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final CalculatorHistoryEntity _item;
        final String _tmpExpression;
        if (_cursor.isNull(_cursorIndexOfExpression)) {
          _tmpExpression = null;
        } else {
          _tmpExpression = _cursor.getString(_cursorIndexOfExpression);
        }
        final String _tmpResult;
        if (_cursor.isNull(_cursorIndexOfResult)) {
          _tmpResult = null;
        } else {
          _tmpResult = _cursor.getString(_cursorIndexOfResult);
        }
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item = new CalculatorHistoryEntity(_tmpExpression,_tmpResult,_tmpCreatedAt);
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
