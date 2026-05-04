package com.example.jsonextractor;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;

/**
 * MAD Lab Record - JSON Information Extractor
 * Subject : Mobile Application Development
 * Experiment: JSON Parsing & Data Extraction
 *
 * Features:
 *   1. Extract value by specific key from JSON
 *   2. Extract all key-value pairs from JSON
 *   3. Supports nested JSON objects and JSON arrays
 *   4. Clear input/output fields
 */
public class MainActivity extends AppCompatActivity {

    // ── UI References ──────────────────────────────────────────────────────────
    private EditText etJsonInput;   // Multi-line JSON input field
    private EditText etKey;         // Key to look up
    private TextView tvResult;      // Displays extracted result
    private TextView tvStatus;      // Status / error bar
    private Button   btnExtract;    // Extract specific key
    private Button   btnExtractAll; // Extract every key
    private Button   btnClear;      // Clear all fields

    // ══════════════════════════════════════════════════════════════════════════
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ── Wire up views ──────────────────────────────────────────────────────
        etJsonInput   = findViewById(R.id.etJsonInput);
        etKey         = findViewById(R.id.etKey);
        tvResult      = findViewById(R.id.tvResult);
        tvStatus      = findViewById(R.id.tvStatus);
        btnExtract    = findViewById(R.id.btnExtract);
        btnExtractAll = findViewById(R.id.btnExtractAll);
        btnClear      = findViewById(R.id.btnClear);

        // ── Load a sample JSON so the student can test immediately ─────────────
        loadSampleJson();

