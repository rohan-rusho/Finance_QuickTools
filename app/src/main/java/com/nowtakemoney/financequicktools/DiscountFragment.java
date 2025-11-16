package com.nowtakemoney.financequicktools;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

public class DiscountFragment extends Fragment {

    EditText inputPrice, inputDiscount;
    TextView textDiscountResult, textDiscountInfo;
    Button btnCalculate, btnReset, btnCopy, btnShare;

    public DiscountFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_discount, container, false);

        inputPrice = root.findViewById(R.id.inputPrice);
        inputDiscount = root.findViewById(R.id.inputDiscount);
        textDiscountResult = root.findViewById(R.id.textDiscountResult);
        textDiscountInfo = root.findViewById(R.id.textDiscountInfo);

        btnCalculate = root.findViewById(R.id.btnCalculateDiscount);
        btnReset = root.findViewById(R.id.btnResetDiscount);
        btnCopy = root.findViewById(R.id.btnCopyDiscount);
        btnShare = root.findViewById(R.id.btnShareDiscount);

        btnCalculate.setOnClickListener(v -> calculateDiscount());
        btnReset.setOnClickListener(v -> resetForm());
        btnCopy.setOnClickListener(v -> copyToClipboard());
        btnShare.setOnClickListener(v -> shareResult());

        return root;
    }

    private void calculateDiscount() {
        String pS = inputPrice.getText().toString().trim();
        String dS = inputDiscount.getText().toString().trim();

        if (pS.isEmpty() || dS.isEmpty()) {
            Toast.makeText(getContext(), "Enter price & discount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(pS);
            double disc = Double.parseDouble(dS);

            double amountOff = price * disc / 100;
            double newPrice = price - amountOff;

            textDiscountResult.setText(String.format("Price after discount: ₹ %.2f", newPrice));
            textDiscountInfo.setText(String.format("You save: ₹ %.2f (%.2f%%)", amountOff, disc));

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            Toast.makeText(getContext(), "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetForm() {
        inputPrice.setText("");
        inputDiscount.setText("");
        textDiscountResult.setText("Price after discount: --");
        textDiscountInfo.setText("");

        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copyToClipboard() {
        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(getContext().CLIPBOARD_SERVICE);

        String text = textDiscountResult.getText() + "\n" + textDiscountInfo.getText();
        cm.setPrimaryClip(ClipData.newPlainText("discount", text));

        Toast.makeText(getContext(), "Copied", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");

        String text = textDiscountResult.getText() + "\n" + textDiscountInfo.getText();
        intent.putExtra(Intent.EXTRA_TEXT, text);

        startActivity(Intent.createChooser(intent, "Share via"));
    }
}
