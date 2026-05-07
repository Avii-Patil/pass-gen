package com.example.passwordgenerator;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.security.SecureRandom;
import java.io.FileOutputStream;

import java.io.File;

public class MainActivity extends AppCompatActivity {

    EditText passwordField;
    SeekBar lengthSeekBar;
    TextView lengthText, strengthText;
    CheckBox upperCase, lowerCase, numbers, specialChars;
    Button generateBtn, copyBtn, saveBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        passwordField = findViewById(R.id.passwordField);
        lengthSeekBar = findViewById(R.id.lengthSeekBar);
        lengthText = findViewById(R.id.lengthText);
        strengthText = findViewById(R.id.strengthText);
        upperCase = findViewById(R.id.upperCase);
        lowerCase = findViewById(R.id.lowerCase);
        numbers = findViewById(R.id.numbers);
        specialChars = findViewById(R.id.specialChars);
        generateBtn = findViewById(R.id.generateBtn);
        copyBtn = findViewById(R.id.copyBtn);
        saveBtn = findViewById(R.id.saveBtn);

        lengthSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (progress < 4) {
                    progress = 4;
                    lengthSeekBar.setProgress(4);
                }
                lengthText.setText("Length: " + progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        generateBtn.setOnClickListener(v -> generatePassword());
        copyBtn.setOnClickListener(v -> copyPassword());

        saveBtn.setOnClickListener(v -> {
            String pass = passwordField.getText().toString();

            //copying without generating
            if(pass.isEmpty()){
                Toast.makeText(this,"Generate password first",Toast.LENGTH_SHORT).show();
                return;
            }

            savePasswordToFile(pass);
        });
    }

    //main logic start....
    private void generatePassword() {

        //logic for atleast oen option selected
        if (!upperCase.isChecked() && !lowerCase.isChecked()
                && !numbers.isChecked() && !specialChars.isChecked()) {
            Toast.makeText(this, "Select at least one option", Toast.LENGTH_SHORT).show();
            return;
        }

        int length = lengthSeekBar.getProgress();
        String characters = "";


        //character set selection
        if (upperCase.isChecked())
            characters += "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        if (lowerCase.isChecked())
            characters += "abcdefghijklmnopqrstuvwxyz";
        if (numbers.isChecked())
            characters += "0123456789";
        if (specialChars.isChecked())
            characters += "@#$%&*!?";

        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            password.append(characters.charAt(index));
        }

        passwordField.setText(password.toString());
        checkStrength(password.toString());
    }

    private void copyPassword() {
        String pass = passwordField.getText().toString();

        if (pass.isEmpty()) {
            Toast.makeText(this, "Generate password first", Toast.LENGTH_SHORT).show();
            return;
        }

        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        ClipData clip = ClipData.newPlainText("Password", pass);
        clipboard.setPrimaryClip(clip);

        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void savePasswordToFile(String password) {

        //try catch for exception handling
        try {

            File file = new File(getExternalFilesDir(null), "passwords.txt");

            FileOutputStream fos = new FileOutputStream(file, true);

            fos.write((password + "\n");

            fos.close();

            Toast.makeText(this,"Password saved in storage",Toast.LENGTH_SHORT).show();

        } catch (Exception e) {

            Toast.makeText(this,"Error saving password",Toast.LENGTH_SHORT).show();
        }
    }

    private void checkStrength(String password) {

        if (password.length() < 6) {
            strengthText.setText("Strength: Weak");
            strengthText.setTextColor(Color.RED);
        }
        else if (password.length() < 10) {
            strengthText.setText("Strength: Medium");
            strengthText.setTextColor(Color.rgb(255,140,0));
        }
        else {
            strengthText.setText("Strength: Strong");
            strengthText.setTextColor(Color.GREEN);
        }
    }
}