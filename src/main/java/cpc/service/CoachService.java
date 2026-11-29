package cpc.service;

import com.google.gson.JsonObject;
import cpc.api.CodeforcesApiException;
import cpc.api.CodeforcesClient;
import cpc.api.CodeforcesParser;
import cpc.model.Problem;
import cpc.model.Submission;
import cpc.recommend.Recommender;
import cpc.stats.StatsCalculator;
import cpc.stats.TagStat;
import cpc.storage.DataStore;

import java.io.IOException;
import java.util.List;

public class CoachService {

    public record Result(String handle, int rating, long solved,
                         List<TagStat> weakTags, List<Problem> recommendations) {}

    private final CodeforcesClient client = new CodeforcesClient();

    public Result analyze(String handle, boolean forceRefresh)
            throws CodeforcesApiException, IOException {

        JsonObject info = client.getUserInfo(handle);
        int rating = info.has("rating") ? info.get("rating").getAsInt() : 800;

        List<Submission> subs = forceRefresh ? null : DataStore.loadSubmissions(handle);
        if (subs == null) {
            subs = CodeforcesParser.parseSubmissions(client.getSubmissions(handle));
            DataStore.saveSubmissions(handle, subs);
        }

        List<Problem> problems = DataStore.loadProblems();
        if (problems == null) {
            problems = CodeforcesParser.parseProblems(client.getProblemset());
            DataStore.saveProblems(problems);
        }

        List<TagStat> stats = StatsCalculator.byTag(subs);
        List<TagStat> weak = StatsCalculator.weakestTags(stats, 5, 8);
        List<Problem> recs = Recommender.recommend(subs, problems, weak, rating, 15);

        return new Result(handle, rating, StatsCalculator.totalSolved(subs), weak, recs);
    }
}