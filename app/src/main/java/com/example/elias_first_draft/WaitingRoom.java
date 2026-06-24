package com.example.elias_first_draft;

import static android.widget.Toast.LENGTH_SHORT;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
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

import java.util.ArrayList;

public class WaitingRoom extends AppCompatActivity implements View.OnClickListener{

    private GameRoom gr = null;
    private String gameCode;
    private boolean isHost;
    ArrayList<Group> groupsArr = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_waiting_room);

        gameCode = getIntent().getStringExtra("gameCode");
        isHost = getIntent().getBooleanExtra("isHost",false);

        Button btnCreateGroups = findViewById(R.id.btnCreateGroups);
        if (isHost){
            btnCreateGroups.setVisibility(View.VISIBLE);
            btnCreateGroups.setOnClickListener(this);
        }
        listenForChanges(gameCode);
    }

    public void listenForChanges(String gameCode) {
        FirebaseFirestore fb = FirebaseFirestore.getInstance();
        fb.collection("Games").document(gameCode).addSnapshotListener(new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot value, @Nullable FirebaseFirestoreException error) {
                Log.d("TAG", "onEvent: CHANGE");
                if(value.exists())
                {
                     gr = value.toObject(GameRoom.class);
                     // check game room status
                    if(gr.getGameStatus()==AppConsts.GAME_ROOM_OPEN) {

                        Toast.makeText(WaitingRoom.this, "" + gr.getPlayersNames().size(), LENGTH_SHORT).show();

                        ListView listViewPlayers = findViewById(R.id.listViewPlayers);
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                WaitingRoom.this,
                                android.R.layout.simple_list_item_1,
                                gr.getPlayersNames()
                        );
                        listViewPlayers.setAdapter(adapter);
                    }
                    else if(gr.getGameStatus() == AppConsts.GAME_ROOM_STARTED)
                    {
                        timer();
                    }
                }
            }
        });
    }
    @Override
    public void onClick(View v) {
        divideToGroups();

        // set status
        FirebaseFirestore fb = FirebaseFirestore.getInstance();
        fb.collection("Games").document(gameCode).update("gameStatus",AppConsts.GAME_ROOM_CREATING_GAME);

        saveGroupsToFirestore();
        fb.collection("Games").document(gameCode).update("gameStatus",AppConsts.GAME_ROOM_STARTED);

    }

    // divides the players into 2 groups
    private void divideToGroups(){
        groupsArr.add(new Group());
        groupsArr.add(new Group());

        if(gr!=null)
        {
            for (int i=0;i<gr.getPlayersNames().size();i++)
            {
                if(i % 2 == 0)
                {
                    groupsArr.get(0).getPlayers().add(gr.getPlayersNames().get(i));
                    groupsArr.get(0).getPlayersId().add(gr.getPlayersUids().get(i));
                }
                else {
                    groupsArr.get(1).getPlayers().add(gr.getPlayersNames().get(i));
                    groupsArr.get(1).getPlayersId().add(gr.getPlayersUids().get(i));
                }
            }
        }
    }

    // intialize the groups
    // upload to firestore
    private void saveGroupsToFirestore() {

        FirebaseFirestore fb = FirebaseFirestore.getInstance();

        for (int i = 0; i < groupsArr.size(); i++) {
            Group group = groupsArr.get(i);
            group.setId("group" + i);
            group.setIndex(0);
            group.setCurPlayer(0);
            group.setColor(i);

            fb.collection("Games")
                    .document(gameCode)
                    .collection("groups")
                    .document(group.getId())
                    .set(group);
        }
    }

    public void timer(){
        TextView tvTimer = findViewById(R.id.tvTimer);
        FirebaseFirestore fb = FirebaseFirestore.getInstance();

        // show 5 second timer and change game room sattus to started
        new CountDownTimer(5000, 1000) {
            int counter = 0;
            public void onTick(long millisUntilFinished) {
                //long seconds = millisUntilFinished / 1000;
                tvTimer.setText(String.valueOf(5-counter));
                counter++;
            }

            public void onFinish() {
                if(counter>=4) {
                    tvTimer.setText("ok lets go");
                    NextActivity(isHost);
                }
            }
        }.start();
    }

    public void NextActivity(boolean isHost){
        Intent intent = new Intent(WaitingRoom.this, GameActivity.class);
        intent.putExtra("gameCode", gameCode);
        intent.putExtra("isHost", isHost);

        startActivity(intent);
    }
}