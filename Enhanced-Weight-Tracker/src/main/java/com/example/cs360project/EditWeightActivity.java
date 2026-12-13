package com.example.cs360project;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.cs360project.repository.WeightRepository;

public class EditWeightActivity extends AppCompatActivity {

    WeightRepository weightRepository;

    EditText dateInput, actualWeightInput, goalWeightInput;

    Button saveWeightButton, deleteButton;

    int id;

    String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit_weight);

        // Initialize Weight Repository
        weightRepository = new WeightRepository(this);

        // Get weight data from intent
        id = getIntent().getIntExtra("id", -1);

        username = getIntent().getStringExtra("username");

        // Connect variables to UI elements
        dateInput = findViewById(R.id.editDate);

        actualWeightInput =
                findViewById(R.id.editActualWeight);

        goalWeightInput =
                findViewById(R.id.editGoalWeight);

        saveWeightButton =
                findViewById(R.id.saveWeightButton);

        deleteButton =
                findViewById(R.id.deleteButton);

        // Retrieve the selected weight through repository
        WeightEntry entry =
                weightRepository.getWeightById(id);

        if (entry != null) {

            // Set weight data to edit text fields
            dateInput.setText(entry.getDate());

            actualWeightInput.setText(
                    String.valueOf(
                            entry.getActualWeight()
                    )
            );

            goalWeightInput.setText(
                    String.valueOf(
                            entry.getGoalWeight()
                    )
            );
        }

        // Save Weight Button
        saveWeightButton.setOnClickListener(v -> {

            // Get input values
            String newDate =
                    dateInput.getText()
                            .toString()
                            .trim();

            String newActualWeight =
                    actualWeightInput.getText()
                            .toString()
                            .trim();

            String newGoalWeight =
                    goalWeightInput.getText()
                            .toString()
                            .trim();

            // Validate fields
            if (newDate.isEmpty()
                    || newActualWeight.isEmpty()
                    || newGoalWeight.isEmpty()) {

                Toast.makeText(
                        EditWeightActivity.this,
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Update weight through repository
            boolean updated =
                    weightRepository.updateWeight(
                            id,
                            newDate,
                            Double.parseDouble(
                                    newActualWeight
                            ),
                            Double.parseDouble(
                                    newGoalWeight
                            )
                    );

            if (updated) {

                Toast.makeText(
                        EditWeightActivity.this,
                        "Weight Entry Updated",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {

                Toast.makeText(
                        EditWeightActivity.this,
                        "Failed to Update Weight Entry",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // Delete Button
        deleteButton.setOnClickListener(v -> {

            // Delete weight through repository
            boolean deleted =
                    weightRepository.deleteWeight(id);

            if (deleted) {

                Toast.makeText(
                        EditWeightActivity.this,
                        "Weight Entry Deleted",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {

                Toast.makeText(
                        EditWeightActivity.this,
                        "Failed to Delete Weight Entry",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}






