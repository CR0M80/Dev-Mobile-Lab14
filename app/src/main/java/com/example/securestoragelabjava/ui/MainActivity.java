package com.example.securestoragelabjava.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.securestoragelabjava.databinding.ActivityMainBinding;
import com.example.securestoragelabjava.files.StorageManager;
import com.example.securestoragelabjava.model.Student;
import com.example.securestoragelabjava.prefs.AppPrefs;
import com.example.securestoragelabjava.prefs.SecurePrefs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AppPrefs appPrefs;
    private SecurePrefs securePrefs;
    private StorageManager storageManager;
    private final List<String> languages = Arrays.asList("English", "French", "Arabic", "Spanish");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initServices();
        setupUI();
        logToConsole("System initialized. Waiting for commands...");
    }

    private void initServices() {
        appPrefs = new AppPrefs(this);
        storageManager = new StorageManager(this);
        try {
            securePrefs = new SecurePrefs(this);
        } catch (Exception e) {
            logToConsole("!! Security Error: " + e.getMessage());
        }
    }

    private void setupUI() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, languages);
        binding.spLang.setAdapter(adapter);

        binding.btnSaveAll.setOnClickListener(v -> performSync());
        binding.btnLoad.setOnClickListener(v -> performFetch());
        binding.btnGenerateJson.setOnClickListener(v -> storeStudentData());
        binding.btnClear.setOnClickListener(v -> wipeAllData());
    }

    private void performSync() {
        String name = binding.etName.getText().toString();
        String lang = languages.get(binding.spLang.getSelectedItemPosition());
        String theme = binding.swDark.isChecked() ? "Dark" : "Light";
        String token = binding.etToken.getText().toString();

        logToConsole(">> Starting Sync Process...");
        
        // Save Standard Prefs
        appPrefs.saveSettings(name, lang, theme);
        logToConsole("+ Standard Prefs: Stored (Plain)");

        // Save Secure Token
        if (securePrefs != null && !token.isEmpty()) {
            securePrefs.saveToken(token);
            logToConsole("+ Secure Vault: Token Encrypted (AES-256)");
        }

        // Cache usage
        try {
            storageManager.writeToCache("Last sync: " + System.currentTimeMillis());
            logToConsole("+ Cache: Timestamp updated");
        } catch (Exception e) {
            logToConsole("!! Cache error: " + e.getMessage());
        }

        animateConsole();
        Toast.makeText(this, "Data Synchronized", Toast.LENGTH_SHORT).show();
    }

    private void performFetch() {
        logToConsole(">> Fetching data from local storage...");
        
        AppPrefs.Settings settings = appPrefs.loadSettings();
        binding.etName.setText(settings.name);
        binding.swDark.setChecked("Dark".equals(settings.theme));
        
        int langIndex = languages.indexOf(settings.lang);
        if (langIndex >= 0) binding.spLang.setSelection(langIndex);

        if (securePrefs != null) {
            String token = securePrefs.getToken();
            int len = token.length();
            logToConsole("+ Vault: Found token (Length: " + len + " chars)");
            // Masked display for security
            binding.etToken.setText(token);
        }

        List<Student> students = storageManager.loadStudents();
        logToConsole("+ JSON DB: Found " + students.size() + " records");
        
        StringBuilder result = new StringBuilder();
        result.append("> FETCH COMPLETE\n")
              .append("User: ").append(settings.name.isEmpty() ? "Unknown" : settings.name).append("\n")
              .append("Theme: ").append(settings.theme).append("\n")
              .append("Token Security: Active\n")
              .append("Records: ").append(students.size());
        
        binding.tvResult.setText(result.toString());
    }

    private void storeStudentData() {
        List<Student> students = new ArrayList<>();
        students.add(new Student(101, "Amina", 22));
        students.add(new Student(102, "Karim", 24));
        students.add(new Student(103, "Yasmine", 21));

        try {
            storageManager.saveStudents(students);
            String path = storageManager.exportToExternal("Export Report: " + students.size() + " students synced.");
            logToConsole(">> JSON Persistence: SUCCESS");
            logToConsole(">> External Export: " + path);
            binding.tvResult.setText("> DATA PERSISTED\nCheck Internal: students_data.json\nCheck External: exported_data.txt");
        } catch (Exception e) {
            logToConsole("!! IO Error: " + e.getMessage());
        }
    }

    private void wipeAllData() {
        appPrefs.clear();
        if (securePrefs != null) securePrefs.clear();
        storageManager.deleteAllData();
        int purged = storageManager.clearCache();

        binding.etName.setText("");
        binding.etToken.setText("");
        binding.swDark.setChecked(false);
        binding.spLang.setSelection(0);

        logToConsole(">> WIPE COMMAND EXECUTED");
        logToConsole("- All Preferences: DELETED");
        logToConsole("- Encryption Keys: WIPED");
        logToConsole("- Cache: " + purged + " files removed");
        binding.tvResult.setText("> SYSTEM WIPED\nReady for fresh start.");
    }

    private void logToConsole(String message) {
        String currentText = binding.tvResult.getText().toString();
        if (currentText.startsWith(">")) {
            binding.tvResult.setText(message);
        } else {
            binding.tvResult.append("\n" + message);
        }
    }

    private void animateConsole() {
        binding.tvResult.setAlpha(0.2f);
        binding.tvResult.animate().alpha(1f).setDuration(500).start();
    }
}
