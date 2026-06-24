package com.example.elias_first_draft;

import android.content.Context;

import org.json.JSONArray;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class CardsJsonHelper {

    // בSET אין כפילויות
    // יעילןת של O(1)

    private static final Random random = new Random();
    // Set = HashSet
    private static final Set<Integer> usedIndexes = new HashSet<>();

    // משייך את המחלקה לאקטיבי מסויים - חובה בשביל להשתמש באסטס
    public static JSONArray loadCardsArray(Context context) throws Exception {

        // InputStream = reading from file (as bytes)
        InputStream file = context.getAssets().open("cards.json");
        byte[] bytes = new byte[file.available()];
        file.read(bytes);
        file.close();

        // המרה של בתים למחרוזת
        String json = new String(bytes, StandardCharsets.UTF_8);
        return new JSONArray(json);
    }

    public static int getRandomUnusedCardIndex(Context context, JSONArray cardsArray) throws Exception {

       // JSONArray cardsArray = loadCardsArray(context);

        if (usedIndexes.size() == cardsArray.length()) {
            resetUsedIndexes();
        }

        int index;
        do {
            index = random.nextInt(cardsArray.length());
        } while (usedIndexes.contains(index));

        usedIndexes.add(index);
        return index;
    }

    public static void resetUsedIndexes() {
        usedIndexes.clear();
    }

    public static List<String> getCardStringsAtIndex(Context context, int index, JSONArray cardsArray) throws Exception {
        //JSONArray cardsArray = loadCardsArray(context);

        JSONArray cardArray = cardsArray.getJSONArray(index);
        List<String> wordsList = new ArrayList<>();

        for (int i = 0; i < cardArray.length(); i++) {
            wordsList.add(cardArray.getString(i));
        }

        return wordsList;
    }
}
