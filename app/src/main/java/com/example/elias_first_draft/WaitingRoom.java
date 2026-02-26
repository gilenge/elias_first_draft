package com.example.elias_first_draft;

import static android.widget.Toast.LENGTH_SHORT;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

public class WaitingRoom extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_waiting_room);

        String gameCode = getIntent().getStringExtra("gameCode");
        listenForChanges(gameCode);

    }

    public void listenForChanges(String docRef) {
        FirebaseFirestore fb = FirebaseFirestore.getInstance();
        fb.collection("Games").document(docRef).addSnapshotListener(new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot value, @Nullable FirebaseFirestoreException error) {
                Log.d("TAG", "onEvent: CHANGE");
                if(value.exists())
                {

                    GameRoom gr = value.toObject(GameRoom.class);
                    Toast.makeText(WaitingRoom.this, ""+ gr.getPlayersNames().size(),LENGTH_SHORT).show();


                    ListView listViewPlayers = findViewById(R.id.listViewPlayers);

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            WaitingRoom.this,
                            android.R.layout.simple_list_item_1,
                            gr.getPlayersNames()
                    );

                    listViewPlayers.setAdapter(adapter);

                }

            }
        });
    }
}