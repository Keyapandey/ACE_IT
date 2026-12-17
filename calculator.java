package com.example.keyapandey;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Calculator extends AppCompatActivity {
    EditText number1ET,number2ET;
    Button calculateBT;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calculator);

        number1ET = (EditText) findViewById(R.id.number1ET);
        number2ET = (EditText) findViewById(R.id.number2ET);
        calculateBT = (Button) findViewById(R.id.calculateBT);

        calculateBT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String num1 = number1ET.getText()+"";
                String num2 = number2ET.getText()+"";

                if(num1.isEmpty() || num2.isEmpty()){
                    Toast.makeText(Calculator.this, "Enter both the numbers", Toast.LENGTH_SHORT).show();
                }
                int n1 = Integer.parseInt(num1);
                int n2 = Integer.parseInt(num2);
                int sum = n1 + n2;
                Toast.makeText(Calculator.this, "Result: " + sum, Toast.LENGTH_SHORT).show();
            }
        });


    }

}