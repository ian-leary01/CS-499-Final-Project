package com.example.cs360project.analytics;

public class ProgressSummary {

    private final double startingWeight;
    private final double currentWeight;
    private final double weightChange;
    private final double averageWeight;
    private final double highestWeight;
    private final double lowestWeight;
    private final double goalWeight;
    private final double goalProgress;

    public ProgressSummary(
            double startingWeight,
            double currentWeight,
            double weightChange,
            double averageWeight,
            double highestWeight,
            double lowestWeight,
            double goalWeight,
            double goalProgress) {

        this.startingWeight = startingWeight;
        this.currentWeight = currentWeight;
        this.weightChange = weightChange;
        this.averageWeight = averageWeight;
        this.highestWeight = highestWeight;
        this.lowestWeight = lowestWeight;
        this.goalWeight = goalWeight;
        this.goalProgress = goalProgress;
    }

    public double getStartingWeight() {
        return startingWeight;
    }

    public double getCurrentWeight() {
        return currentWeight;
    }

    public double getWeightChange() {
        return weightChange;
    }

    public double getAverageWeight() {
        return averageWeight;
    }

    public double getHighestWeight() {
        return highestWeight;
    }

    public double getLowestWeight() {
        return lowestWeight;
    }

    public double getGoalWeight() {
        return goalWeight;
    }

    public double getGoalProgress() {
        return goalProgress;
    }
}