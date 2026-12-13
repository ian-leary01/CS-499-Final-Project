package com.example.cs360project;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.telephony.SmsManager;



public class AddWeightActivity extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_weight);

        //Initialize Database Helper
        db = new DatabaseHelper(this);

        //Connect variables to UI elements
        EditText dateInput = findViewById(R.id.dateInput);
        EditText actualWeightInput = findViewById(R.id.actualWeightInput);
        EditText goalWeightInput = findViewById(R.id.goalWeightInput);
        Button saveWeightButton = findViewById(R.id.saveWeightButton);

        //Get username from intent
        String username = getIntent().getStringExtra("username");


        //Save Weight Button
        saveWeightButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Get input values
                String date = dateInput.getText().toString().trim();
                String actualWeight = actualWeightInput.getText().toString().trim();
                String goalWeight = goalWeightInput.getText().toString().trim();

                //Check if fields are empty
                if (date.isEmpty() || actualWeight.isEmpty() || goalWeight.isEmpty()) {
                    Toast.makeText(AddWeightActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                //Add weight entry to database
                boolean inserted = db.addWeight(
                        username,
                        date,
                        Double.parseDouble(actualWeight),
                        Double.parseDouble(goalWeight));

                //Convert Weight to Double
                double actualWeightDouble = Double.parseDouble(actualWeight);
                double goalWeightDouble = Double.parseDouble(goalWeight);

                //Check if actual weight is equal to goal weight
                if (actualWeightDouble == goalWeightDouble) {
                    String phoneNumber = db.getPhoneNumber(username);
                    if (phoneNumber != null && !phoneNumber.isEmpty()) {
                        sendGoalReachedSMS(phoneNumber,username, date, actualWeight, goalWeight);
                    }
                }

                //Display toast message
                if (inserted) {
                    Toast.makeText(AddWeightActivity.this, "Weight Entry Added", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddWeightActivity.this, "Failed to Add Weight Entry", Toast.LENGTH_SHORT).show();
                }
            }

        });
    }
    //Send Goal Reached SMS
    private void sendGoalReachedSMS(String phoneNumber, String username, String date, String actualWeight, String goalWeight) {
        String message = "Congratulations " + username + "! You have reached your goal weight of " + goalWeight + " lbs!";

        SmsManager smsManager = SmsManager.getDefault();
        smsManager.sendTextMessage(phoneNumber, null, message, null, null);
    }
}
