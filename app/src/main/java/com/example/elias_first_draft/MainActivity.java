package com.example.elias_first_draft;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity implements View.OnClickListener{

    FirebaseFirestore fb = FirebaseFirestore.getInstance();
    private String gameCode = "";
    Button btnEnterGame;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Button btnCreate = findViewById(R.id.btnCreate);
        Button btnJoin = findViewById(R.id.btnJoin);
        btnEnterGame = findViewById(R.id.btnEnterGame);
        Button btnNext = findViewById(R.id.btnNext);

        btnCreate.setOnClickListener(this);
        btnJoin.setOnClickListener(this);
        btnEnterGame.setOnClickListener(this);
        btnNext.setOnClickListener(this);

    }
    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnCreate){

            FirebaseAuth auth = FirebaseAuth.getInstance();
            FirebaseUser user = auth.getCurrentUser();

            setGameRoomWithUserData();

        }
        // next clicked by host / creator
        else if(v.getId() == R.id.btnNext){
            NextActivity(true);
        }
        else if (v.getId() == R.id.btnJoin){
            EditText etGameCode = findViewById(R.id.etGameCode);
            // clicked by playery
            etGameCode.setVisibility(View.VISIBLE);
            btnEnterGame.setVisibility(View.VISIBLE);
        }
        else if(v.getId() == R.id.btnEnterGame){
            EditText etGameCode = findViewById(R.id.etGameCode);
             gameCode = etGameCode.getText().toString();
            // reference for the game room created!
            DocumentReference gameRef = fb.collection("Games").document(gameCode);
            Auth auth = new Auth();
            gameRef.update("playersUids", FieldValue.arrayUnion(auth.getUID())).addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if (task.isSuccessful()) {

                        gameRef.update("playersNames", FieldValue.arrayUnion(auth.getUserName())).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                NextActivity(false);
                                ;
                            }
                        });
                    }
                    else
                        Log.d("TAG", "onComplete: " + task.getException().getMessage());


                }
            });

        }
    }

    private void setGameRoomWithUserData() {
        // GET A SPECIAL REFERENCE - UNIQUE FOR THIS GAME


        // create game room object,
        // add host details
        // upload to firebase!
        Auth auth = new Auth();

        // create new game room, add the host username and uid to the arrays
        GameRoom gr = new GameRoom(auth.getUID(), auth.getUserName());
        fb.collection("Games").add(gr).addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
            @Override
            public void onComplete(@NonNull Task<DocumentReference> task) {
                if(task.isSuccessful()) {
                    gameCode = task.getResult().getId();
                    TextView tvCode = findViewById(R.id.tvCode);
                    Button btnCopy = findViewById(R.id.btnCopy);
                    Button btnNext = findViewById(R.id.btnNext);

                    tvCode.setText(gameCode);

                    btnNext.setVisibility(View.VISIBLE);
                    tvCode.setVisibility(View.VISIBLE);
                    btnCopy.setVisibility(View.VISIBLE);
                    // copy btn
                    ClipboardManager clipboard =
                            (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("Game Code", gameCode);
                    clipboard.setPrimaryClip(clip);

                }

            }
        });

    }

    public void NextActivity(boolean isHost){
        Intent intent = new Intent(MainActivity.this, WaitingRoom.class);
        intent.putExtra("gameCode", gameCode);
        intent.putExtra("isHost", isHost);



        startActivity(intent);
    }
}