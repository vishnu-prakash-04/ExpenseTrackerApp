package com.example.trackify;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddCategoryActivity extends AppCompatActivity {

    private EditText etCategoryName;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        dbHelper = DatabaseHelper.getInstance(this); // Use singleton pattern instead of new
        etCategoryName = findViewById(R.id.et_category_name);

        findViewById(R.id.btn_add_category).setOnClickListener(v -> {
            String categoryName = etCategoryName.getText().toString().trim();
            if (categoryName.isEmpty()) {
                Toast.makeText(this, "Please enter a category name", Toast.LENGTH_SHORT).show();
            } else {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COLUMN_NAME, categoryName); // Use constant instead of "name"
                long newRowId = db.insert(DatabaseHelper.TABLE_CATEGORIES, null, values); // Use constant instead of "categories"

                if (newRowId != -1) {
                    Toast.makeText(this, "Category added successfully", Toast.LENGTH_SHORT).show();
                    finish(); // Return to MainActivity
                } else {
                    Toast.makeText(this, "Category already exists or failed to add", Toast.LENGTH_SHORT).show();
                }
                db.close();
            }
        });
    }
}