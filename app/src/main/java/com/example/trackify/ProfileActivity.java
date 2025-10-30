package com.example.trackify;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etNewPassword;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = DatabaseHelper.getInstance(this); // Use singleton pattern instead of new
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etNewPassword = findViewById(R.id.et_new_password);

        userEmail = getIntent().getStringExtra("user_email");
        if (userEmail != null) {
            loadUserDetails();
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
        }

        findViewById(R.id.btn_save).setOnClickListener(v -> {
            String newPassword = etNewPassword.getText().toString().trim();
            if (!newPassword.isEmpty()) {
                updatePassword(newPassword);
            } else {
                Toast.makeText(this, "No changes to save", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadUserDetails() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columns = {DatabaseHelper.COLUMN_USERNAME, DatabaseHelper.COLUMN_EMAIL};
        String selection = DatabaseHelper.COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {userEmail};
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            String username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
            etUsername.setText(username);
            etEmail.setText(userEmail);
        } else {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
        }
        cursor.close();
        db.close();
    }

    private void updatePassword(String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_PASSWORD, newPassword);
        String whereClause = DatabaseHelper.COLUMN_EMAIL + " = ?";
        String[] whereArgs = {userEmail};
        int rowsAffected = db.update(DatabaseHelper.TABLE_USERS, values, whereClause, whereArgs);

        if (rowsAffected > 0) {
            Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT).show();
        }
        db.close();
    }
}