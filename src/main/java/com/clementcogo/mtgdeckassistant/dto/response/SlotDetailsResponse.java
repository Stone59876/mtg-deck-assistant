package com.clementcogo.mtgdeckassistant.dto.response;

public class SlotDetailsResponse {
    Long id;
    String cardName;
    int qty;
    String type;

    public SlotDetailsResponse(Long id, String cardName, int qty) {
        this.id = id;
        this.cardName = cardName;
        this.qty = qty;
    }

    public SlotDetailsResponse(Long id, String cardName, int qty,String type) {
        this.id = id;
        this.cardName = cardName;
        this.qty = qty;
        this.type = type;
    }

    public SlotDetailsResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
