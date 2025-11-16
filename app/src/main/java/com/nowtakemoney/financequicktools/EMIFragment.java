package com.nowtakemoney.financequicktools;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

public class EMIFragment extends Fragment {

    EditText inputPrincipal, inputRate, inputTenure;
    TextView textEMIResult, textEMIInfo;
    Button btnCalculate, btnReset, btnCopy, btnShare;

    public EMIFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_emi, container, false);

        inputPrincipal = root.findViewById(R.id.inputPrincipal);
        inputRate = root.findViewById(R.id.inputRate);
        inputTenure = root.findViewById(R.id.inputTenure);
        textEMIResult = root.findViewById(R.id.textEMIResult);
        textEMIInfo = root.findViewById(R.id.textEMIInfo);

        btnCalculate = root.findViewById(R.id.btnCalculateEMI);
        btnReset = root.findViewById(R.id.btnResetEMI);
        btnCopy = root.findViewById(R.id.btnCopyEMI);
        btnShare = root.findViewById(R.id.btnShareEMI);

        btnCalculate.setOnClickListener(v -> calculateEMI());
        btnReset.setOnClickListener(v -> resetForm());
        btnCopy.setOnClickListener(v -> copyToClipboard());
        btnShare.setOnClickListener(v -> shareResult());

        return root;
    }

    private void calculateEMI() {
        String pS = inputPrincipal.getText().toString().trim();
        String rS = inputRate.getText().toString().trim();
        String tS = inputTenure.getText().toString().trim();

        if (pS.isEmpty() || rS.isEmpty() || tS.isEmpty()) {
            Toast.makeText(getContext(), "Enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double P = Double.parseDouble(pS);
            double annualRate = Double.parseDouble(rS);
            double years = Double.parseDouble(tS);

            if (P <= 0 || annualRate < 0 || years <= 0) {
                Toast.makeText(getContext(), "Invalid input values", Toast.LENGTH_SHORT).show();
                return;
            }

            double r = annualRate / 12 / 100;
            double n = years * 12;

            double emi;
            if (r == 0) {
                emi = P / n;
            } else {
                double pow = Math.pow(1 + r, n);
                emi = P * r * pow / (pow - 1);
            }

            double totalPayment = emi * n;
            double totalInterest = totalPayment - P;

            textEMIResult.setText(String.format("EMI: ₹ %.2f", emi));
            textEMIInfo.setText(String.format("Total: ₹ %.2f  • Interest: ₹ %.2f", totalPayment, totalInterest));

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            Toast.makeText(getContext(), "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetForm() {
        inputPrincipal.setText("");
        inputRate.setText("");
        inputTenure.setText("");

        textEMIResult.setText("EMI: --");
        textEMIInfo.setText("");

        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copyToClipboard() {
        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(getContext().CLIPBOARD_SERVICE);

        String text = textEMIResult.getText() + "\n" + textEMIInfo.getText();
        cm.setPrimaryClip(ClipData.newPlainText("emi", text));

        Toast.makeText(getContext(), "Copied", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");

        String text = textEMIResult.getText() + "\n" + textEMIInfo.getText();
        intent.putExtra(Intent.EXTRA_TEXT, text);

        startActivity(Intent.createChooser(intent, "Share via"));
    }
}
