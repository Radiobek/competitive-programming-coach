package cpc;

import cpc.api.CodeforcesApiException;
import cpc.api.CodeforcesClient;
import cpc.api.CodeforcesParser;
import cpc.model.Submission;
import cpc.model.Problem;
import cpc.stats.StatsCalculator;
import cpc.stats.TagStat;
import cpc.storage.DataStore;
import cpc.recommend.Recommender;

import java.io.IOException;
import java.util.List;
import com.google.gson.JsonObject;

public class Main {
    public static void main(String[] args) {
        String handle = "Radiobas";
        CodeforcesClient client = new CodeforcesClient();
        try {
            List<Submission> subs = DataStore.loadSubmissions(handle);
            if (subs == null) {
                System.out.println("Downloading...");
                subs = CodeforcesParser.parseSubmissions(client.getSubmissions(handle));
                DataStore.saveSubmissions(handle, subs);
            } else {
                System.out.println("Loaded from file.");
            }

            System.out.println("Solved problems: " + StatsCalculator.totalSolved(subs));

            JsonObject info = client.getUserInfo(handle);
            int rating = info.has("rating") ? info.get("rating").getAsInt() : 800;

            List<Problem> problems = DataStore.loadProblems();
            if (problems == null) {
                problems = CodeforcesParser.parseProblems(client.getProblemset());
                DataStore.saveProblems(problems);
            }

            List<TagStat> stats = StatsCalculator.byTag(subs);
            List<TagStat> weak = StatsCalculator.weakestTags(stats, 5, 5);

            System.out.println("Weakest tags:");
            for (TagStat t : weak) {
                System.out.printf("  %s: %d/%d (%.0f%%)%n", t.tag(), t.solved(), t.attempted(), t.solveRate() * 100);
            }

            System.out.println("Recommended problems:");
            for (Problem p : Recommender.recommend(subs, problems, weak, rating, 10)) {
                System.out.println("  " + p.getRating() + "  " + p.getName() + "  " + p.getTags() + "  " + p.getUrl());
            }
        } catch (CodeforcesApiException | IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}