        // ── Button listeners ───────────────────────────────────────────────────
        btnExtract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                extractByKey();
            }
        });

        btnExtractAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                extractAllKeys();
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAll();
            }
        });
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  FEATURE 1 – Extract value for a specific key
    // ══════════════════════════════════════════════════════════════════════════
    private void extractByKey() {
        String jsonStr = etJsonInput.getText().toString().trim();
        String key     = etKey.getText().toString().trim();

        // ── Validation ─────────────────────────────────────────────────────────
        if (TextUtils.isEmpty(jsonStr)) {
            showError("Please enter a JSON string.");
            return;
        }
        if (TextUtils.isEmpty(key)) {
            showError("Please enter a key to extract.");
            return;
        }

        try {
            JSONObject jsonObject = new JSONObject(jsonStr);

            // Key exists directly at root level
            if (jsonObject.has(key)) {
                Object value = jsonObject.get(key);

                StringBuilder sb = new StringBuilder();
                sb.append("Key   : ").append(key).append("\n");
                sb.append("Value : ").append(formatValue(value)).append("\n");
                sb.append("Type  : ").append(getType(value));

                showResult(sb.toString(), false);
                setStatus("✅  Key \"" + key + "\" extracted successfully.", false);

            } else {
                // Deep search inside nested objects / arrays
                String found = deepSearch(jsonObject, key);
                if (found != null) {
                    showResult("Key   : " + key + "\nValue : " + found + "\n(found in nested object)", false);
                    setStatus("✅  Key found in nested structure.", false);
                } else {
                    showResult("❌  Key \"" + key + "\" not found in the JSON.", true);
                    setStatus("Key not found.", true);
                }
            }

        } catch (JSONException e) {
            showResult("❌  Invalid JSON Format.\n\nError: " + e.getMessage(), true);
            setStatus("JSON Parse Error.", true);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  FEATURE 2 – Extract ALL key-value pairs
    // ══════════════════════════════════════════════════════════════════════════
    private void extractAllKeys() {
        String jsonStr = etJsonInput.getText().toString().trim();

        if (TextUtils.isEmpty(jsonStr)) {
            showError("Please enter a JSON string.");
            return;
        }

        try {
            JSONObject jsonObject = new JSONObject(jsonStr);
            StringBuilder sb = new StringBuilder();
            sb.append("══════ ALL KEY-VALUE PAIRS ══════\n\n");

            flattenJson(jsonObject, "", sb);

            showResult(sb.toString(), false);
            setStatus("✅  All keys extracted successfully.", false);

        } catch (JSONException e) {
            showResult("❌  Invalid JSON Format.\n\nError: " + e.getMessage(), true);
            setStatus("JSON Parse Error.", true);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  FEATURE 3 – Clear all fields
    // ══════════════════════════════════════════════════════════════════════════
    private void clearAll() {
        etJsonInput.setText("");
        etKey.setText("");
        tvResult.setText("Result will appear here...");
        tvResult.setTextColor(Color.parseColor("#1B1B1B"));
        setStatus("Status: Ready", false);
        Toast.makeText(this, "Fields cleared!", Toast.LENGTH_SHORT).show();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPER – Recursively flatten JSON object into key=value lines
    // ══════════════════════════════════════════════════════════════════════════
    private void flattenJson(JSONObject obj, String prefix, StringBuilder sb) throws JSONException {
        Iterator<String> keys = obj.keys();
        while (keys.hasNext()) {
            String k = keys.next();
            Object val = obj.get(k);
            String fullKey = prefix.isEmpty() ? k : prefix + "." + k;

            if (val instanceof JSONObject) {
                // Recurse into nested object
                flattenJson((JSONObject) val, fullKey, sb);
            } else if (val instanceof JSONArray) {
                // Recurse into array elements
                JSONArray arr = (JSONArray) val;
                for (int i = 0; i < arr.length(); i++) {
                    Object elem = arr.get(i);
                    if (elem instanceof JSONObject) {
                        flattenJson((JSONObject) elem, fullKey + "[" + i + "]", sb);
                    } else {
                        sb.append(fullKey).append("[").append(i).append("]")
                          .append("  =  ").append(elem).append("\n");
                    }
                }
            } else {
                sb.append(fullKey).append("  =  ").append(val).append("\n");
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPER – Depth-first search for a key inside nested JSON
    // ══════════════════════════════════════════════════════════════════════════
    private String deepSearch(JSONObject obj, String targetKey) throws JSONException {
        Iterator<String> keys = obj.keys();
        while (keys.hasNext()) {
            String k = keys.next();
            Object val = obj.get(k);

            if (k.equals(targetKey)) {
                return formatValue(val);
            }
            if (val instanceof JSONObject) {
                String found = deepSearch((JSONObject) val, targetKey);
                if (found != null) return found;
            } else if (val instanceof JSONArray) {
                JSONArray arr = (JSONArray) val;
                for (int i = 0; i < arr.length(); i++) {
                    Object elem = arr.get(i);
                    if (elem instanceof JSONObject) {
                        String found = deepSearch((JSONObject) elem, targetKey);
                        if (found != null) return found;
                    }
                }
            }
        }
        return null;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPER – Format value (pretty-print JSONObject / JSONArray)
    // ══════════════════════════════════════════════════════════════════════════
    private String formatValue(Object value) {
        if (value instanceof JSONObject) {
            try { return ((JSONObject) value).toString(2); }
            catch (JSONException e) { return value.toString(); }
        } else if (value instanceof JSONArray) {
            try { return ((JSONArray) value).toString(2); }
            catch (JSONException e) { return value.toString(); }
        }
        return String.valueOf(value);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPER – Return human-readable type name
    // ══════════════════════════════════════════════════════════════════════════
    private String getType(Object value) {
        if (value instanceof JSONObject) return "Object";
        if (value instanceof JSONArray)  return "Array";
        if (value instanceof Integer || value instanceof Long) return "Integer";
        if (value instanceof Double || value instanceof Float) return "Float";
        if (value instanceof Boolean) return "Boolean";
        return "String";
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  UI UTILITIES
    // ══════════════════════════════════════════════════════════════════════════
    private void showResult(String text, boolean isError) {
        tvResult.setText(text);
        tvResult.setTextColor(isError
                ? Color.parseColor("#B71C1C")
                : Color.parseColor("#1B1B1B"));
    }

    private void showError(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        setStatus("⚠  " + msg, true);
    }

    private void setStatus(String msg, boolean isError) {
        tvStatus.setText(msg);
        tvStatus.setTextColor(isError
                ? Color.parseColor("#C62828")
                : Color.parseColor("#2E7D32"));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SAMPLE JSON – pre-loaded for easy testing
    // ══════════════════════════════════════════════════════════════════════════
    private void loadSampleJson() {
        String sample = "{\n"
                + "  \"name\": \"Rahul Sharma\",\n"
                + "  \"age\": 21,\n"
                + "  \"email\": \"rahul@example.com\",\n"
                + "  \"isStudent\": true,\n"
                + "  \"marks\": [85, 90, 78, 92],\n"
                + "  \"address\": {\n"
                + "    \"city\": \"Pune\",\n"
                + "    \"state\": \"Maharashtra\",\n"
                + "    \"pincode\": \"411001\"\n"
                + "  },\n"
                + "  \"course\": \"B.E. Computer Engineering\"\n"
                + "}";
        etJsonInput.setText(sample);
    }
}
