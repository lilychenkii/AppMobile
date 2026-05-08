package com.trankhanhly.k23411teapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class CalculatorActivity extends AppCompatActivity {

    EditText edtFormula;
    Button btnDel, btnEqual, btnC, btnCE, btnPercent;
    Button btn1_x, btnSquarex, btnSqrtx, btnPlusMinus, btnDot;
    TextView txtMC, txtMR, txtMPlus, txtMMinus, txtMS, txtM;
    View.OnClickListener m_onclick;

    double memoryValue = 0;
    String lastFormula = "";

    // ── [1] Khai báo SharedPreferences ──────────────────────────────────────
    SharedPreferences prefs;
    static final String PREF_NAME   = "calculator_prefs";
    static final String KEY_FORMULA = "saved_formula";
    static final String KEY_MEMORY  = "saved_memory";
    // ────────────────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calculator);
        addViews();

        // ── [2] Khôi phục dữ liệu đã lưu ───────────────────────────────────
        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        String savedFormula = prefs.getString(KEY_FORMULA, "");
        memoryValue         = Double.longBitsToDouble(prefs.getLong(KEY_MEMORY, 0));
        if (!savedFormula.isEmpty()) {
            edtFormula.setText(savedFormula);
            // Đưa con trỏ về cuối chuỗi
            edtFormula.setSelection(savedFormula.length());
        }
        // ────────────────────────────────────────────────────────────────────

        addEvents();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // ── [3] Tự động lưu mỗi khi nội dung edtFormula thay đổi ───────────────
    private void watchAndSaveFormula() {
        edtFormula.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                prefs.edit()
                        .putString(KEY_FORMULA, s.toString())
                        .putLong(KEY_MEMORY, Double.doubleToLongBits(memoryValue))
                        .apply(); // apply() = lưu bất đồng bộ, không block UI
            }
        });
    }
    // ────────────────────────────────────────────────────────────────────────

    private void addEvents() {

        // Gọi hàm theo dõi ngay khi addEvents bắt đầu
        watchAndSaveFormula();

        // --- Nút DEL ---
        btnDel.setOnClickListener(view -> {
            String current_data = edtFormula.getText().toString();
            String new_value = "";
            if (current_data.length() > 1) {
                new_value = current_data.substring(0, current_data.length() - 1);
            }
            edtFormula.setText(new_value);
        });

        // --- Nút C ---
        btnC.setOnClickListener(view -> {
            lastFormula = edtFormula.getText().toString();
            edtFormula.setText("");
        });

        // --- Nút CE ---
        btnCE.setOnClickListener(view -> edtFormula.setText(""));

        // --- Nút = ---
        btnEqual.setOnClickListener(v -> {
            String formula = edtFormula.getText().toString();
            if (formula.isEmpty()) return;
            try {
                String processedFormula = formula.replace("x", "*");
                Expression expression = new ExpressionBuilder(processedFormula).build();
                double result = expression.evaluate();
                edtFormula.setText(result == (long) result
                        ? String.valueOf((long) result)
                        : String.valueOf(result));
            } catch (Exception e) {
                edtFormula.setText("Lỗi");
            }
        });

        // --- Nút % ---
        btnPercent.setOnClickListener(view -> {
            String formula = edtFormula.getText().toString();
            if (formula.isEmpty()) return;
            try {
                double result = new ExpressionBuilder(formula.replace("x", "*")).build().evaluate() / 100.0;
                edtFormula.setText(result == (long) result
                        ? String.valueOf((long) result)
                        : String.valueOf(result));
            } catch (Exception e) { edtFormula.setText("Lỗi"); }
        });

        // --- Nút 1/x ---
        btn1_x.setOnClickListener(view -> {
            String formula = edtFormula.getText().toString();
            if (formula.isEmpty()) return;
            try {
                double value = new ExpressionBuilder(formula.replace("x", "*")).build().evaluate();
                if (value == 0) {
                    Toast.makeText(this, "Không thể chia cho 0", Toast.LENGTH_SHORT).show();
                    return;
                }
                double result = 1.0 / value;
                edtFormula.setText(result == (long) result
                        ? String.valueOf((long) result)
                        : String.valueOf(result));
            } catch (Exception e) { edtFormula.setText("Lỗi"); }
        });

        // --- Nút x^2 ---
        btnSquarex.setOnClickListener(view -> {
            String formula = edtFormula.getText().toString();
            if (formula.isEmpty()) return;
            try {
                double value = new ExpressionBuilder(formula.replace("x", "*")).build().evaluate();
                double result = value * value;
                edtFormula.setText(result == (long) result
                        ? String.valueOf((long) result)
                        : String.valueOf(result));
            } catch (Exception e) { edtFormula.setText("Lỗi"); }
        });

        // --- Nút sqrt(x) ---
        btnSqrtx.setOnClickListener(view -> {
            String formula = edtFormula.getText().toString();
            if (formula.isEmpty()) return;
            try {
                double value = new ExpressionBuilder(formula.replace("x", "*")).build().evaluate();
                if (value < 0) {
                    Toast.makeText(this, "Không thể căn số âm", Toast.LENGTH_SHORT).show();
                    return;
                }
                double result = Math.sqrt(value);
                edtFormula.setText(result == (long) result
                        ? String.valueOf((long) result)
                        : String.valueOf(result));
            } catch (Exception e) { edtFormula.setText("Lỗi"); }
        });

        // --- Nút +/- ---
        btnPlusMinus.setOnClickListener(view -> {
            String formula = edtFormula.getText().toString();
            if (formula.isEmpty()) return;
            try {
                double value = new ExpressionBuilder(formula.replace("x", "*")).build().evaluate();
                double result = value * -1;
                edtFormula.setText(result == (long) result
                        ? String.valueOf((long) result)
                        : String.valueOf(result));
            } catch (Exception e) {
                edtFormula.setText(formula.startsWith("-")
                        ? formula.substring(1)
                        : "-" + formula);
            }
        });

        // --- Nút Dấu chấm ---
        btnDot.setOnClickListener(view -> {
            String formula = edtFormula.getText().toString();
            int lastOpIndex = -1;
            for (int i = formula.length() - 1; i >= 0; i--) {
                char c = formula.charAt(i);
                if (c == '+' || c == '-' || c == '*' || c == '/' || c == 'x') {
                    lastOpIndex = i;
                    break;
                }
            }
            String lastNumber = formula.substring(lastOpIndex + 1);
            if (!lastNumber.contains(".")) {
                edtFormula.setText(lastNumber.isEmpty() ? formula + "0." : formula + ".");
            }
        });

        // --- Memory Buttons ---
        m_onclick = view -> {
            String formula = edtFormula.getText().toString();
            if (view.equals(txtMC)) {
                memoryValue = 0;
                saveMemory();
                Toast.makeText(this, "Đã xóa bộ nhớ", Toast.LENGTH_SHORT).show();
            } else if (view.equals(txtMR)) {
                edtFormula.setText(memoryValue == (long) memoryValue
                        ? String.valueOf((long) memoryValue)
                        : String.valueOf(memoryValue));
            } else if (view.equals(txtMPlus)) {
                if (!formula.isEmpty()) {
                    try {
                        memoryValue += new ExpressionBuilder(formula.replace("x", "*")).build().evaluate();
                        saveMemory();
                        Toast.makeText(this, "M = " + memoryValue, Toast.LENGTH_SHORT).show();
                    } catch (Exception e) { Toast.makeText(this, "Lỗi", Toast.LENGTH_SHORT).show(); }
                }
            } else if (view.equals(txtMMinus)) {
                if (!formula.isEmpty()) {
                    try {
                        memoryValue -= new ExpressionBuilder(formula.replace("x", "*")).build().evaluate();
                        saveMemory();
                        Toast.makeText(this, "M = " + memoryValue, Toast.LENGTH_SHORT).show();
                    } catch (Exception e) { Toast.makeText(this, "Lỗi", Toast.LENGTH_SHORT).show(); }
                }
            } else if (view.equals(txtMS)) {
                if (!formula.isEmpty()) {
                    try {
                        memoryValue = new ExpressionBuilder(formula.replace("x", "*")).build().evaluate();
                        saveMemory();
                        Toast.makeText(this, "Đã lưu M = " + memoryValue, Toast.LENGTH_SHORT).show();
                    } catch (Exception e) { Toast.makeText(this, "Lỗi", Toast.LENGTH_SHORT).show(); }
                }
            } else if (view.equals(txtM)) {
                Toast.makeText(this, "M = " + memoryValue, Toast.LENGTH_SHORT).show();
            }
        };

        txtMC.setOnClickListener(m_onclick);
        txtMR.setOnClickListener(m_onclick);
        txtMPlus.setOnClickListener(m_onclick);
        txtMMinus.setOnClickListener(m_onclick);
        txtMS.setOnClickListener(m_onclick);
        txtM.setOnClickListener(m_onclick);
    }

    // Hàm tiện ích: lưu memoryValue vào SharedPreferences
    private void saveMemory() {
        prefs.edit()
                .putLong(KEY_MEMORY, Double.doubleToLongBits(memoryValue))
                .apply();
    }

    private void addViews() {
        edtFormula   = findViewById(R.id.edtFormula);
        btnDel       = findViewById(R.id.btnDel);
        btnEqual     = findViewById(R.id.btnEqual);
        btnC         = findViewById(R.id.btnC);
        btnCE        = findViewById(R.id.btnCE);
        btnPercent   = findViewById(R.id.btnPercent);
        btn1_x       = findViewById(R.id.btn1_x);
        btnSquarex   = findViewById(R.id.btnSquarex);
        btnSqrtx     = findViewById(R.id.btnSqrtx);
        btnPlusMinus = findViewById(R.id.btnPlusMinus);
        btnDot       = findViewById(R.id.btnDot);

        txtMC    = findViewById(R.id.txtMC);
        txtMR    = findViewById(R.id.txtMR);
        txtMPlus = findViewById(R.id.txtMPlus);
        txtMMinus= findViewById(R.id.txtMMinus);
        txtMS    = findViewById(R.id.txtMS);
        txtM     = findViewById(R.id.txtM);
    }

    public void processInputData(View view) {
        Button btn_clicked = (Button) view;
        String old_value   = edtFormula.getText().toString();
        String input_value = btn_clicked.getText().toString();
        edtFormula.setText(old_value + input_value);
    }
}