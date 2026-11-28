package cpc.stats;

import cpc.model.Problem;
import cpc.model.Submission;

import java.util.*;
import java.util.stream.Collectors;

public class StatsCalculator {

    public static List<TagStat> byTag(List<Submission> submissions) {
        Map<String, Set<String>> attempted = new HashMap<>();
        Map<String, Set<String>> solved = new HashMap<>();

        for (Submission s : submissions) {
            Problem p = s.getProblem();
            if (p.getTags() == null) continue;

            for (String tag : p.getTags()) {
                attempted.computeIfAbsent(tag, k -> new HashSet<>()).add(p.getId());
                if (s.isSolved()) {
                    solved.computeIfAbsent(tag, k -> new HashSet<>()).add(p.getId());
                }
            }
        }

        List<TagStat> result = new ArrayList<>();
        for (Map.Entry<String, Set<String>> e : attempted.entrySet()) {
            int solvedCount = solved.getOrDefault(e.getKey(), Set.of()).size();
            result.add(new TagStat(e.getKey(), e.getValue().size(), solvedCount));
        }
        return result;
    }

    public static List<TagStat> weakestTags(List<TagStat> stats, int minAttempted, int limit) {
        return stats.stream()
                .filter(t -> t.attempted() >= minAttempted)
                .sorted(Comparator.comparingDouble(TagStat::solveRate))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public static long totalSolved(List<Submission> submissions) {
        return submissions.stream()
                .filter(Submission::isSolved)
                .map(s -> s.getProblem().getId())
                .distinct()
                .count();
    }
}