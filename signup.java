package com.example.keyapandey;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class SignUp extends AppCompatActivity {
    EditText name, mail, phone, pass, dob;
    Button signupBT, dobBtn;
    RadioGroup radio;
    String gender="";
    private FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        Init();

        dobBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDataPicker();
            }
        });

        radio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull RadioGroup group, int checkedId) {
                RadioButton rb = findViewById(checkedId);
                gender = rb.getText()+"";
            }
        });

        signupBT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String Name = name.getText()+"";
                String Phone = phone.getText()+"";
                String Email = mail.getText()+"";
                String Dob = dob.getText()+"";
                String Password = pass.getText()+"";

                if (Name.isEmpty()){
                    name.setError("Please Enter your Name");
                }
                if (Phone.isEmpty()){
                    phone.setError("Please enter your Phone Number");
                }
                if(Email.isEmpty()){
                    mail.setError("Enter your Email");
                }
                if(Dob.isEmpty()){
                    dob.setError("Enter the dob");
                }
                if (Password.isEmpty()){
                    pass.setError("Enter the Password");
                }
                if(gender.isEmpty()){
                    Toast.makeText(SignUp.this, "Please select the gender", Toast.LENGTH_SHORT).show();
                    return;
                }

                signup(Name,Email,Phone,Password,gender,Dob);
            }
        });
    }

    public void Init()
    {
        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        name = (EditText) findViewById(R.id.nameET);
        mail = (EditText) findViewById(R.id.mailET);
        phone = (EditText) findViewById(R.id.phoneET);
        dob = (EditText) findViewById(R.id.dobET);

        pass = (EditText) findViewById(R.id.pasET);

        signupBT = (Button) findViewById(R.id.signupBT);
        dobBtn = (Button) findViewById(R.id.age) ;

        radio = (RadioGroup) findViewById(R.id.radioRG);

    }

    private void showDataPicker(){
        Calendar calendar = Calendar.getInstance();
        Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(SignUp.this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                month = month + 1;
                String date = dayOfMonth + "/" + month + "/" + year;
                dob.setText(date);
            }
        },year,month,day);
    }



    private void signup(String name, String email, String ph, String pas, String gen, String dob){
        mAuth.createUserWithEmailAndPassword(email, pas)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Sign in success, update UI with the signed-in user's information
                            userdata(name, email, ph, pas, gen, dob);

                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w("ErrorMsg", "createUserWithEmail:failure", task.getException());

                        }
                    }
                });
    }

    private void userdata(String name, String email, String ph, String pas, String gen, String dob){
        // Create a new user with a first and last name
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("mail", email);
        user.put("ph", ph);
        user.put("pas", pas);
        user.put("gender", gen);
        user.put("dob", dob);

// Add a new document with a generated ID
        db.collection("Student")
                .document(email)
                .set(user)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {

                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                    }
                });

    }


}