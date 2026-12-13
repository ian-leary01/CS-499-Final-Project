package com.example.cs360project;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.cs360project.analytics.ProgressCalculator;
import com.example.cs360project.analytics.ProgressSummary;
import com.example.cs360project.repository.WeightRepository;

import java.util.List;
import java.util.Locale;

public class DataActivity extends AppCompatActivity {

    // Repository handles access to weight data
    private WeightRepository weightRepository;

    // Calculator handles progress analytics
    private ProgressCalculator progressCalculator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_data);

        // Get username from intent
        String username =
                getIntent().getStringExtra("username");

        // Initialize repository
        weightRepository =
                new WeightRepository(this);

        // Initialize progress calculator
        progressCalculator =
                new ProgressCalculator();

        // Load weight data and analytics
        loadWeightData(username);

        // Add Weight Button
        Button addWeightButton =
                findViewById(R.id.addWeightButton);

        addWeightButton.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            DataActivity.this,
                            AddWeightActivity.class
                    );

            intent.putExtra(
                    "username",
                    username
            );

            startActivity(intent);
        });

        // SMS Button
        Button smsButton =
                findViewById(R.id.smsButton);

        smsButton.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            DataActivity.this,
                            SMSActivity.class
                    );

            intent.putExtra(
                    "username",
                    username
            );

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {

        super.onResume();

        // Reload data when returning to this screen
        String username =
                getIntent().getStringExtra("username");

        loadWeightData(username);
    }

    private void loadWeightData(String username) {

        // Retrieve weight history through repository
        List<WeightEntry> weightEntries =
                weightRepository.getAllWeightEntries(
                        username
                );

        // Retrieve current goal from Goals table
        Double currentGoal =
                weightRepository.getGoal(
                        username
                );

        // Update progress analytics
        updateProgressSummary(
                weightEntries,
                currentGoal
        );

        // Find container for weight rows
        LinearLayout container =
                findViewById(R.id.weightContainer);

        LayoutInflater inflater =
                LayoutInflater.from(this);

        // Remove old rows before refreshing
        container.removeAllViews();

        // Display every historical weight entry
        for (WeightEntry entry : weightEntries) {

            View row =
                    inflater.inflate(
                            R.layout.weight_row,
                            container,
                            false
                    );

            TextView date =
                    row.findViewById(
                            R.id.rowDate
                    );

            TextView weight =
                    row.findViewById(
                            R.id.rowWeight
                    );

            TextView goalWeight =
                    row.findViewById(
                            R.id.rowGoalWeight
                    );

            // Display historical entry information
            date.setText(
                    entry.getDate()
            );

            weight.setText(
                    String.valueOf(
                            entry.getActualWeight()
                    )
            );

            // Preserve the goal that belonged
            // to this historical weight entry
            goalWeight.setText(
                    String.valueOf(
                            entry.getGoalWeight()
                    )
            );

            // Edit Button
            ImageButton editButton =
                    row.findViewById(
                            R.id.rowEdit
                    );

            editButton.setOnClickListener(v -> {

                Intent intent =
                        new Intent(
                                DataActivity.this,
                                EditWeightActivity.class
                        );

                intent.putExtra(
                        "id",
                        entry.getId()
                );

                intent.putExtra(
                        "username",
                        username
                );

                startActivity(intent);
            });

            container.addView(row);
        }
    }

    private void updateProgressSummary(
            List<WeightEntry> weightEntries,
            Double currentGoal) {

        // Connect analytics variables
        // to UI elements
        TextView startingWeightText =
                findViewById(
                        R.id.startingWeightText
                );

        TextView currentWeightText =
                findViewById(
                        R.id.currentWeightText
                );

        TextView weightChangeText =
                findViewById(
                        R.id.weightChangeText
                );

        TextView goalWeightText =
                findViewById(
                        R.id.goalWeightText
                );

        TextView goalProgressText =
                findViewById(
                        R.id.goalProgressText
                );

        TextView averageWeightText =
                findViewById(
                        R.id.averageWeightText
                );

        // Calculate progress using current
        // goal from relational Goals table
        ProgressSummary summary =
                progressCalculator.calculate(
                        weightEntries,
                        currentGoal
                );

        // Handle users with no weight entries
        if (summary == null) {

            startingWeightText.setText(
                    "Starting Weight: --"
            );

            currentWeightText.setText(
                    "Current Weight: --"
            );

            weightChangeText.setText(
                    "Weight Change: --"
            );

            goalWeightText.setText(
                    "Goal Weight: --"
            );

            goalProgressText.setText(
                    "Goal Progress: --"
            );

            averageWeightText.setText(
                    "Average Weight: --"
            );

            return;
        }

        // Display starting weight
        startingWeightText.setText(
                String.format(
                        Locale.US,
                        "Starting Weight: %.1f lbs",
                        summary.getStartingWeight()
                )
        );

        // Display current weight
        currentWeightText.setText(
                String.format(
                        Locale.US,
                        "Current Weight: %.1f lbs",
                        summary.getCurrentWeight()
                )
        );

        // Display weight change
        weightChangeText.setText(
                String.format(
                        Locale.US,
                        "Weight Change: %.1f lbs",
                        summary.getWeightChange()
                )
        );

        // Display current relational goal
        if (currentGoal != null) {

            goalWeightText.setText(
                    String.format(
                            Locale.US,
                            "Goal Weight: %.1f lbs",
                            currentGoal
                    )
            );

        } else {

            goalWeightText.setText(
                    "Goal Weight: --"
            );
        }

        // Display goal progress
        goalProgressText.setText(
                String.format(
                        Locale.US,
                        "Goal Progress: %.1f%%",
                        summary.getGoalProgress()
                )
        );

        // Display average recorded weight
        averageWeightText.setText(
                String.format(
                        Locale.US,
                        "Average Weight: %.1f lbs",
                        summary.getAverageWeight()
                )
        );
    }
}