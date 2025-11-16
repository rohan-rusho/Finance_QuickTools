package com.nowtakemoney.financequicktools;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

public class SplitFragment extends Fragment {

    EditText inputTotalBill, inputPeople, inputTip;
    TextView textSplitResult, textSplitInfo;
    Button btnCalculate, btnReset, btnCopy, btnShare;

    public SplitFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_split, container, false);

        inputTotalBill = root.findViewById(R.id.inputTotalBill);
        inputPeople = root.findViewById(R.id.inputPeople);
        inputTip = root.findViewById(R.id.inputTip);

        textSplitResult = root.findViewById(R.id.textSplitResult);
        textSplitInfo = root.findViewById(R.id.textSplitInfo);

        btnCalculate = root.findViewById(R.id.btnCalculateSplit);
        btnReset = root.findViewById(R.id.btnResetSplit);
        btnCopy = root.findViewById(R.id.btnCopySplit);
        btnShare = root.findViewById(R.id.btnShareSplit);

        btnCalculate.setOnClickListener(v -> calculateSplit());
        btnReset.setOnClickListener(v -> resetForm());
        btnCopy.setOnClickListener(v -> copyToClipboard());
        btnShare.setOnClickListener(v -> shareResult());

        return root;
    }

    private void calculateSplit() {
        String billS = inputTotalBill.getText().toString().trim();
        String peopleS = inputPeople.getText().toString().trim();
        String tipS = inputTip.getText().toString().trim();

        if (billS.isEmpty() || peopleS.isEmpty()) {
            Toast.makeText(getContext(), "Enter bill & number of people", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double bill = Double.parseDouble(billS);
            int people = Integer.parseInt(peopleS);
            double tipPercent = tipS.isEmpty() ? 0 : Double.parseDouble(tipS);

            double tipAmount = bill * tipPercent / 100;
            double total = bill + tipAmount;

            double each = total / people;

            textSplitResult.setText(String.format("Each Pays: ₹ %.2f", each));
            textSplitInfo.setText(String.format("Total: ₹ %.2f • Tip: ₹ %.2f", total, tipAmount));

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            Toast.makeText(getContext(), "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetForm() {
        inputTotalBill.setText("");
        inputPeople.setText("");
        inputTip.setText("");

        textSplitResult.setText("Each pays: --");
        textSplitInfo.setText("");

        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copyToClipboard() {
        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(getContext().CLIPBOARD_SERVICE);

        String text = textSplitResult.getText() + "\n" + textSplitInfo.getText();
        cm.setPrimaryClip(ClipData.newPlainText("split", text));

        Toast.makeText(getContext(), "Copied", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");

        String text = textSplitResult.getText() + "\n" + textSplitInfo.getText();
        intent.putExtra(Intent.EXTRA_TEXT, text);

        startActivity(Intent.createChooser(intent, "Share via"));
    }
}
