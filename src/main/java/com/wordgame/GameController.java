package com.wordgame;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.json.JSONArray;
import java.util.*;

@RestController
@RequestMapping("/api")
public class GameController {

    @GetMapping("/puzzle")
    public Map<String, String> getNewPuzzle() {
        RestTemplate restTemplate = new RestTemplate();
        Map<String, String> response = new HashMap<>();

        try {
            // 1. Get a random word from the internet
            String wordUrl = "https://random-word-api.herokuapp.com/word?number=1";
            String wordResponse = restTemplate.getForObject(wordUrl, String.class);
            String randomWord = new JSONArray(wordResponse).getString(0);

            // 2. Get the meaning from the dictionary
            String dictUrl = "https://api.dictionaryapi.dev/api/v2/entries/en/" + randomWord;
            String dictResponse = restTemplate.getForObject(dictUrl, String.class);
            String meaning = new JSONArray(dictResponse).getJSONObject(0)
                    .getJSONArray("meanings").getJSONObject(0)
                    .getJSONArray("definitions").getJSONObject(0)
                    .getString("definition");

            // 3. Algorithm: Hide letters
            StringBuilder masked = new StringBuilder();
            for (int i = 0; i < randomWord.length(); i++) {
                masked.append((i == 0 || i % 3 == 0) ? randomWord.charAt(i) : "_");
            }

            // These labels MUST stay exactly like this to work with your HTML
            response.put("display", masked.toString());
            response.put("answer", randomWord);
            response.put("definition", meaning);

        } catch (Exception e) {
            // If something goes wrong (internet blip), try one more time
            return getNewPuzzle();
        }

        return response;
    }
}