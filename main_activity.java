package com.example.rajeshsen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    EditText mail,pas;
    Button btn;

    TextView SignPage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        mail = (EditText) findViewById(R.id.mailET);
        pas = (EditText)  findViewById(R.id.pasET);
        btn = (Button) findViewById(R.id.loginBT);
        SignPage = (TextView) findViewById(R.id.SignTrBtn) ;


        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = mail.getText()+"";
                String pass = pas.getText()+"";

                if(email.isEmpty()) {
                    mail.setError("Please enter the email");
                }
                if(pass.isEmpty()) {
                    pas.setError("Please enter the Password");
                }


                if(email.equals("xyz@gmail.com") && pass.equals("1234")){
                    Intent intent = new Intent(MainActivity.this,Calculator.class);
                    startActivity(intent);

                }
                else {
                    Toast.makeText(MainActivity.this, "Data not matched", Toast.LENGTH_SHORT).show();
                }

                Toast.makeText(MainActivity.this,email, Toast.LENGTH_SHORT).show();
            }
        });

        SignPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SignUp.class));
            }
        });


    }
}