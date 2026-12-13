package com.example.cs360project;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;


public class SMSActivity extends AppCompatActivity {
    private static final int SMS_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms);
        //Get username from intent

        String username = getIntent().getStringExtra("username");
        //Initialize Database Helper
        DatabaseHelper db = new DatabaseHelper(this);

        //Connect variables to UI elements
        EditText phoneNumberInput = findViewById(R.id.phoneNumberInput);
        Button savePhoneButton = findViewById(R.id.savePhoneButton);

        //Save Phone Number Button
        savePhoneButton.setOnClickListener(v -> {
                    //Get input values
                    String phoneNumber = phoneNumberInput.getText().toString().trim();

                    if (!phoneNumber.isEmpty()) {
                        //Save phone number to database
                        db.savePhoneNumber(username, phoneNumber);
                        Toast.makeText(SMSActivity.this, "Phone number saved", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SMSActivity.this, "Please enter a phone number", Toast.LENGTH_SHORT).show();
                    }
                });

        //SMS Permissions
        TextView permissionStatus = findViewById(R.id.permissionStatus);
        Button requestPermissionButton = findViewById(R.id.requestPermissionButton);

        //Check and update permission status
        updatePermissionStatus(permissionStatus);

        //Request SMS Permission
        requestPermissionButton.setOnClickListener(v -> {
            //Check if SMS permission is granted
            ActivityCompat.requestPermissions(SMSActivity.this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_CODE
            );
        });

        //Back Button
        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> {
            finish();
        });
    }

    private void updatePermissionStatus(TextView permissionStatus) {
        //Check if SMS permission is granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED) {
            permissionStatus.setText("SMS Permission: Granted");
        } else {
            permissionStatus.setText("SMS Permission: Denied");
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        //Update permission status

        TextView permissionStatus = findViewById(R.id.permissionStatus);

        if (requestCode == SMS_PERMISSION_CODE) {
            //Check if SMS permission is granted
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                permissionStatus.setText("SMS Permission: Granted");
                Toast.makeText(this, "SMS permission granted", Toast.LENGTH_SHORT).show();
                } else {
                permissionStatus.setText("SMS Permission: Denied");
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show();
            }
        }

    }
}
