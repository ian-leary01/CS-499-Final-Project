package com.example.cs360project;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.content.Intent;


import java.util.List;
public class DataActivity extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data);
        //Get username from intent

        String username = getIntent().getStringExtra("username");

        //Initialize Database Helper
        db = new DatabaseHelper(this);

        //Load Weight Data
        loadWeightData(username);

        //Add Weight Button
        Button addWeightButton = findViewById(R.id.addWeightButton);
        addWeightButton.setOnClickListener(v-> {
            Intent intent = new Intent(DataActivity.this, AddWeightActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });

        //SMS Button
        Button smsButton = findViewById(R.id.smsButton);
        smsButton.setOnClickListener(v-> {
            Intent intent = new Intent(DataActivity.this, SMSActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        //Refresh weight data when activity is resumed
        super.onResume();
        String username = getIntent().getStringExtra("username");
        loadWeightData(username);
    }

    private void loadWeightData(String username) {
        //Retrieve weight data from database

        List<WeightEntry> weightEntries = db.getAllWeightEntries(username);

        LinearLayout container = findViewById(R.id.weightContainer);
        LayoutInflater inflater = LayoutInflater.from(this);

        container.removeAllViews();

        for (WeightEntry entry : weightEntries) {
            //Create a row for each weight entry

            View row = inflater.inflate(R.layout.weight_row, container, false);

            TextView date = row.findViewById(R.id.rowDate);
            TextView weight = row.findViewById(R.id.rowWeight);
            TextView goalWeight = row.findViewById(R.id.rowGoalWeight);

            date.setText(entry.getDate());
            weight.setText(String.valueOf(entry.getActualWeight()));
            goalWeight.setText(String.valueOf(entry.getGoalWeight()));

            //Edit Button
            ImageButton editButton = row.findViewById(R.id.rowEdit);
            editButton.setOnClickListener(v -> {
                        Intent intent = new Intent(DataActivity.this, EditWeightActivity.class);
                        intent.putExtra("id", entry.getId());
                        intent.putExtra("username", username);
                        startActivity(intent);
                    });

            container.addView(row);
        }
    }
}
