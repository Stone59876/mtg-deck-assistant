package com.clementcogo.mtgdeckassistant.dto.response;

import java.util.List;

public class AllDecksResponse {
    List<DeckResponse> decks;

    public AllDecksResponse(List<DeckResponse> decks) {
        this.decks = decks;
    }

    public List<DeckResponse> getDecks() {
        return decks;
    }

    public void setDecks(List<DeckResponse> decks) {
        this.decks = decks;
    }
}
