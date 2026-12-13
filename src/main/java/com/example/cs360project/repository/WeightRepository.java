package com.example.cs360project.repository;

import android.content.Context;

import com.example.cs360project.DatabaseHelper;
import com.example.cs360project.WeightEntry;

import java.util.List;

public class WeightRepository {

    private final DatabaseHelper databaseHelper;

    public WeightRepository(Context context) {
        databaseHelper =
                new DatabaseHelper(context.getApplicationContext());
    }

    public boolean addWeight(
            String username,
            String date,
            double actualWeight,
            double goalWeight) {

        return databaseHelper.addWeight(
                username,
                date,
                actualWeight,
                goalWeight
        );
    }

    public List<WeightEntry> getAllWeightEntries(
            String username) {

        return databaseHelper.getAllWeightEntries(username);
    }

    public WeightEntry getWeightById(int id) {
        return databaseHelper.getWeightById(id);
    }

    public boolean updateWeight(
            int id,
            String date,
            double actualWeight,
            double goalWeight) {

        return databaseHelper.updateWeight(
                id,
                date,
                actualWeight,
                goalWeight
        );
    }

    public boolean deleteWeight(int id) {
        return databaseHelper.deleteWeight(id);
    }

    public String getPhoneNumber(String username) {
        return databaseHelper.getPhoneNumber(username);
    }

    public boolean saveGoal(
            String username,
            double targetWeight) {

        return databaseHelper.saveGoal(
                username,
                targetWeight
        );
    }

    public Double getGoal(String username) {

        return databaseHelper.getGoal(username);
    }
}
