package cpc.recommend;

import cpc.model.Problem;
import cpc.model.Submission;
import cpc.stats.TagStat;

import java.util.*;
import java.util.stream.Collectors;

public class Recommender {

    public static List<Problem> recommend(List<Submission> submissions, List<Problem> allProblems,
                                          List<TagStat> weakTags, int userRating, int limit) {
        Set<String> solvedIds = submissions.stream()
                .filter(Submission::isSolved)
                .map(s -> s.getProblem().getId())
                .collect(Collectors.toSet());

        Set<String> weak = weakTags.stream().map(TagStat::tag).collect(Collectors.toSet());
        int target = userRating + 100;

        return allProblems.stream()
                .filter(p -> p.getRating() != null && p.getTags() != null)
                .filter(p -> !solvedIds.contains(p.getId()))
                .filter(p -> Math.abs(p.getRating() - target) <= 200)
                .filter(p -> matches(p, weak) > 0)
                .sorted(Comparator
                        .comparingInt((Problem p) -> -matches(p, weak))
                        .thenComparingInt(p -> Math.abs(p.getRating() - target)))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private static int matches(Problem p, Set<String> weak) {
        int count = 0;
        for (String tag : p.getTags()) {
            if (weak.contains(tag)) count++;
        }
        return count;
    }
}