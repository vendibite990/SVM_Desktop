package com.example.MD;

import android.content.Intent;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PasscodeActivity extends AppCompatActivity {

    private final String correctPasscode = "1234";
    private StringBuilder enteredPasscode = new StringBuilder();
    private View[] dots;
    private TextView titleText;
    private int maxAttempts = 5;
    private int attempts = 0;
    private long lockoutEndTime = 0;
    private static final long LOCKOUT_DURATION = 15000; // 15 sec

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passcode);

        dots = new View[]{
                findViewById(R.id.dot1),
                findViewById(R.id.dot2),
                findViewById(R.id.dot3),
                findViewById(R.id.dot4)
        };

        titleText = findViewById(R.id.titleText); // Make sure the ID matches XML

        GridLayout keypad = findViewById(R.id.keypad);
        for (int i = 0; i < keypad.getChildCount(); i++) {
            View key = keypad.getChildAt(i);
            if (key instanceof Button) {
                ((Button) key).setOnClickListener(v -> handleKeyPress(((Button) v).getText().toString()));
            }
        }
    }

    private void handleKeyPress(String key) {
        if (System.currentTimeMillis() < lockoutEndTime) {
            Toast.makeText(this, "Locked! Try later.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (key.equals("←")) {
            if (enteredPasscode.length() > 0) {
                enteredPasscode.deleteCharAt(enteredPasscode.length() - 1);
                updateDots();
            }
        } else if (key.equals("✓")) {
            checkPasscode();
        } else {
            if (enteredPasscode.length() < 4) {
                enteredPasscode.append(key);
                updateDots();
                if (enteredPasscode.length() == 4) {
                    checkPasscode();
                }
            }
        }
    }

    private void updateDots() {
        for (int i = 0; i < dots.length; i++) {
            if (i < enteredPasscode.length()) {
                dots[i].setBackgroundResource(R.drawable.dot_filled);
            } else {
                dots[i].setBackgroundResource(R.drawable.dot_empty);
            }
        }
    }

    private void checkPasscode() {
        if (enteredPasscode.toString().equals(correctPasscode)) {
            attempts = 0;
            titleText.setText("Password Correct");
            titleText.setTextColor(getResources().getColor(android.R.color.holo_green_light));
            disableKeypad();
            Toast.makeText(this, "Access Granted", Toast.LENGTH_SHORT).show();

            titleText.postDelayed(() -> {
                startActivity(new Intent(this, Admin.class));
                finish();
            }, 1000); // 1-second delay so user can see the message

        } else {
            attempts++;
            titleText.setText("Incorrect Password");
            titleText.setTextColor(getResources().getColor(android.R.color.holo_red_light));
            disableKeypad();

            Toast.makeText(this, "Wrong Passcode! Attempts left: " + (maxAttempts - attempts), Toast.LENGTH_SHORT).show();
            enteredPasscode.setLength(0);
            updateDots();

            if (attempts >= maxAttempts) {
                lockoutEndTime = System.currentTimeMillis() + LOCKOUT_DURATION;
                attempts = 0;
                Toast.makeText(this, "Too many attempts! Locked for 15 seconds", Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                // Enable keypad again after 1 second for wrong password
                titleText.postDelayed(this::enableKeypad, 1000);
            }
        }
    }

    private void disableKeypad() {
        GridLayout keypad = findViewById(R.id.keypad);
        for (int i = 0; i < keypad.getChildCount(); i++) {
            keypad.getChildAt(i).setEnabled(false);
        }
    }

    private void enableKeypad() {
        titleText.setText("Enter Passcode");
        titleText.setTextColor(getResources().getColor(android.R.color.white));

        GridLayout keypad = findViewById(R.id.keypad);
        for (int i = 0; i < keypad.getChildCount(); i++) {
            keypad.getChildAt(i).setEnabled(true);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
