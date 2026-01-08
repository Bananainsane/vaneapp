package com.example.adcancedgui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.*;

// Fragment for money overview (Money tab)
public class MoneyFragment extends Fragment {
    private Storage storage;
    private List<Transaction> transactions = new ArrayList<>();
    private TextView balanceText;
    private LinearLayout transactionList;

    // Called when fragment is created
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_money, container, false);
        storage = new Storage(getContext());
        balanceText = v.findViewById(R.id.balanceText);
        transactionList = v.findViewById(R.id.transactionList);
        Button spendBtn = v.findViewById(R.id.spendBtn);
        spendBtn.setOnClickListener(x -> showSpendDialog());
        loadTransactions();
        return v;
    }

    // Updates when returning to tab
    @Override
    public void onResume() {
        super.onResume();
        loadTransactions();
    }

    // Loads transactions from storage
    private void loadTransactions() {
        transactions = storage.loadTransactions();
        refresh();
    }

    // Shows dialog to register purchase
    private void showSpendDialog() {
        AlertDialog.Builder b = new AlertDialog.Builder(getContext());
        b.setTitle("Registrer køb");
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);
        // Amount input
        EditText amountInput = new EditText(getContext());
        amountInput.setHint("Beløb (kr)");
        amountInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(amountInput);
        // Description input
        EditText descInput = new EditText(getContext());
        descInput.setHint("Beskrivelse");
        layout.addView(descInput);
        b.setView(layout);
        // Buy button
        b.setPositiveButton("Køb", (d, w) -> {
            try {
                int amount = Integer.parseInt(amountInput.getText().toString());
                String desc = descInput.getText().toString().trim();
                if (amount > 0 && !desc.isEmpty()) {
                    transactions.add(new Transaction(-amount, desc)); // Negative = expense
                    storage.saveTransactions(transactions);
                    refresh();
                }
            } catch (Exception e) {}
        });
        b.setNegativeButton("Annuller", null);
        b.show();
    }

    // Updates UI with balance and transactions
    private void refresh() {
        balanceText.setText("💰 Saldo: " + storage.getBalance() + " kr");
        transactionList.removeAllViews();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
        // Show newest first (reverse loop)
        for (int i = transactions.size() - 1; i >= 0; i--) {
            Transaction t = transactions.get(i);
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(16, 12, 16, 12);
            // Transaction text with icon
            TextView tv = new TextView(getContext());
            String sign = t.amount >= 0 ? "+" : "";
            String color = t.amount >= 0 ? "✅ " : "❌ ";
            tv.setText(color + sdf.format(new Date(t.date)) + " | " + sign + t.amount + " kr | " + t.description);
            row.addView(tv);
            transactionList.addView(row);
        }
    }
}
