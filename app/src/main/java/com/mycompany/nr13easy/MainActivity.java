package com.mycompany.nr13easy;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDailyLimit, editTextSpent;
    private AppCompatButton btnCalcRemaining, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDailyLimit = findViewById(R.id.editTextDailyLimit);
        editTextSpent = findViewById(R.id.editTextSpent);
        btnCalcRemaining = findViewById(R.id.btnCalcRemaining);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Remaining allowance will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalcRemaining.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateRemaining();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateRemaining() {
        String limitStr = editTextDailyLimit.getText().toString().trim();
        String spentStr = editTextSpent.getText().toString().trim();

        if (limitStr.isEmpty() || spentStr.isEmpty()) {
            Toast.makeText(this, "Enter both daily limit and spent amount.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double limit = Double.parseDouble(limitStr);
            double spent = Double.parseDouble(spentStr);

            if (limit < 0 || spent < 0) {
                resultText = "Values must not be negative.";
            } else if (spent > limit) {
                resultText = String.format("You have exceeded your limit by %.2f!", spent - limit);
            } else {
                double remaining = limit - spent;
                resultText = String.format("Remaining allowance: %.2f", remaining);
            }
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SpendGuard Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextDailyLimit.setText("");
        editTextSpent.setText("");
        resultText = "";
        textResult.setText("Remaining allowance will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}