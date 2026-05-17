package com.example.nammakelsa;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EarningsActivity extends BaseActivity {

    private TextView tvBalance;
    private double currentBalance;
    private TransactionAdapter adapter;
    private List<Transaction> transactions;
    private SharedPreferences prefs;
    private RecyclerView rvTransactions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_earnings);

        prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        // Default balance if not set
        currentBalance = Double.longBitsToDouble(prefs.getLong("wallet_balance", Double.doubleToLongBits(12450.00)));

        tvBalance = findViewById(R.id.tv_total_balance);
        updateBalanceDisplay();

        findViewById(R.id.btn_back_earnings).setOnClickListener(v -> finish());

        findViewById(R.id.btn_withdraw_now).setOnClickListener(v -> showWithdrawalDialog());

        rvTransactions = findViewById(R.id.rv_transactions);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));

        transactions = new ArrayList<>();
        // In a real app, these would come from a database (Firebase)
        transactions.add(new Transaction("House Wiring Fix", "Rs 1,000", "30 Apr 2025", "HSR Layout, Sector 2", true));
        transactions.add(new Transaction("Bank Withdrawal", "Rs 2,500", "28 Apr 2025", "SBI Bank ATM", false));
        transactions.add(new Transaction("Fan Installation", "Rs 400", "27 Apr 2025", "Indiranagar, Stage 2", true));
        transactions.add(new Transaction("Pipe Repair", "Rs 600", "25 Apr 2025", "BTM Layout, 2nd Stage", true));

        adapter = new TransactionAdapter(transactions);
        rvTransactions.setAdapter(adapter);
    }

    private void updateBalanceDisplay() {
        tvBalance.setText(String.format(Locale.getDefault(), "Rs %.2f", currentBalance));
        // Save balance
        prefs.edit().putLong("wallet_balance", Double.doubleToLongBits(currentBalance)).apply();
    }

    private void showWithdrawalDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_withdraw, null);
        
        EditText etAmount = view.findViewById(R.id.et_withdraw_amount);
        EditText etUpi = view.findViewById(R.id.et_upi_id);
        
        builder.setView(view)
                .setTitle("Withdraw Funds")
                .setPositiveButton("Withdraw", (dialog, which) -> {
                    String amountStr = etAmount.getText().toString();
                    String upi = etUpi.getText().toString();
                    
                    if (amountStr.isEmpty() || upi.isEmpty()) {
                        Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    double amount = Double.parseDouble(amountStr);
                    if (amount > currentBalance) {
                        Toast.makeText(this, "Insufficient balance!", Toast.LENGTH_SHORT).show();
                    } else if (amount <= 0) {
                        Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                    } else {
                        processWithdrawal(amount, upi);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void processWithdrawal(double amount, String upi) {
        currentBalance -= amount;
        updateBalanceDisplay();
        
        // Add to history
        String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        transactions.add(0, new Transaction("Withdrawal to " + upi, "Rs " + String.format(Locale.getDefault(), "%.0f", amount), date, "Online Transfer", false));
        adapter.notifyItemInserted(0);
        rvTransactions.scrollToPosition(0);
        
        Toast.makeText(this, "Withdrawal request of Rs " + amount + " submitted!", Toast.LENGTH_LONG).show();
    }
}
