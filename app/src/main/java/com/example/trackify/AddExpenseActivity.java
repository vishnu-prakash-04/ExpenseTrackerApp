package com.example.trackify;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddExpenseActivity extends AppCompatActivity {

    private EditText etAmount, etDate;
    private Spinner spinnerCategory, spinnerPaymentMethod;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        dbHelper = DatabaseHelper.getInstance(this); // Use singleton pattern
        etAmount = findViewById(R.id.et_amount);
        etDate = findViewById(R.id.et_date);
        spinnerCategory = findViewById(R.id.spinner_category);
        spinnerPaymentMethod = findViewById(R.id.spinner_payment_method);

        userEmail = getIntent().getStringExtra("user_email");
        if (userEmail == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load categories from database and merge with defaults
        List<String> categories = loadCategories();
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Load payment methods
        List<String> paymentMethods = new ArrayList<>();
        paymentMethods.add("Cash");
        paymentMethods.add("Card");
        paymentMethods.add("GPay");
        ArrayAdapter<String> paymentAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, paymentMethods);
        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPaymentMethod.setAdapter(paymentAdapter);

        // Set up date picker
        etDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year1, month1, dayOfMonth) -> {
                        String selectedDate = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                        etDate.setText(selectedDate);
                    }, year, month, day);
            datePickerDialog.show();
        });

        findViewById(R.id.btn_add_expense).setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();
            String date = etDate.getText().toString().trim();
            String paymentMethod = spinnerPaymentMethod.getSelectedItem().toString();

            if (amountStr.isEmpty() || date.isEmpty()) { // Updated to check for empty date
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                db.beginTransaction();
                try {
                    ContentValues values = new ContentValues();
                    values.put(DatabaseHelper.COLUMN_USER_EMAIL, userEmail);
                    values.put(DatabaseHelper.COLUMN_AMOUNT, amount);
                    values.put(DatabaseHelper.COLUMN_CATEGORY, category);
                    values.put(DatabaseHelper.COLUMN_DATE, date);
                    values.put(DatabaseHelper.COLUMN_PAYMENT_METHOD, paymentMethod);
                    long newRowId = db.insert(DatabaseHelper.TABLE_EXPENSES, null, values);

                    if (newRowId != -1) {
                        // No budget update here; let MainActivity handle display
                        db.setTransactionSuccessful();
                        Toast.makeText(this, "Expense added successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to add expense", Toast.LENGTH_SHORT).show();
                    }
                } finally {
                    db.endTransaction();
                }
                db.close();
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("user_email", userEmail);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Error adding expense: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private List<String> loadCategories() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<String> categories = new ArrayList<>();
        categories.add("Food");
        categories.add("Travel");
        categories.add("Shopping");
        categories.add("Bills");
        categories.add("Other");

        String[] columns = {DatabaseHelper.COLUMN_NAME};
        Cursor cursor = db.query(DatabaseHelper.TABLE_CATEGORIES, columns, null, null, null, null, null);

        while (cursor.moveToNext()) {
            String category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
            if (!categories.contains(category)) {
                categories.add(category);
            }
        }
        cursor.close();
        db.close();
        return categories;
    }

    private double getCurrentBudget(SQLiteDatabase db) {
        String[] columns = {DatabaseHelper.COLUMN_BUDGET};
        String selection = DatabaseHelper.COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {userEmail};
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS, columns, selection, selectionArgs, null, null, null);

        double budget = 0.0;
        if (cursor.moveToFirst()) {
            budget = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BUDGET));
        }
        cursor.close();
        return budget;
    }
}