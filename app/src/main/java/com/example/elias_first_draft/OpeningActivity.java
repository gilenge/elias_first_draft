package com.example.elias_first_draft;

import static java.lang.String.valueOf;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

public class OpeningActivity extends AppCompatActivity {

    private ActivityResultLauncher<String> pickImageLauncher;
    private ImageView ivProfile;
    private Uri selectedImageUri;


    private Auth authClass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_opening);

        authClass =  new Auth();

   //     authClass.signOut();

        ivProfile = findViewById(R.id.ivProfile);
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        ivProfile.setImageURI(uri);
                    }
                }
        );

        if (authClass.hasUserAuthenticated())
        {
            startTheApp();
        }
    }

    public void signUp(View view) {
        EditText etEmail = findViewById(R.id.etEmail);
        String email = valueOf(etEmail.getText().toString());
        EditText etPassword = findViewById(R.id.etPassword);
        String password = valueOf(etPassword.getText().toString());
        EditText etName = findViewById(R.id.etName);
        String name = valueOf(etName.getText().toString());


        // this means user is first time in the app and registers
        // we need to get the instance of the Authectication class of firebase in order
        // to register
        authClass.authenticateUser(email, password,name, new Auth.onAuthListener() {
            @Override
            public void onAuthComplete(boolean success) {
                // here we come back from the authentication!!
                if (success) // we have a coffee!
                {
                    // add the nickname

                    addUserToFirestore();

                }
            }


        });
    }
    private void addUserToFirestore() {

        authClass = new Auth();

        FirebaseFirestore fb = FirebaseFirestore.getInstance();

        EditText etName = findViewById(R.id.etName);
        ImageView ivProfile = findViewById(R.id.ivProfile);
        String name = valueOf(etName.getText().toString());

        //User u = new User(name, url);
        User u = new User(name);

        fb.collection("Users").document(authClass.getUID()).set(u).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    startTheApp();
                }
                else
                    Log.d("AUTH FAIL", "onComplete: " + task.getException().getMessage());
            }
        });
    }

    private void startTheApp() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    public void choosePic(View view){
        pickImageLauncher.launch("image/*");
    }}