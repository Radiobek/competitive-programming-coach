package cpc.stats;

public record TagStat(String tag, int attempted, int solved) {
    public double solveRate() {
        return attempted == 0 ? 0 : (double) solved / attempted;
    }
}