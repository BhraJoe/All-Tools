package com.darkmatter.nexora.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.darkmatter.nexora.R;
import com.darkmatter.nexora.database.AppRepository;
import com.darkmatter.nexora.databinding.ActivityToolBinding;
import com.darkmatter.nexora.models.Tool;
import com.darkmatter.nexora.tools.ExpressionEngine;
import com.darkmatter.nexora.tools.ToolCatalog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import android.graphics.Bitmap;
import android.graphics.Color;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class ToolActivity extends AppCompatActivity {
    public static final String EXTRA_TOOL_ID = "tool_id";

    private ActivityToolBinding binding;
    private AppRepository repository;
    private Tool tool;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean favourite;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityToolBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(view -> finish());

        String toolId = getIntent().getStringExtra(EXTRA_TOOL_ID);
        tool = ToolCatalog.find(toolId);
        if (tool == null) {
            finish();
            return;
        }
        binding.toolbar.setTitle(tool.getTitle());
        repository = new AppRepository(this);
        repository.addRecent(tool.getId());

        switch (tool.getId()) {
            case "word_count":
                buildWordCounter();
                break;
            case "character_count":
                buildCharacterCounter();
                break;
            case "case_convert":
                buildCaseConverter();
                break;
            case "text_reverse":
                buildTextTransform("Reverse text", false);
                break;
            case "remove_spaces":
                buildRemoveSpaces();
                break;
            case "remove_duplicates":
                buildDuplicateRemover();
                break;
            case "password_generate":
                buildPasswordGenerator();
                break;
            case "password_strength":
                buildPasswordStrength();
                break;
            case "random_number":
                buildRandomNumber();
                break;
            case "standard_calc":
            case "scientific_calc":
                buildCalculator();
                break;
            case "percentage_calc":
                buildPercentageCalculator();
                break;
            case "age_calc":
                buildAgeCalculator();
                break;
            case "bmi_calc":
                buildBmiCalculator();
                break;
            case "discount_calc":
                buildDiscountCalculator();
                break;
            case "unit_convert":
                buildUnitConverter();
                break;
            case "notepad":
                buildNotepad();
                break;
            case "todo":
                buildTodo();
                break;
            case "stopwatch":
                buildStopwatch();
                break;
            case "countdown":
                buildCountdown();
                break;
            case "date_calc":
                buildDateCalculator();
                break;
            case "qr_generate":
                buildQrGenerator();
                break;
            default:
                buildTextTransform("Enter text", true);
        }
    }

    private TextInputLayout addInput(String hint, boolean multiline) {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(hint);
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        layout.setLayoutParams(params);
        TextInputEditText input = new TextInputEditText(layout.getContext());
        input.setInputType(multiline
                ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                : InputType.TYPE_CLASS_TEXT);
        if (multiline) input.setMinLines(5);
        layout.addView(input);
        binding.toolContent.addView(layout);
        return layout;
    }

    private MaterialButton addButton(String text) {
        MaterialButton button = new MaterialButton(this);
        button.setText(text);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        params.bottomMargin = dp(8);
        button.setLayoutParams(params);
        binding.toolContent.addView(button);
        return button;
    }

    private TextView addOutput(String initial) {
        TextView output = new TextView(this);
        output.setText(initial);
        output.setPadding(dp(16), dp(16), dp(16), dp(16));
        output.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium);
        output.setBackgroundResource(R.drawable.bg_icon_tile);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        output.setLayoutParams(params);
        binding.toolContent.addView(output);
        return output;
    }

    private TextInputEditText input(TextInputLayout layout) {
        return (TextInputEditText) layout.getEditText();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void copyText(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText(tool.getTitle(), text));
        toast("Copied");
    }

    private void buildWordCounter() {
        TextInputLayout input = addInput("Enter text", true);
        TextView output = addOutput("Words: 0\nCharacters: 0\nLines: 0");
        input.getEditText().addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s.toString();
                String trimmed = text.trim();
                int words = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
                int lines = text.isEmpty() ? 0 : text.split("\\r?\\n", -1).length;
                output.setText("Words: " + words + "\nCharacters: " + text.length() + "\nLines: " + lines);
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void buildCharacterCounter() {
        TextInputLayout input = addInput("Enter text", true);
        TextView output = addOutput("Characters: 0\nWithout spaces: 0");
        input.getEditText().addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s.toString();
                output.setText("Characters: " + text.length()
                        + "\nWithout spaces: " + text.replaceAll("\\s", "").length());
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void buildCaseConverter() {
        TextInputLayout input = addInput("Enter text", true);
        TextView output = addOutput("Converted text appears here");
        MaterialButton upper = addButton("UPPERCASE");
        upper.setOnClickListener(v -> output.setText(text(input).toUpperCase(Locale.ROOT)));
        MaterialButton lower = addButton("lowercase");
        lower.setOnClickListener(v -> output.setText(text(input).toLowerCase(Locale.ROOT)));
        MaterialButton title = addButton("Title Case");
        title.setOnClickListener(v -> output.setText(toTitleCase(text(input))));
        MaterialButton copy = addButton("Copy result");
        copy.setOnClickListener(v -> copyText(output.getText().toString()));
    }

    private void buildTextTransform(String hint, boolean copy) {
        TextInputLayout input = addInput(hint, true);
        TextView output = addOutput("Result");
        addButton("Transform").setOnClickListener(v -> {
            String value = text(input);
            output.setText(value.isEmpty() ? "" : new StringBuilder(value).reverse().toString());
        });
        if (copy) addButton("Copy result").setOnClickListener(v -> copyText(output.getText().toString()));
    }

    private void buildRemoveSpaces() {
        TextInputLayout input = addInput("Enter text", true);
        TextView output = addOutput("Cleaned text");
        addButton("Remove extra spaces").setOnClickListener(v ->
                output.setText(text(input).replaceAll("[ \\t]+", " ").replaceAll(" *\\n *", "\n").trim()));
        addButton("Copy result").setOnClickListener(v -> copyText(output.getText().toString()));
    }

    private void buildDuplicateRemover() {
        TextInputLayout input = addInput("Enter one item per line", true);
        TextView output = addOutput("Unique lines");
        addButton("Remove duplicates").setOnClickListener(v -> {
            LinkedHashSet<String> unique = new LinkedHashSet<>();
            for (String line : text(input).split("\\r?\\n", -1)) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) unique.add(trimmed);
            }
            output.setText(join(unique, "\n"));
        });
        addButton("Copy result").setOnClickListener(v -> copyText(output.getText().toString()));
    }

    private String join(Iterable<String> values, String separator) {
        StringBuilder result = new StringBuilder();
        for (String value : values) {
            if (result.length() > 0) result.append(separator);
            result.append(value);
        }
        return result.toString();
    }

    private void buildPasswordGenerator() {
        TextInputLayout length = addInput("Password length", false);
        input(length).setText("16");
        input(length).setInputType(InputType.TYPE_CLASS_NUMBER);
        CheckBox upper = new CheckBox(this);
        upper.setText("Uppercase A-Z");
        upper.setChecked(true);
        CheckBox lower = new CheckBox(this);
        lower.setText("Lowercase a-z");
        lower.setChecked(true);
        CheckBox numbers = new CheckBox(this);
        numbers.setText("Numbers 0-9");
        numbers.setChecked(true);
        CheckBox symbols = new CheckBox(this);
        symbols.setText("Symbols");
        symbols.setChecked(true);
        binding.toolContent.addView(upper);
        binding.toolContent.addView(lower);
        binding.toolContent.addView(numbers);
        binding.toolContent.addView(symbols);
        TextView output = addOutput("Generated password");
        addButton("Generate").setOnClickListener(v -> {
            try {
                int size = Integer.parseInt(text(length));
                if (size < 4 || size > 128) throw new NumberFormatException();
                String chars = "";
                if (upper.isChecked()) chars += "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
                if (lower.isChecked()) chars += "abcdefghijklmnopqrstuvwxyz";
                if (numbers.isChecked()) chars += "0123456789";
                if (symbols.isChecked()) chars += "!@#$%^&*()-_=+?";
                if (chars.isEmpty()) throw new IllegalArgumentException();
                Random random = new Random();
                char[] password = new char[size];
                for (int i = 0; i < size; i++) password[i] = chars.charAt(random.nextInt(chars.length()));
                output.setText(new String(password));
            } catch (Exception e) {
                toast("Enter a length from 4 to 128 and select a character type.");
            }
        });
        addButton("Copy").setOnClickListener(v -> copyText(output.getText().toString()));
    }

    private void buildPasswordStrength() {
        TextInputLayout input = addInput("Enter a password", false);
        input(input).setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        TextView output = addOutput("Strength: —");
        input.getEditText().addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String password = s.toString();
                int score = 0;
                if (password.length() >= 8) score++;
                if (password.length() >= 12) score++;
                if (password.matches(".*[a-z].*") && password.matches(".*[A-Z].*")) score++;
                if (password.matches(".*\\d.*")) score++;
                if (password.matches(".*[^A-Za-z0-9].*")) score++;
                String label = score <= 1 ? "Weak" : score <= 3 ? "Fair" : score == 4 ? "Strong" : "Very strong";
                output.setText("Strength: " + label + " (" + password.length() + " characters)");
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void buildRandomNumber() {
        TextInputLayout minimum = addInput("Minimum", false);
        TextInputLayout maximum = addInput("Maximum", false);
        input(minimum).setInputType(InputType.TYPE_CLASS_NUMBER);
        input(maximum).setInputType(InputType.TYPE_CLASS_NUMBER);
        input(minimum).setText("1");
        input(maximum).setText("100");
        TextView output = addOutput("Random number");
        addButton("Generate").setOnClickListener(v -> {
            try {
                int min = Integer.parseInt(text(minimum));
                int max = Integer.parseInt(text(maximum));
                if (max < min) throw new IllegalArgumentException();
                long range = (long) max - (long) min + 1L;
                if (range > Integer.MAX_VALUE) throw new IllegalArgumentException();
                int number = min + new Random().nextInt((int) range);
                output.setText(String.valueOf(number));
            } catch (Exception e) {
                toast("Enter a valid minimum and maximum.");
            }
        });
    }

    private void buildCalculator() {
        TextInputLayout expression = addInput("Expression, for example 25 × 4", false);
        TextView output = addOutput("Result");
        addButton("Calculate").setOnClickListener(v -> {
            try {
                double result = ExpressionEngine.evaluate(text(expression));
                DecimalFormat format = new DecimalFormat("#.########");
                String resultText = format.format(result);
                output.setText(resultText);
                repository.addCalculation(text(expression), resultText);
            } catch (Exception e) {
                output.setText("Error");
                toast(e.getMessage());
            }
        });
        addButton("Clear").setOnClickListener(v -> {
            input(expression).setText("");
            output.setText("Result");
        });
    }

    private void buildPercentageCalculator() {
        TextInputLayout value = addInput("Value", false);
        TextInputLayout percent = addInput("Percentage", false);
        input(value).setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input(percent).setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
        TextView output = addOutput("Result");
        addButton("Calculate").setOnClickListener(v -> {
            try {
                double a = Double.parseDouble(text(value));
                double p = Double.parseDouble(text(percent));
                output.setText(format(a * p / 100.0));
            } catch (Exception e) { toast("Enter valid numbers."); }
        });
    }

    private void buildAgeCalculator() {
        TextInputLayout birth = addInput("Birth date (YYYY-MM-DD)", false);
        TextView output = addOutput("Age");
        addButton("Calculate").setOnClickListener(v -> {
            try {
                LocalDate date = LocalDate.parse(text(birth));
                LocalDate today = LocalDate.now();
                if (date.isAfter(today)) throw new IllegalArgumentException();
                long years = ChronoUnit.YEARS.between(date, today);
                long days = ChronoUnit.DAYS.between(date.plusYears(years), today);
                output.setText(years + " years, " + days + " days");
            } catch (Exception e) { toast("Enter a valid past date in YYYY-MM-DD format."); }
        });
    }

    private void buildBmiCalculator() {
        TextInputLayout weight = addInput("Weight (kg)", false);
        TextInputLayout height = addInput("Height (cm)", false);
        TextView output = addOutput("BMI");
        addButton("Calculate").setOnClickListener(v -> {
            try {
                double kg = Double.parseDouble(text(weight));
                double cm = Double.parseDouble(text(height));
                if (kg <= 0 || cm <= 0) throw new IllegalArgumentException();
                double bmi = kg / Math.pow(cm / 100.0, 2);
                String category = bmi < 18.5 ? "Underweight" : bmi < 25 ? "Normal" : bmi < 30 ? "Overweight" : "Obesity";
                output.setText(format(bmi) + " · " + category);
            } catch (Exception e) { toast("Enter valid weight and height."); }
        });
    }

    private void buildDiscountCalculator() {
        TextInputLayout price = addInput("Original price", false);
        TextInputLayout discount = addInput("Discount (%)", false);
        TextView output = addOutput("Final price");
        addButton("Calculate").setOnClickListener(v -> {
            try {
                double original = Double.parseDouble(text(price));
                double percent = Double.parseDouble(text(discount));
                if (original < 0 || percent < 0 || percent > 100) throw new IllegalArgumentException();
                double finalPrice = original * (1 - percent / 100.0);
                output.setText("Final: " + format(finalPrice) + "\nSavings: " + format(original - finalPrice));
            } catch (Exception e) { toast("Enter a valid price and discount from 0 to 100."); }
        });
    }

    private void buildUnitConverter() {
        TextInputLayout value = addInput("Value", false);
        Spinner category = new Spinner(this);
        Spinner source = new Spinner(this);
        Spinner target = new Spinner(this);
        binding.toolContent.addView(category);
        binding.toolContent.addView(source);
        binding.toolContent.addView(target);
        List<String> categories = List.of("Length", "Weight", "Temperature");
        category.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));
        category.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                List<String> units;
                if (position == 0) units = List.of("Meters", "Kilometers", "Centimeters", "Miles", "Feet");
                else if (position == 1) units = List.of("Kilograms", "Grams", "Pounds", "Ounces");
                else units = List.of("Celsius", "Fahrenheit", "Kelvin");
                source.setAdapter(new ArrayAdapter<>(ToolActivity.this, android.R.layout.simple_spinner_dropdown_item, units));
                target.setAdapter(new ArrayAdapter<>(ToolActivity.this, android.R.layout.simple_spinner_dropdown_item, units));
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
        TextView output = addOutput("Converted value");
        addButton("Convert").setOnClickListener(v -> {
            try {
                double input = Double.parseDouble(text(value));
                int categoryIndex = category.getSelectedItemPosition();
                String from = String.valueOf(source.getSelectedItem());
                String to = String.valueOf(target.getSelectedItem());
                output.setText(format(convertUnit(input, categoryIndex, from, to)) + " " + to);
            } catch (Exception e) { toast("Enter a valid number."); }
        });
    }

    private double convertUnit(double value, int category, String from, String to) {
        if (category == 0) {
            double meters = value;
            if ("Kilometers".equals(from)) meters *= 1000;
            else if ("Centimeters".equals(from)) meters /= 100;
            else if ("Miles".equals(from)) meters *= 1609.344;
            else if ("Feet".equals(from)) meters *= 0.3048;
            if ("Kilometers".equals(to)) return meters / 1000;
            if ("Centimeters".equals(to)) return meters * 100;
            if ("Miles".equals(to)) return meters / 1609.344;
            if ("Feet".equals(to)) return meters / 0.3048;
            return meters;
        }
        if (category == 1) {
            double kilograms = value;
            if ("Grams".equals(from)) kilograms /= 1000;
            else if ("Pounds".equals(from)) kilograms *= 0.45359237;
            else if ("Ounces".equals(from)) kilograms *= 0.028349523125;
            if ("Grams".equals(to)) return kilograms * 1000;
            if ("Pounds".equals(to)) return kilograms / 0.45359237;
            if ("Ounces".equals(to)) return kilograms / 0.028349523125;
            return kilograms;
        }
        double celsius = "Fahrenheit".equals(from) ? (value - 32) * 5 / 9
                : "Kelvin".equals(from) ? value - 273.15 : value;
        if ("Fahrenheit".equals(to)) return celsius * 9 / 5 + 32;
        if ("Kelvin".equals(to)) return celsius + 273.15;
        return celsius;
    }

    private void buildQrGenerator() {
        TextInputLayout input = addInput("Text or URL", true);
        TextView output = addOutput("QR preview");
        android.widget.ImageView preview = new android.widget.ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setMaxHeight(dp(300));
        preview.setPadding(dp(16), dp(16), dp(16), dp(16));
        binding.toolContent.addView(preview);
        final Bitmap[] qrBitmap = {null};
        addButton("Generate QR").setOnClickListener(v -> {
            String value = text(input);
            if (value.isEmpty()) {
                toast("Enter text or a URL.");
                return;
            }
            try {
                BitMatrix matrix = new MultiFormatWriter().encode(
                        value, BarcodeFormat.QR_CODE, 700, 700);
                Bitmap bitmap = Bitmap.createBitmap(700, 700, Bitmap.Config.ARGB_8888);
                for (int y = 0; y < 700; y++) {
                    for (int x = 0; x < 700; x++) {
                        bitmap.setPixel(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
                    }
                }
                qrBitmap[0] = bitmap;
                preview.setImageBitmap(bitmap);
                output.setText("QR code ready");
            } catch (Exception e) {
                toast("Could not generate this QR code.");
            }
        });
        addButton("Save QR").setOnClickListener(v -> {
            if (qrBitmap[0] == null) {
                toast("Generate a QR code first.");
                return;
            }
            try {
                java.io.File file = new java.io.File(getCacheDir(), "all-tools-qr-" + System.currentTimeMillis() + ".png");
                java.io.FileOutputStream stream = new java.io.FileOutputStream(file);
                qrBitmap[0].compress(Bitmap.CompressFormat.PNG, 100, stream);
                stream.close();
                android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                        this, getPackageName() + ".fileprovider", file);
                android.content.Intent share = new android.content.Intent(android.content.Intent.ACTION_SEND);
                share.setType("image/png");
                share.putExtra(android.content.Intent.EXTRA_STREAM, uri);
                share.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(android.content.Intent.createChooser(share, "Share QR code"));
            } catch (Exception e) {
                toast("Could not save the QR code.");
            }
        });
    }

    private void buildNotepad() {
        TextInputLayout title = addInput("Note title", false);
        TextInputLayout content = addInput("Write your note", true);
        addButton("Save note").setOnClickListener(v -> {
            if (text(title).isEmpty() && text(content).isEmpty()) {
                toast("Enter a title or note.");
                return;
            }
            repository.addNote(text(title), text(content));
            toast("Note saved");
        });
    }

    private void buildTodo() {
        TextInputLayout task = addInput("New task", false);
        addButton("Add task").setOnClickListener(v -> {
            if (text(task).isEmpty()) {
                toast("Enter a task.");
                return;
            }
            repository.addTask(text(task));
            input(task).setText("");
            toast("Task added");
        });
    }

    private void buildStopwatch() {
        TextView time = addOutput("00:00.0");
        final long[] startedAt = {0};
        final boolean[] running = {false};
        final Runnable[] ticker = new Runnable[1];
        ticker[0] = () -> {
            if (running[0]) {
                long elapsed = SystemClock.elapsedRealtime() - startedAt[0];
                time.setText(formatElapsed(elapsed));
                handler.postDelayed(ticker[0], 50);
            }
        };
        addButton("Start").setOnClickListener(v -> {
            if (!running[0]) {
                running[0] = true;
                startedAt[0] = SystemClock.elapsedRealtime();
                handler.post(ticker[0]);
            }
        });
        addButton("Stop").setOnClickListener(v -> running[0] = false);
        addButton("Reset").setOnClickListener(v -> {
            running[0] = false;
            time.setText("00:00.0");
        });
    }

    private void buildCountdown() {
        TextInputLayout seconds = addInput("Seconds", false);
        input(seconds).setInputType(InputType.TYPE_CLASS_NUMBER);
        input(seconds).setText("60");
        TextView time = addOutput("01:00");
        final boolean[] running = {false};
        final int[] remaining = {60};
        final Runnable[] ticker = new Runnable[1];
        ticker[0] = () -> {
            if (running[0] && remaining[0] > 0) {
                remaining[0]--;
                time.setText(formatCountdown(remaining[0]));
                if (remaining[0] == 0) {
                    running[0] = false;
                    toast("Countdown complete");
                } else handler.postDelayed(ticker[0], 1000);
            }
        };
        addButton("Start").setOnClickListener(v -> {
            try {
                remaining[0] = Integer.parseInt(text(seconds));
                if (remaining[0] <= 0 || remaining[0] > 86400) throw new IllegalArgumentException();
                time.setText(formatCountdown(remaining[0]));
                running[0] = true;
                handler.removeCallbacks(ticker[0]);
                handler.postDelayed(ticker[0], 1000);
            } catch (Exception e) { toast("Enter between 1 and 86400 seconds."); }
        });
        addButton("Stop").setOnClickListener(v -> running[0] = false);
    }

    private void buildDateCalculator() {
        TextInputLayout first = addInput("First date (YYYY-MM-DD)", false);
        TextInputLayout second = addInput("Second date (YYYY-MM-DD)", false);
        TextView output = addOutput("Difference");
        addButton("Calculate").setOnClickListener(v -> {
            try {
                LocalDate a = LocalDate.parse(text(first));
                LocalDate b = LocalDate.parse(text(second));
                long days = Math.abs(ChronoUnit.DAYS.between(a, b));
                output.setText(days + " days");
            } catch (Exception e) { toast("Enter valid dates in YYYY-MM-DD format."); }
        });
    }

    private String text(TextInputLayout layout) {
        TextInputEditText editText = (TextInputEditText) layout.getEditText();
        return editText == null || editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private String toTitleCase(String text) {
        StringBuilder result = new StringBuilder();
        boolean nextUpper = true;
        for (char c : text.toLowerCase(Locale.ROOT).toCharArray()) {
            if (Character.isLetter(c) && nextUpper) {
                result.append(Character.toUpperCase(c));
                nextUpper = false;
            } else {
                result.append(c);
                if (Character.isWhitespace(c)) nextUpper = true;
            }
        }
        return result.toString();
    }

    private String format(double value) {
        return new DecimalFormat("#.########").format(value);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(Menu.NONE, 1, Menu.NONE, "Favorite")
                .setIcon(R.drawable.ic_favorite)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1 && tool != null) {
            favourite = !favourite;
            repository.setFavourite(tool.getId(), favourite);
            item.setTitle(favourite ? "Remove favorite" : "Favorite");
            Toast.makeText(this, favourite ? "Added to favorites" : "Removed from favorites",
                    Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private String formatElapsed(long elapsed) {
        long minutes = elapsed / 60000;
        long seconds = (elapsed / 1000) % 60;
        long tenths = (elapsed / 100) % 10;
        return String.format(Locale.US, "%02d:%02d.%d", minutes, seconds, tenths);
    }

    private String formatCountdown(int seconds) {
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;
        return hours > 0
                ? String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, secs)
                : String.format(Locale.US, "%02d:%02d", minutes, secs);
    }
}
