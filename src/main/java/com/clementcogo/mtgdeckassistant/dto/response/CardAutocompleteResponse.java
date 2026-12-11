package com.clementcogo.mtgdeckassistant.dto.response;

import java.util.List;

public class CardAutocompleteResponse {
    private int totalCards;
    private List<String> results;

    public CardAutocompleteResponse(int totalCards, List<String> results) {
        this.totalCards = totalCards;
        this.results = results;
    }

    public int getTotalCards() {
        return totalCards;
    }

    public void setTotalCards(int totalCards) {
        this.totalCards = totalCards;
    }

    public List<String> getResults() {
        return results;
    }

    public void setResults(List<String> results) {
        this.results = results;
    }
}
