package com.example.cs360project.analytics;

import com.example.cs360project.WeightEntry;

import java.util.List;

public class ProgressCalculator {

    public ProgressSummary calculate(
            List<WeightEntry> entries,
            Double currentGoal) {

        // Cannot calculate progress without weight data
        if (entries == null || entries.isEmpty()) {
            return null;
        }

        // Database entries are ordered newest first
        WeightEntry currentEntry = entries.get(0);

        // The last entry is the oldest recorded weight
        WeightEntry startingEntry =
                entries.get(entries.size() - 1);

        // Get starting and current weight
        double startingWeight =
                startingEntry.getActualWeight();

        double currentWeight =
                currentEntry.getActualWeight();

        // Use the goal from the newest entry
        double goalWeight;

        if (currentGoal != null) {
            goalWeight = currentGoal;
        } else {
            goalWeight = currentEntry.getGoalWeight();
        }

        // Variables used to calculate weight statistics
        double totalWeight = 0.0;

        double highestWeight =
                currentEntry.getActualWeight();

        double lowestWeight =
                currentEntry.getActualWeight();

        // Examine every weight entry
        for (WeightEntry entry : entries) {

            double weight =
                    entry.getActualWeight();

            totalWeight += weight;

            if (weight > highestWeight) {
                highestWeight = weight;
            }

            if (weight < lowestWeight) {
                lowestWeight = weight;
            }
        }

        // Calculate average weight
        double averageWeight =
                totalWeight / entries.size();

        // Positive value means weight was lost
        // Negative value means weight was gained
        double weightChange =
                startingWeight - currentWeight;

        // Start goal progress at zero
        double goalProgress = 0.0;

        // Determine total weight change needed
        double totalNeeded =
                startingWeight - goalWeight;

        // Avoid division by zero
        if (totalNeeded != 0) {

            goalProgress =
                    (weightChange / totalNeeded) * 100.0;
        }

        // Keep progress between 0 and 100 percent
        goalProgress =
                Math.max(
                        0.0,
                        Math.min(100.0, goalProgress)
                );

        // Return all calculated results
        return new ProgressSummary(
                startingWeight,
                currentWeight,
                weightChange,
                averageWeight,
                highestWeight,
                lowestWeight,
                goalWeight,
                goalProgress
        );
    }
}