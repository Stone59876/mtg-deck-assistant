package com.clementcogo.mtgdeckassistant.integration.scryfall.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class ScryfallAutocompleteRaw {
    @JsonProperty("total_values")
    private int totalValues;
    @JsonProperty("data")
    private List<String> result;

    public int getTotalValues() {
        return totalValues;
    }

    public void setTotalValues(int totalValues) {
        this.totalValues = totalValues;
    }

    public List<String> getResult() {
        return result;
    }

    public void setResult(List<String> result) {
        this.result = result;
    }
}
