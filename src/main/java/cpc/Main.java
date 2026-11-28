package cpc;

import cpc.api.CodeforcesApiException;
import cpc.api.CodeforcesClient;
import cpc.api.CodeforcesParser;
import cpc.model.Submission;
import cpc.stats.StatsCalculator;
import cpc.stats.TagStat;
import cpc.storage.DataStore;

import java.io.IOException;
import java.util.List;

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

            List<TagStat> stats = StatsCalculator.byTag(subs);
            for (TagStat t : StatsCalculator.weakestTags(stats, 5, 5)) {
                System.out.printf("%s: %d/%d (%.0f%%)%n",
                        t.tag(), t.solved(), t.attempted(), t.solveRate() * 100);
            }
        } catch (CodeforcesApiException | IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}