package com.praktik.projct_usk;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "project_usk.db";
    private static final int DATABASE_VERSION = 1;

    // Nama Tabel
    public static final String TABLE_USERS = "users";

    // Field Tabel
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_NAMA = "nama";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_NOMOR_TELEPON = "nomor_telepon";

    // SQL pembuatan tabel dengan ID auto increment
    private static final String CREATE_TABLE_USERS = "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_USERNAME + " TEXT UNIQUE, "
            + COLUMN_NAMA + " TEXT, "
            + COLUMN_PASSWORD + " TEXT, "
            + COLUMN_NOMOR_TELEPON + " TEXT"
            + ");";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // Registrasi User baru (password dienkripsi sebelum disimpan)
    public synchronized long registerUser(String username, String nama, String rawPassword, String nomorTelepon) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_NAMA, nama);
        values.put(COLUMN_PASSWORD, SecurityUtils.hashPassword(rawPassword));
        values.put(COLUMN_NOMOR_TELEPON, nomorTelepon);

        return db.insert(TABLE_USERS, null, values);
    }

    // Cek apakah username sudah terdaftar
    public synchronized boolean checkUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID},
                COLUMN_USERNAME + " = ?", new String[]{username}, null, null, null)) {
            return cursor.getCount() > 0;
        }
    }

    // Validasi Login (mencocokkan username dan hash password)
    public synchronized User loginUser(String username, String rawPassword) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedPassword = SecurityUtils.hashPassword(rawPassword);

        try (Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_USERNAME, COLUMN_NAMA, COLUMN_PASSWORD, COLUMN_NOMOR_TELEPON},
                COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?",
                new String[]{username, hashedPassword}, null, null, null)) {

            if (cursor.moveToFirst()) {
                User user = new User();
                user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)));
                user.setNama(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA)));
                user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)));
                user.setNomorTelepon(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMOR_TELEPON)));
                return user;
            }
        }
        return null;
    }

    // Ambil Data User berdasarkan ID
    public synchronized User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_USERNAME, COLUMN_NAMA, COLUMN_PASSWORD, COLUMN_NOMOR_TELEPON},
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, null)) {

            if (cursor.moveToFirst()) {
                User user = new User();
                user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)));
                user.setNama(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA)));
                user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)));
                user.setNomorTelepon(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMOR_TELEPON)));
                return user;
            }
        }
        return null;
    }

    // Update Data Profile User (Nama & Nomor Telepon, optional Password baru)
    public synchronized int updateUser(int userId, String nama, String nomorTelepon, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAMA, nama);
        values.put(COLUMN_NOMOR_TELEPON, nomorTelepon);

        if (newPassword != null && !newPassword.trim().isEmpty()) {
            values.put(COLUMN_PASSWORD, SecurityUtils.hashPassword(newPassword));
        }

        return db.update(TABLE_USERS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
    }
}
