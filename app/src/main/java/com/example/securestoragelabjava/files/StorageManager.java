package com.example.securestoragelabjava.files;

import android.content.Context;
import com.example.securestoragelabjava.model.Student;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class StorageManager {
    private static final String JSON_FILE = "students_data.json";
    private static final String TEMP_CACHE_FILE = "temp_cache.tmp";
    private static final String EXPORT_FILE = "exported_data.txt";

    private final Context context;

    public StorageManager(Context context) {
        this.context = context.getApplicationContext();
    }

    // --- INTERNAL STORAGE (JSON) ---
    public void saveStudents(List<Student> students) throws Exception {
        JSONArray array = new JSONArray();
        for (Student s : students) {
            JSONObject obj = new JSONObject();
            obj.put("id", s.id);
            obj.put("name", s.name);
            obj.put("age", s.age);
            array.put(obj);
        }
        writeInternal(JSON_FILE, array.toString());
    }

    public List<Student> loadStudents() {
        try {
            String content = readInternal(JSON_FILE);
            if (content == null || content.isEmpty()) return new ArrayList<>();
            JSONArray array = new JSONArray(content);
            List<Student> list = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                list.add(new Student(obj.getInt("id"), obj.getString("name"), obj.getInt("age")));
            }
            return list;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private void writeInternal(String filename, String data) throws Exception {
        try (FileOutputStream fos = context.openFileOutput(filename, Context.MODE_PRIVATE)) {
            fos.write(data.getBytes(StandardCharsets.UTF_8));
        }
    }

    private String readInternal(String filename) {
        try (FileInputStream fis = context.openFileInput(filename)) {
            byte[] bytes = new byte[fis.available()];
            fis.read(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    // --- CACHE STORAGE ---
    public void writeToCache(String content) throws Exception {
        File cacheFile = new File(context.getCacheDir(), TEMP_CACHE_FILE);
        try (FileOutputStream fos = new FileOutputStream(cacheFile)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public int clearCache() {
        File[] files = context.getCacheDir().listFiles();
        int count = 0;
        if (files != null) {
            for (File f : files) {
                if (f.delete()) count++;
            }
        }
        return count;
    }

    // --- EXTERNAL APP-SPECIFIC ---
    public String exportToExternal(String data) throws Exception {
        File externalDir = context.getExternalFilesDir(null);
        if (externalDir == null) throw new Exception("External storage unavailable");
        File file = new File(externalDir, EXPORT_FILE);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data.getBytes(StandardCharsets.UTF_8));
        }
        return file.getAbsolutePath();
    }

    public void deleteAllData() {
        context.deleteFile(JSON_FILE);
        new File(context.getCacheDir(), TEMP_CACHE_FILE).delete();
        File externalDir = context.getExternalFilesDir(null);
        if (externalDir != null) {
            new File(externalDir, EXPORT_FILE).delete();
        }
    }
}
