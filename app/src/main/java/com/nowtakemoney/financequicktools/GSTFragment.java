package com.nowtakemoney.financequicktools;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

public class GSTFragment extends Fragment {

    EditText inputAmount, inputTax;
    CheckBox checkboxInclusive;
    TextView textGSTResult, textGSTInfo;
    Button btnCalculate, btnReset, btnCopy, btnShare;

    public GSTFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_gst, container, false);

        inputAmount = root.findViewById(R.id.inputAmountGST);
        inputTax = root.findViewById(R.id.inputTaxGST);
        checkboxInclusive = root.findViewById(R.id.checkboxInclusive);

        textGSTResult = root.findViewById(R.id.textGSTResult);
        textGSTInfo = root.findViewById(R.id.textGSTInfo);

        btnCalculate = root.findViewById(R.id.btnCalculateGST);
        btnReset = root.findViewById(R.id.btnResetGST);
        btnCopy = root.findViewById(R.id.btnCopyGST);
        btnShare = root.findViewById(R.id.btnShareGST);

        btnCalculate.setOnClickListener(v -> calculateGST());
        btnReset.setOnClickListener(v -> resetForm());
        btnCopy.setOnClickListener(v -> copyToClipboard());
        btnShare.setOnClickListener(v -> shareResult());

        return root;
    }

    private void calculateGST() {
        String aS = inputAmount.getText().toString().trim();
        String tS = inputTax.getText().toString().trim();

        if (aS.isEmpty() || tS.isEmpty()) {
            Toast.makeText(getContext(), "Enter amount & tax", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(aS);
            double tax = Double.parseDouble(tS);

            double finalAmount, taxAmt, baseAmount;

            if (checkboxInclusive.isChecked()) {
                baseAmount = amount / (1 + tax / 100.0);
                taxAmt = amount - baseAmount;
                finalAmount = amount;
            } else {
                taxAmt = amount * tax / 100.0;
                baseAmount = amount;
                finalAmount = amount + taxAmt;
            }

            textGSTResult.setText(String.format("Amount with Tax: ₹ %.2f", finalAmount));
            textGSTInfo.setText(
                    String.format("Base: ₹ %.2f  • Tax: ₹ %.2f (%.2f%%)", baseAmount, taxAmt, tax)
            );

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            Toast.makeText(getContext(), "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetForm() {
        inputAmount.setText("");
        inputTax.setText("");
        checkboxInclusive.setChecked(false);

        textGSTResult.setText("Amount with Tax: --");
        textGSTInfo.setText("");

        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copyToClipboard() {
        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(getContext().CLIPBOARD_SERVICE);

        String text = textGSTResult.getText() + "\n" + textGSTInfo.getText();
        cm.setPrimaryClip(ClipData.newPlainText("gst", text));

        Toast.makeText(getContext(), "Copied", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");

        String text = textGSTResult.getText() + "\n" + textGSTInfo.getText();
        intent.putExtra(Intent.EXTRA_TEXT, text);

        startActivity(Intent.createChooser(intent, "Share via"));
    }
}
