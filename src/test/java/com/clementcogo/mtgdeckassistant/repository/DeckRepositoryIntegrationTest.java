package com.clementcogo.mtgdeckassistant.repository;

import com.clementcogo.mtgdeckassistant.config.TestConfig;
import com.clementcogo.mtgdeckassistant.entities.Deck;
import com.clementcogo.mtgdeckassistant.entities.DeckSlot;
import com.clementcogo.mtgdeckassistant.enumeration.Format;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
@Import(TestConfig.class)
class DeckRepositoryIntegrationTest {

    @Autowired
    private DeckRepository deckRepository;

    @Autowired
    private DeckSlotRepository deckSlotRepository;


    @Test
    void save_shouldPersistDeckWithGeneratedFields() {
        // ARRANGE
        Deck deck = new Deck("Test", Format.COMMANDER);
        Instant before = Instant.now();
        // ACT
        deckRepository.save(deck);
        Instant after = Instant.now();
        // ASSERT
        assertThat(deck.getId()).isNotNull();
        assertThat(deck.getName()).isEqualTo("Test");
        assertThat(deck.getFormat()).isEqualTo(Format.COMMANDER);
        assertThat(deck.getUpdatedAt()).isBetween(before,after);
        assertThat(deck.getCreatedAt()).isBetween(before,after);
        assertThat(deck.getCommander()).isNull();
        assertThat(deck.getSlots()).isEmpty();
    }

    @Test
    void save_shouldPersistDeckSlotsWithCascade() {
        // ARRANGE
        Deck deck = new Deck("Test", Format.COMMANDER);
        DeckSlot deckSlot = new DeckSlot("Test1",1);
        DeckSlot deckSlotSwamp = new DeckSlot("Swamp",15);
        deck.addSlot(deckSlot);
        deck.addSlot(deckSlotSwamp);
        // ACT
        deckRepository.save(deck);
        deckRepository.flush();
        Optional<Deck> deckUpdated = deckRepository.findById(deck.getId());
        assertThat(deckUpdated).isPresent();
        deck = deckUpdated.get();
        // ASSERT
        assertThat(deckSlot.getId()).isNotNull();
        assertThat(deckSlotSwamp.getId()).isNotNull();
        assertThat(deck.getCommander()).isNull();
        assertThat(deck.getSlots()).hasSize(2);
        assertThat(deck.getSlots().get(0).getCardName()).isEqualTo(deckSlot.getCardName());
        assertThat(deck.getSlots().get(0).getQty()).isEqualTo(deckSlot.getQty());
        assertThat(deck.getSlots().get(1).getCardName()).isEqualTo(deckSlotSwamp.getCardName());
        assertThat(deck.getSlots().get(1).getQty()).isEqualTo(deckSlotSwamp.getQty());
    }

    @Test
    void delete_shouldRemoveDeckAndAssociatedSlots() {
        // ARRANGE
        Deck deck = new Deck("Test", Format.COMMANDER);
        DeckSlot deckSlot = new DeckSlot("Test1",1);
        DeckSlot deckSlotSwamp = new DeckSlot("Swamp",15);
        deck.addSlot(deckSlot);
        deck.addSlot(deckSlotSwamp);
        deckRepository.save(deck);
        Long deckId = deck.getId();
        Long deckSlotId = deckSlot.getId();
        Long deckSlotSwampId = deckSlotSwamp.getId();
        // ACT
        deckRepository.flush();
        deckRepository.delete(deck);
        // ASSERT
        assertThat(deckRepository.findById(deckId)).isEmpty();
        assertThat(deckSlotRepository.findById(deckSlotId)).isEmpty();
        assertThat(deckSlotRepository.findById(deckSlotSwampId)).isEmpty();
    }

}
