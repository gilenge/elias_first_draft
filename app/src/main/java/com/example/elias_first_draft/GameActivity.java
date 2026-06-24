package com.example.elias_first_draft;

import static android.app.ProgressDialog.show;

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
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import org.json.*;

public class GameActivity extends AppCompatActivity {
    boolean roundStatus = false; // if its my turn + of were in a round
    boolean timerStatus = false;
    int points = 0;
    GameRoom gr = null;
    JSONArray jsonCardsArray;
    int curGroupIndex = 0;
    private ArrayList<Group> groups = new ArrayList<>();
    String gameCode;
    BoardAdapter boardAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        gameCode = getIntent().getStringExtra("gameCode");

        try {
            jsonCardsArray = CardsJsonHelper.loadCardsArray(this);
        } catch (Exception e){

        }

        RecyclerView boardRecyclerView = findViewById(R.id.boardRecyclerView);
        int boardSize = 71;

        boardAdapter = new BoardAdapter(boardSize);
        boardRecyclerView.setAdapter(boardAdapter);

        int numColumns = 8;
        boardRecyclerView.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, numColumns));

        insertWordsToCard();
        listenForChanges();
    }

    private void listenForChanges() {
        FirebaseFirestore fb = FirebaseFirestore.getInstance();
        fb.collection("Games").document(gameCode).addSnapshotListener(new EventListener<DocumentSnapshot>()  {
            @Override
            public void onEvent(@Nullable DocumentSnapshot value, @Nullable FirebaseFirestoreException error) {
                Log.d("TAG", "onEvent: CHANGE");
                if(value.exists())
                {
                    gr = value.toObject(GameRoom.class);
                    // get the groups
                    fb.collection("Games").document(gameCode).collection("groups").get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                            groups.clear();
                            int finishedGroups = 0;
                            // we get here an array of documents since this is a subcollection
                            for(int i = 0; i < queryDocumentSnapshots.getDocuments().size(); i++)
                            {
                                // casting object to group
                                Group group = queryDocumentSnapshots.getDocuments().get(i).toObject(Group.class);
                                groups.add(group);

                                if (groups.get(i).getIndex() >= 71){
                                    finishedGroups++;
                                }
                            }
                            //now we have the game room and we have the groups

                            if (groups.size() - finishedGroups == 1){
                                NextActivity();
                            }
                            else {
                                boardAdapter.updateGroups(groups);
                                skipFinishedGroups();
                                //startTheGame();
                            }
                        }
                    });
                }

            }
        });

    }

    private void skipFinishedGroups() {

        int counter = 0;

        while (groups.get(gr.getCurGroup()).getIndex() >= 71 && counter < groups.size()) {

            setCurPlayer();
            gr.setCurGroup(curGroupIndex);
            counter++;
        }

        if (counter > 0 && counter < groups.size()) {
            FirebaseFirestore fb = FirebaseFirestore.getInstance();
            fb.collection("Games").document(gameCode).set(gr);

        } else {
            startTheGame();
        }
    }

    private void startTheGame() {

        View boardRecyclerView = findViewById(R.id.boardRecyclerView);
        View listViewWords = findViewById(R.id.listViewWords);

        if(iAmCurrentPlayer() && !roundStatus && !timerStatus)
        {
            roundStatus = true;
            boardRecyclerView.setVisibility(View.GONE);
            listViewWords.setVisibility(View.VISIBLE);

            Toast.makeText(this, "Your turn!", Toast.LENGTH_SHORT).show();
            startRound();

        } else if (!iAmCurrentPlayer()) {
            roundStatus = false;
            boardRecyclerView.setVisibility(View.VISIBLE);
            listViewWords.setVisibility(View.GONE);
        }
    }

    private boolean iAmCurrentPlayer() {
        Auth auth = new Auth();
        String uid = auth.getUID();

        // game room - current group, current player idf- whose turn it is (udi)
        curGroupIndex = gr.getCurGroup();
        // get the group that plays now
        Group curGroup = groups.get(curGroupIndex);
        // get the uid of the player that plays now within the group
        String curPlayerUid = curGroup.getPlayersId().get(curGroup.getCurPlayer());

        if(curPlayerUid.equals(uid)) {
            Toast.makeText(this, "im cur player", Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }

    public void setCurPlayer(){
        // the group that exacly finished her turn
        Group curGroup = groups.get(curGroupIndex);

        // update cur player
        curGroup.setCurPlayer(curGroup.getCurPlayer()+1);
        if (curGroup.getCurPlayer() >= curGroup.getPlayersId().size())
        {
            curGroup.setCurPlayer(0);
        }

        curGroupIndex++;
        if (curGroupIndex >= groups.size())
        {
            curGroupIndex = 0;
        }
    }

    public void startRound() {
        points = 0;
        //roundStatus = true;
        timerStatus = true;

        setDeck();
        insertWordsToCard();
        timer();
    }

    public void timer() {
        TextView tvTimer = findViewById(R.id.tvTimer);

        // show 60 second timer
        new CountDownTimer(60000, 1000) {
            int counter = 60;

            public void onTick(long millisUntilFinished) {
                //long seconds = millisUntilFinished / 1000;
                tvTimer.setText("00:" + String.valueOf(counter));
                counter--;
            }

            public void onFinish() {
                tvTimer.setText("Time is Up");
                timerStatus = false;
            }
        }.start();
    }

    public void setDeck() {
        Button btnSuccess = findViewById(R.id.btnSuccess);
        Button btnFailure = findViewById(R.id.btnFailure);
        ListView listViewWords = findViewById(R.id.listViewWords);

        btnSuccess.setVisibility(View.VISIBLE);
        btnFailure.setVisibility(View.VISIBLE);
        listViewWords.setVisibility(View.VISIBLE);

        View.OnClickListener listener = v -> {
            int id = v.getId();

            if (id == R.id.btnSuccess) {
                points++;
            } else if (id == R.id.btnFailure) {
                points--;
            }
            if (timerStatus) {
                insertWordsToCard();
            }
            else {
                roundStatus = false;
                endRound();
            }
        };

        btnSuccess.setOnClickListener(listener);
        btnFailure.setOnClickListener(listener);
    }

    public void insertWordsToCard() {

        List<String> wordsList = new ArrayList<>();
        try {
            int index = CardsJsonHelper.getRandomUnusedCardIndex(this, jsonCardsArray);
            wordsList =  CardsJsonHelper.getCardStringsAtIndex(this,index, jsonCardsArray);
        }
        catch (Exception e)
        {
            Log.d("JSON FAILURE", "onCreate: failed to load json file");
        }

        ListView listViewPlayers = findViewById(R.id.listViewWords);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                GameActivity.this,
                android.R.layout.simple_list_item_1,
                wordsList
        );
        listViewPlayers.setAdapter(adapter);
    }

    private void endRound() {
        findViewById(R.id.btnSuccess).setVisibility(View.INVISIBLE);
        findViewById(R.id.btnFailure).setVisibility(View.INVISIBLE);
        findViewById(R.id.listViewWords).setVisibility(View.INVISIBLE);

        updateFirestore();
    }

    private void updateFirestore() {
        FirebaseFirestore fb = FirebaseFirestore.getInstance();

        Group updatedGroup = groups.get(curGroupIndex);
        updatedGroup.setIndex(updatedGroup.getIndex() + points);
        if (updatedGroup.getIndex() < 1){
            updatedGroup.setIndex(1);
        }
        fb.collection("Games").document(gameCode).collection("groups").document(updatedGroup.getId()).set(updatedGroup);

        setCurPlayer();
        gr.setCurGroup(curGroupIndex);
        fb.collection("Games").document(gameCode).set(gr);
    }

    public void NextActivity(){
        Intent intent = new Intent(GameActivity.this, EndOfTheGameActivity.class);
        intent.putExtra("gameCode", gameCode);
        startActivity(intent);
    }
}