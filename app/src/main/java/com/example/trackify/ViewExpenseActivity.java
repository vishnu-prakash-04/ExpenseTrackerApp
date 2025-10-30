package com.example.trackify;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class ViewExpenseActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private String userEmail;
    private RecyclerView rvExpenses;
    private TextView tvTotalAmount;
    private TextView tvExpenseCount;
    private ExpenseAdapter adapter;
    private ArrayList<Expense> expenseList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_expense);

        dbHelper = DatabaseHelper.getInstance(this); // Use singleton pattern instead of new
        userEmail = getIntent().getStringExtra("user_email");
        rvExpenses = findViewById(R.id.rv_expenses);
        tvTotalAmount = findViewById(R.id.tv_total_amount); // Updated to specific TextView
        tvExpenseCount = findViewById(R.id.tv_expense_count); // Updated to specific TextView

        if (userEmail == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        expenseList = loadExpenses();
        adapter = new ExpenseAdapter(expenseList);
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvExpenses.setAdapter(adapter);

        updateSummary();
    }

    private ArrayList<Expense> loadExpenses() {
        ArrayList<Expense> expenses = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] columns = {DatabaseHelper.COLUMN_ID, DatabaseHelper.COLUMN_AMOUNT, DatabaseHelper.COLUMN_CATEGORY,
                DatabaseHelper.COLUMN_DATE, DatabaseHelper.COLUMN_PAYMENT_METHOD};
        String selection = DatabaseHelper.COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = {userEmail};
        Cursor cursor = db.query(DatabaseHelper.TABLE_EXPENSES, columns, selection, selectionArgs, null, null, "date DESC");

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT));
            String category = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE));
            String paymentMethod = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAYMENT_METHOD));
            expenses.add(new Expense(id, amount, category, date, paymentMethod));
        }
        cursor.close();
        db.close();
        return expenses;
    }

    private void updateSummary() {
        if (expenseList.isEmpty()) {
            tvTotalAmount.setVisibility(View.GONE);
            tvExpenseCount.setVisibility(View.GONE);
            return;
        }

        double totalAmount = 0.0;
        for (Expense expense : expenseList) {
            totalAmount += expense.getAmount();
        }
        int expenseCount = expenseList.size();

        tvTotalAmount.setText(String.format("Total: ₹%.2f", totalAmount));
        tvTotalAmount.setVisibility(View.VISIBLE);
        tvExpenseCount.setText(String.format("Expenses: %d", expenseCount));
        tvExpenseCount.setVisibility(View.VISIBLE);
    }
}