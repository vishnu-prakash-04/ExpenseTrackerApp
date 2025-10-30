package com.example.trackify;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private EditText etBudget;
    private TextView tvCurrentBudget, tvBudgetStatus;
    private DatabaseHelper dbHelper;
    private String userEmail;
    private double originalBudget; // Store the initial budget

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        try {
            dbHelper = DatabaseHelper.getInstance(this); // Use singleton pattern
            etBudget = findViewById(R.id.et_budget);
            tvCurrentBudget = findViewById(R.id.tv_current_budget);
            tvBudgetStatus = findViewById(R.id.tv_budget_status);

            userEmail = getIntent().getStringExtra("user_email");
            if (userEmail == null) {
                Log.e(TAG, "User email is null");
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            loadBudget();
            checkBudgetStatus();

            etBudget.setOnFocusChangeListener((v, hasFocus) -> {
                if (!hasFocus) {
                    saveBudget();
                }
            });

            findViewById(R.id.btn_add_expense).setOnClickListener(v -> {
                Intent intent = new Intent(this, AddExpenseActivity.class);
                intent.putExtra("user_email", userEmail);
                startActivity(intent);
            });

            findViewById(R.id.btn_view_expense).setOnClickListener(v -> {
                Intent intent = new Intent(this, ViewExpenseActivity.class);
                intent.putExtra("user_email", userEmail);
                startActivity(intent);
            });

            findViewById(R.id.btn_add_category).setOnClickListener(v -> {
                startActivity(new Intent(this, AddCategoryActivity.class));
            });

            findViewById(R.id.btn_profile).setOnClickListener(v -> {
                Intent intent = new Intent(this, ProfileActivity.class);
                intent.putExtra("user_email", userEmail);
                startActivity(intent);
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error initializing app: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            loadBudget();
            checkBudgetStatus();
        } catch (Exception e) {
            Log.e(TAG, "Error in onResume: " + e.getMessage(), e);
            Toast.makeText(this, "Error refreshing app: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadBudget() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            String[] columns = {DatabaseHelper.COLUMN_BUDGET};
            String selection = DatabaseHelper.COLUMN_EMAIL + " = ?";
            String[] selectionArgs = {userEmail};
            cursor = db.query(DatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);

            if (cursor.moveToFirst()) {
                originalBudget = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BUDGET));
            } else {
                originalBudget = 0.0;
                SQLiteDatabase writeDb = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COLUMN_EMAIL, userEmail);
                values.put(DatabaseHelper.COLUMN_BUDGET, 0.0);
                writeDb.insertWithOnConflict(DatabaseHelper.TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
                writeDb.close();
            }
            updateBudgetDisplay();
        } catch (Exception e) {
            Log.e(TAG, "Error loading budget: " + e.getMessage(), e);
            originalBudget = 0.0;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }

    private void saveBudget() {
        SQLiteDatabase db = null;
        try {
            String budgetStr = etBudget.getText().toString().trim();
            if (!budgetStr.isEmpty()) {
                double newBudget = Double.parseDouble(budgetStr);
                db = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COLUMN_BUDGET, newBudget);
                String whereClause = DatabaseHelper.COLUMN_EMAIL + " = ?";
                String[] whereArgs = {userEmail};
                int rowsAffected = db.update(DatabaseHelper.TABLE_USERS, values, whereClause, whereArgs);
                if (rowsAffected == 0) {
                    values.put(DatabaseHelper.COLUMN_EMAIL, userEmail);
                    db.insert(DatabaseHelper.TABLE_USERS, null, values);
                }
                db.close();
                originalBudget = newBudget; // Update original budget only when manually set
                updateBudgetDisplay();
                checkBudgetStatus();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid budget", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Error saving budget: " + e.getMessage(), e);
            Toast.makeText(this, "Error saving budget", Toast.LENGTH_SHORT).show();
        } finally {
            if (db != null) db.close();
        }
    }

    private void updateBudgetDisplay() {
        if (tvCurrentBudget != null) {
            tvCurrentBudget.setText("Current Budget: ₹" + String.format("%.2f", originalBudget));
        }
    }

    // Remove or adjust this method to avoid modifying budget
    public static void updateBudgetFromExpense(String userEmail, double amountChange, DatabaseHelper dbHelper) {
        // Do nothing or log for debugging
        Log.d("MainActivity", "Expense update skipped for user: " + userEmail + ", amount: " + amountChange);
    }

    private double getTotalSpent() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            String[] columns = {DatabaseHelper.COLUMN_AMOUNT};
            String selection = DatabaseHelper.COLUMN_USER_EMAIL + " = ?";
            String[] selectionArgs = {userEmail};
            cursor = db.query(DatabaseHelper.TABLE_EXPENSES, columns, selection, selectionArgs, null, null, null);

            double total = 0;
            while (cursor.moveToNext()) {
                total += cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT));
            }
            return total;
        } catch (Exception e) {
            Log.e(TAG, "Error getting total spent: " + e.getMessage(), e);
            return 0;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
    }

    private void checkBudgetStatus() {
        if (tvBudgetStatus != null) {
            double totalSpent = getTotalSpent();
            double remaining = originalBudget - totalSpent;
            if (originalBudget > 0) {
                if (remaining < 0) {
                    tvBudgetStatus.setText("Warning: Exceeded budget by ₹" + String.format("%.2f", -remaining));
                    tvBudgetStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                } else {
                    tvBudgetStatus.setText("Remaining: ₹" + String.format("%.2f", remaining));
                    tvBudgetStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                }
            } else {
                tvBudgetStatus.setText("Set a budget to track");
                tvBudgetStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            }
        }
    }
}