package com.example.librarydb;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "library.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_BOOKS = "books";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_YEAR = "year_published";
    public static final String COL_AVAILABLE = "available";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_BOOKS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_AUTHOR + " TEXT NOT NULL, "
                + COL_YEAR + " INTEGER NOT NULL, "
                + COL_AVAILABLE + " INTEGER NOT NULL DEFAULT 1)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    // ---------- CREATE ----------
    public long addBook(String title, String author, int year, boolean available) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_BOOKS, null, toValues(title, author, year, available));
    }

    // ---------- READ ----------
    public List<Book> getAllBooks() {
        return query(null, null);
    }

    /** Title search (case-insensitive, partial match). */
    public List<Book> searchByTitle(String text) {
        return query(COL_TITLE + " LIKE ?", new String[]{"%" + text + "%"});
    }

    public int getBookCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_BOOKS, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // ---------- UPDATE ----------
    public int updateBook(long id, String title, String author, int year, boolean available) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_BOOKS, toValues(title, author, year, available),
                COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // ---------- DELETE ----------
    public int deleteBook(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_BOOKS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // ---------- helpers ----------
    private ContentValues toValues(String title, String author, int year, boolean available) {
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, title);
        v.put(COL_AUTHOR, author);
        v.put(COL_YEAR, year);
        v.put(COL_AVAILABLE, available ? 1 : 0);
        return v;
    }

    private List<Book> query(String where, String[] args) {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_BOOKS, null, where, args, null, null, COL_TITLE + " COLLATE NOCASE ASC")) {
            while (c.moveToNext()) {
                list.add(new Book(
                        c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_TITLE)),
                        c.getString(c.getColumnIndexOrThrow(COL_AUTHOR)),
                        c.getInt(c.getColumnIndexOrThrow(COL_YEAR)),
                        c.getInt(c.getColumnIndexOrThrow(COL_AVAILABLE)) == 1));
            }
        }
        return list;
    }
}