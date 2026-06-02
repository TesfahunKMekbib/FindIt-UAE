package group12.adu.ac.findituae;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FindItUAE.db";
    private static final int DATABASE_VERSION = 2;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_NAME = "name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PHONE = "phone";
    private static final String COLUMN_USER_PASSWORD = "password";

    // Reports table
    private static final String TABLE_REPORTS = "reports";
    private static final String COLUMN_REPORT_ID = "id";
    private static final String COLUMN_REPORT_TITLE = "title";
    private static final String COLUMN_REPORT_CATEGORY = "category";
    private static final String COLUMN_REPORT_LOCATION = "location";
    private static final String COLUMN_REPORT_DATE = "date";
    private static final String COLUMN_REPORT_DESCRIPTION = "description";
    private static final String COLUMN_REPORT_TYPE = "type"; // LOST or FOUND
    private static final String COLUMN_REPORT_USER_EMAIL = "user_email";
    private static final String COLUMN_REPORT_USER_NAME = "user_name";
    private static final String COLUMN_REPORT_IMAGE = "image_path";
    private static final String COLUMN_REPORT_LATITUDE = "latitude";
    private static final String COLUMN_REPORT_LONGITUDE = "longitude";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_NAME + " TEXT,"
                + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
                + COLUMN_USER_PHONE + " TEXT,"
                + COLUMN_USER_PASSWORD + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_REPORTS_TABLE = "CREATE TABLE " + TABLE_REPORTS + "("
                + COLUMN_REPORT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_REPORT_TITLE + " TEXT,"
                + COLUMN_REPORT_CATEGORY + " TEXT,"
                + COLUMN_REPORT_LOCATION + " TEXT,"
                + COLUMN_REPORT_DATE + " TEXT,"
                + COLUMN_REPORT_DESCRIPTION + " TEXT,"
                + COLUMN_REPORT_TYPE + " TEXT,"
                + COLUMN_REPORT_USER_EMAIL + " TEXT,"
                + COLUMN_REPORT_USER_NAME + " TEXT,"
                + COLUMN_REPORT_IMAGE + " TEXT,"
                + COLUMN_REPORT_LATITUDE + " REAL,"
                + COLUMN_REPORT_LONGITUDE + " REAL" + ")";
        db.execSQL(CREATE_REPORTS_TABLE);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPORTS);
        onCreate(db);
    }

    // User Operations
    public boolean registerUser(String name, String email, String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, name);
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PHONE, phone);
        values.put(COLUMN_USER_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_USER_EMAIL + " = ?" + " AND " + COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};
        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_NAME};
        String selection = COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        String name = "";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }

    public String getUserPhone(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_PHONE};
        String selection = COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        String phone = "";
        if (cursor.moveToFirst()) {
            phone = cursor.getString(0);
        }
        cursor.close();
        return phone;
    }

    // Report Operations
    public boolean addReport(String title, String category, String location, String date, String description, String type, String userEmail, String userName, String imagePath, double latitude, double longitude) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_REPORT_TITLE, title);
        values.put(COLUMN_REPORT_CATEGORY, category);
        values.put(COLUMN_REPORT_LOCATION, location);
        values.put(COLUMN_REPORT_DATE, date);
        values.put(COLUMN_REPORT_DESCRIPTION, description);
        values.put(COLUMN_REPORT_TYPE, type);
        values.put(COLUMN_REPORT_USER_EMAIL, userEmail);
        values.put(COLUMN_REPORT_USER_NAME, userName);
        values.put(COLUMN_REPORT_IMAGE, imagePath);
        values.put(COLUMN_REPORT_LATITUDE, latitude);
        values.put(COLUMN_REPORT_LONGITUDE, longitude);

        long result = db.insert(TABLE_REPORTS, null, values);
        return result != -1;
    }


    public Cursor getAllReports() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_REPORTS + " ORDER BY " + COLUMN_REPORT_ID + " DESC", null);
    }

    public Cursor getReportsByType(String type) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_REPORTS + " WHERE " + COLUMN_REPORT_TYPE + " = ? ORDER BY " + COLUMN_REPORT_ID + " DESC", new String[]{type});
    }

    public Cursor getUserReports(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_REPORTS + " WHERE " + COLUMN_REPORT_USER_EMAIL + " = ? ORDER BY " + COLUMN_REPORT_ID + " DESC", new String[]{userEmail});
    }

    public boolean updateReportType(int reportId, String newType) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_REPORT_TYPE, newType);
        
        int result = db.update(TABLE_REPORTS, values, COLUMN_REPORT_ID + " = ?", new String[]{String.valueOf(reportId)});
        return result > 0;
    }
}

