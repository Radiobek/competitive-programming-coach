package cpc.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import cpc.model.Problem;
import cpc.model.Submission;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class DataStore {
    private static final Path DIR = Path.of(System.getProperty("user.home"), ".cpc", "data");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void saveSubmissions(String handle, List<Submission> submissions) throws IOException {
        Files.createDirectories(DIR);
        Files.writeString(DIR.resolve(handle + "_submissions.json"), GSON.toJson(submissions));
    }

    public static List<Submission> loadSubmissions(String handle) throws IOException {
        Path file = DIR.resolve(handle + "_submissions.json");
        if (!Files.exists(file)) {
            return null; // nothing saved yet
        }
        return GSON.fromJson(Files.readString(file), new TypeToken<List<Submission>>() {}.getType());
    }

    public static void saveProblems(List<Problem> problems) throws IOException {
        Files.createDirectories(DIR);
        Files.writeString(DIR.resolve("problemset.json"), GSON.toJson(problems));
    }

    public static List<Problem> loadProblems() throws IOException {
        Path file = DIR.resolve("problemset.json");
        if (!Files.exists(file)) {
            return null;
        }
        return GSON.fromJson(Files.readString(file), new TypeToken<List<Problem>>() {}.getType());
    }
}