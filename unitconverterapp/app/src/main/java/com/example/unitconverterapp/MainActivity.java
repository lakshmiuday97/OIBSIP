package com.example.unitconverterapp;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Declare UI elements
    private EditText editTextValue;
    private Spinner spinnerCategory, spinnerSourceUnit, spinnerTargetUnit;
    private Button buttonConvert, buttonClear;
    private TextView textViewResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize all views
        initializeViews();

        // Setup the category spinner and its listener
        setupCategorySpinner();

        // Setup Convert button click listener
        buttonConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performConversion();
            }
        });

        // Setup Clear button click listener
        buttonClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearFields();
            }
        });
    }

    /**
     * Initializes all the UI elements from the XML layout.
     */
    private void initializeViews() {
        editTextValue = findViewById(R.id.editTextValue);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerSourceUnit = findViewById(R.id.spinnerSourceUnit);
        spinnerTargetUnit = findViewById(R.id.spinnerTargetUnit);
        buttonConvert = findViewById(R.id.buttonConvert);
        buttonClear = findViewById(R.id.buttonClear);
        textViewResult = findViewById(R.id.textViewResult);
    }

    /**
     * Sets up the category spinner with data and a listener to update unit spinners.
     */
    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Update unit spinners based on selected category
                updateUnitSpinners(position);
                // Clear the previous result when category changes
                textViewResult.setText(getString(R.string.result_label));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    /**
     * Updates the source and target unit spinners based on the selected category index.
     * @param categoryIndex 0 for Length, 1 for Weight, 2 for Volume
     */
    private void updateUnitSpinners(int categoryIndex) {
        int unitArrayId;
        switch (categoryIndex) {
            case 0: // Length
                unitArrayId = R.array.length_units;
                break;
            case 1: // Weight
                unitArrayId = R.array.weight_units;
                break;
            case 2: // Volume
                unitArrayId = R.array.volume_units;
                break;
            default:
                unitArrayId = R.array.length_units;
        }

        ArrayAdapter<CharSequence> unitAdapter = ArrayAdapter.createFromResource(this,
                unitArrayId, android.R.layout.simple_spinner_item);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerSourceUnit.setAdapter(unitAdapter);
        spinnerTargetUnit.setAdapter(unitAdapter);
    }

    /**
     * Performs the conversion based on the user input and selected units.
     */
    private void performConversion() {
        String input = editTextValue.getText().toString();

        if (validateInput(input)) {
            double value = Double.parseDouble(input);
            int categoryPosition = spinnerCategory.getSelectedItemPosition();
            String sourceUnit = spinnerSourceUnit.getSelectedItem().toString();
            String targetUnit = spinnerTargetUnit.getSelectedItem().toString();
            double result = 0;

            // Extract unit short name from string like "Metre (m)" -> "m"
            String sourceSymbol = sourceUnit.substring(sourceUnit.indexOf("(") + 1, sourceUnit.indexOf(")"));
            String targetSymbol = targetUnit.substring(targetUnit.indexOf("(") + 1, targetUnit.indexOf(")"));

            // Perform conversion based on category
            switch (categoryPosition) {
                case 0: // Length
                    result = convertLength(value, sourceSymbol, targetSymbol);
                    break;
                case 1: // Weight
                    result = convertWeight(value, sourceSymbol, targetSymbol);
                    break;
                case 2: // Volume
                    result = convertVolume(value, sourceSymbol, targetSymbol);
                    break;
            }

            // Display result formatted to 2 decimal places
            String resultText = String.format(Locale.getDefault(), "Result:\n%s %s = %.2f %s",
                    input, sourceSymbol, result, targetSymbol);
            textViewResult.setText(resultText);
        }
    }

    /**
     * Validates that the input is a valid numeric value.
     */
    private boolean validateInput(String input) {
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter a valid numeric value.", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            Double.parseDouble(input);
            return true;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid numeric value.", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    /**
     * Conversion logic for Length using Metre as base unit.
     */
    private double convertLength(double value, String from, String to) {
        double inMeters;
        // Convert to base unit (m)
        switch (from) {
            case "mm": inMeters = value * 0.001; break;
            case "cm": inMeters = value * 0.01; break;
            case "m": inMeters = value; break;
            case "km": inMeters = value * 1000.0; break;
            case "in": inMeters = value * 0.0254; break;
            case "ft": inMeters = value * 0.3048; break;
            default: inMeters = 0;
        }

        // Convert from base unit to target unit
        switch (to) {
            case "mm": return inMeters / 0.001;
            case "cm": return inMeters / 0.01;
            case "m": return inMeters;
            case "km": return inMeters / 1000.0;
            case "in": return inMeters / 0.0254;
            case "ft": return inMeters / 0.3048;
            default: return 0;
        }
    }

    /**
     * Conversion logic for Weight using Gram as base unit.
     */
    private double convertWeight(double value, String from, String to) {
        double inGrams;
        // Convert to base unit (g)
        switch (from) {
            case "mg": inGrams = value * 0.001; break;
            case "g": inGrams = value; break;
            case "kg": inGrams = value * 1000.0; break;
            case "lb": inGrams = value * 453.592; break;
            default: inGrams = 0;
        }

        // Convert from base unit to target unit
        switch (to) {
            case "mg": return inGrams / 0.001;
            case "g": return inGrams;
            case "kg": return inGrams / 1000.0;
            case "lb": return inGrams / 453.592;
            default: return 0;
        }
    }

    /**
     * Conversion logic for Volume using Litre as base unit.
     */
    private double convertVolume(double value, String from, String to) {
        double inLitres;
        // Convert to base unit (L)
        switch (from) {
            case "mL": inLitres = value * 0.001; break;
            case "L": inLitres = value; break;
            case "m³": inLitres = value * 1000.0; break;
            case "gal": inLitres = value * 3.78541; break;
            default: inLitres = 0;
        }

        // Convert from base unit to target unit
        switch (to) {
            case "mL": return inLitres / 0.001;
            case "L": return inLitres;
            case "m³": return inLitres / 1000.0;
            case "gal": return inLitres / 3.78541;
            default: return 0;
        }
    }

    /**
     * Clears the input field and result text, and resets unit spinners.
     */
    private void clearFields() {
        editTextValue.setText("");
        textViewResult.setText(getString(R.string.result_label));
        spinnerSourceUnit.setSelection(0);
        spinnerTargetUnit.setSelection(0);
    }
}
