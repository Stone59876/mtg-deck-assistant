package com.clementcogo.mtgdeckassistant.service.impl;

import com.clementcogo.mtgdeckassistant.dto.request.CreateDeckRequest;
import com.clementcogo.mtgdeckassistant.dto.request.UpdateCardRequest;
import com.clementcogo.mtgdeckassistant.dto.response.*;
import com.clementcogo.mtgdeckassistant.entities.Deck;
import com.clementcogo.mtgdeckassistant.entities.DeckSlot;
import com.clementcogo.mtgdeckassistant.enumeration.Format;
import com.clementcogo.mtgdeckassistant.exception.BadRequestException;
import com.clementcogo.mtgdeckassistant.exception.NotFoundException;
import com.clementcogo.mtgdeckassistant.repository.DeckRepository;
import com.clementcogo.mtgdeckassistant.repository.DeckSlotRepository;
import com.clementcogo.mtgdeckassistant.util.DecklistParseResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeckServiceImplTest {

    // Dépendances mockées : aucune vraie BDD n'est appelée
    @Mock
    private DeckRepository deckRepository;

    @Mock
    private DeckSlotRepository deckSlotRepository;

    @Captor
    ArgumentCaptor<Deck> deckCaptor;

    // Classe réellement testée
    private DeckServiceImpl deckService;

    @BeforeEach
    void setUp() {
        // Nouveau service avant chaque test avec les dépendances mockées
        deckService = new DeckServiceImpl(deckRepository, deckSlotRepository);
    }

    @Test
    void create_shouldReturnCreatedDeck() {

        // ARRANGE : préparer les données et le comportement des mocks
        CreateDeckRequest request =
                new CreateDeckRequest("Test", Format.COMMANDER);

        Deck savedDeck =
                new Deck("Test", Format.COMMANDER);

        // Peu importe l'instance de Deck sauvegardée, le repository retourne savedDeck
        when(deckRepository.save(any(Deck.class)))
                .thenReturn(savedDeck);


        // ACT : exécuter la méthode réellement testée
        DeckResponse createdDeck = deckService.create(request);


        // ASSERT : vérifier le résultat obtenu
        assertThat(createdDeck).isNotNull();
        assertThat(createdDeck.getName()).isEqualTo("Test");
        assertThat(createdDeck.getFormat()).isEqualTo(Format.COMMANDER);

        // Vérifier que le service a bien demandé une sauvegarde
        verify(deckRepository).save(deckCaptor.capture());
        Deck capturedDeck = deckCaptor.getValue();
        assertThat(capturedDeck.getName()).isEqualTo("Test");
        assertThat(capturedDeck.getFormat()).isEqualTo(Format.COMMANDER);
        assertThat(capturedDeck.getSlots()).isEmpty();
        assertThat(capturedDeck.getCommander()).isNull();
        assertThat(capturedDeck.getCardNames()).isEmpty();
    }

    @Test
    void getById_shouldReturnDeck() {

        // ARRANGE
        // données + comportement des mocks
        Long deckId = 1L;
        Deck deck = new Deck("Test", Format.COMMANDER);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));

        // ACT
        // appel de la méthode testée
        DeckResponse deckFound = deckService.getById(deckId);

        // ASSERT
        // vérifications du résultat + éventuellement verify(...)
        verify(deckRepository).findById(deckId);
        assertThat(deckFound).isNotNull();
        assertThat(deckFound.getFormat()).isEqualTo(Format.COMMANDER);
        assertThat(deckFound.getName()).isEqualTo("Test");
    }

    @Test
    void getById_shouldThrowWhenNoDeckFound() {
        // ARRANGE
        // repository retourne "rien"
        Long deckId = 1L;
        when(deckRepository.findById(deckId)).thenReturn(Optional.empty());

        // ACT + ASSERT
        // appeler le service
        // vérifié qu'une exception est levée
        NotFoundException exception = assertThrows(NotFoundException.class, () -> deckService.getById(deckId));
        assertThat(exception.getMessage()).isEqualTo("Deck not found with id " + deckId);

        // ASSERT optionnel
        // vérifié que findById a bien été appelé
        verify(deckRepository).findById(deckId);
    }

    @Test
    void deleteDeck_shouldDeleteExistingDeck() {
        // ARRANGE : préparer les données et le comportement des mocks
        Long deckId = 1L;
        Deck deck = new Deck("Test", Format.COMMANDER);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));

        // ACT
        deckService.deleteDeck(deckId);

        //ASSERT
        verify(deckRepository).findById(deckId);
        verify(deckRepository).delete(deck);

    }

    @Test
    void deleteDeck_shouldThrowWhenDeckNotFound() {
        // ARRANGE
        Long deckId = 1L;
        when(deckRepository.findById(deckId)).thenReturn(Optional.empty());
        // ACT + ASSERT
        NotFoundException exception = assertThrows(NotFoundException.class, () -> deckService.deleteDeck(deckId));
        assertThat(exception.getMessage()).isEqualTo("Deck not found with id " + deckId);

        verify(deckRepository).findById(deckId);
        verify(deckRepository,never()).delete(any());
    }

    @Test
    void setCommander_shouldThrowWhenDeckIsNotCommander() {
        // ARRANGE
        Long deckId = 1L;
        Deck deck = new Deck("Test", Format.DRAFT);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> deckService.setCommander(deckId, "Test"));
        assertThat(exception.getMessage()).isEqualTo("This is not a commander deck");

        verify(deckRepository).findById(deckId);
        verify(deckRepository,never()).save(any(Deck.class));
    }

    @Test
    void setCommander_shouldThrowWhenCardIsMissing() {
        // ARRANGE
        Long deckId = 1L;
        Deck deck = new Deck("Test", Format.COMMANDER);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> deckService.setCommander(deckId, "Test"));
        assertThat(exception.getMessage()).isEqualTo("Commander must be a single card present in the deck");

        verify(deckRepository).findById(deckId);
        verify(deckRepository,never()).save(any(Deck.class));
    }

    @Test
    void setCommander_shouldSetCommanderWhenCardExists() {
        // ARRANGE
        Long deckId = 1L;
        String cardName = "TestCommander";
        DeckSlot deckSlot = new DeckSlot(cardName, 1);
        Deck deck = new Deck("Test", Format.COMMANDER);
        deck.addSlot(deckSlot);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        // ACT
        SetCommanderResponse commanderResponse = deckService.setCommander(deckId, cardName);
        // ASSERT
        assertThat(commanderResponse.getDeckId()).isEqualTo(deckId);
        assertThat(commanderResponse.getCardName()).isEqualTo(cardName);
        assertThat(commanderResponse.isValid()).isTrue();
        assertThat(deck.getCommander()).isEqualTo(deckSlot);
        verify(deckRepository).findById(deckId);
        verify(deckRepository).save(deck);
    }

    @Test
    void updateCardFromDeck_shouldThrowWhenCardNotFound() {
        // ARRANGE
        Long deckId = 1L;
        Long slotId = 1L;
        Deck deck = new Deck("Test", Format.COMMANDER);
        UpdateCardRequest updateCardRequest = new UpdateCardRequest(1);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        // ACT + ASSERT
        NotFoundException exception = assertThrows(NotFoundException.class, () -> deckService.updateCardFromDeck(deckId, slotId, updateCardRequest));
        assertThat(exception.getMessage()).isEqualTo("Slot was not found in deck: " + deck.getName()
                + " with id: " + deckId
                + " and deckslot id: " + slotId);
        verify(deckRepository).findById(deckId);
    }

    @Test
    void updateCardFromDeck_shouldThrowWhenQuantityIsZero() {
        // ARRANGE
        Long deckId = 1L;
        Long slotId = 1L;
        Deck deck = new Deck("Test", Format.COMMANDER);
        DeckSlot deckSlot = new DeckSlot("Test",1);
        ReflectionTestUtils.setField(deckSlot, "id", slotId);
        deck.addSlot(deckSlot);
        UpdateCardRequest updateCardRequest = new UpdateCardRequest(0);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        // ACT + ASSERT
        BadRequestException exception = assertThrows(BadRequestException.class, () -> deckService.updateCardFromDeck(deckId, slotId, updateCardRequest));
        assertThat(exception.getMessage()).isEqualTo("Quantity should be above 0 but is : 0");
        verify(deckRepository).findById(deckId);
    }

    @Test
    void updateCardFromDeck_shouldUpdateQuantityWhenValid() {
        // ARRANGE
        Long deckId = 1L;
        Long slotId = 1L;
        int cardQty = 2;
        Deck deck = new Deck("Test", Format.DRAFT);
        DeckSlot deckSlot = new DeckSlot("Test", 1);
        ReflectionTestUtils.setField(deckSlot, "id", slotId);
        deck.addSlot(deckSlot);
        UpdateCardRequest updateCardRequest = new UpdateCardRequest(cardQty);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        // ACT
        SlotResponse deckSlotResponse = deckService.updateCardFromDeck(deckId, slotId, updateCardRequest);
        //ASSERT
        assertThat(deckSlot.getQty()).isEqualTo(cardQty);
        assertThat(deckSlotResponse.getCardName()).isEqualTo("Test");
        assertThat(deckSlotResponse.getId()).isEqualTo(slotId);
        assertThat(deckSlotResponse.getQty()).isEqualTo(cardQty);
        verify(deckRepository).findById(deckId);
    }

    @Test
    void updateCardFromDeck_shouldRejectMultipleNonBasicCardsInCommander() {
        // ARRANGE
        Long deckId = 1L;
        Long slotId = 1L;
        int cardQty = 2;
        Deck deck = new Deck("Test", Format.COMMANDER);
        DeckSlot deckSlot = new DeckSlot("Test", 1);
        ReflectionTestUtils.setField(deckSlot, "id", slotId);
        deck.addSlot(deckSlot);
        UpdateCardRequest updateCardRequest = new UpdateCardRequest(cardQty);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> deckService.updateCardFromDeck(deckId, slotId, updateCardRequest));
        assertThat(exception.getMessage()).isEqualTo("Commander decks can only contains single version of each non basic lands for : Test");
        assertThat(deckSlot.getQty()).isEqualTo(1);
        verify(deckRepository).findById(deckId);

    }

    @Test
    void updateCardFromDeck_shouldAllowMultipleBasicLandsInCommander() {
        // ARRANGE
        Long deckId = 1L;
        Long slotId = 1L;
        int cardQty = 2;
        Deck deck = new Deck("Test", Format.COMMANDER);
        DeckSlot deckSlot = new DeckSlot("Swamp", 1);
        ReflectionTestUtils.setField(deckSlot, "id", slotId);
        deck.addSlot(deckSlot);
        UpdateCardRequest updateCardRequest = new UpdateCardRequest(cardQty);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        // ACT
        SlotResponse deckSlotResponse = deckService.updateCardFromDeck(deckId, slotId, updateCardRequest);
        //ASSERT
        assertThat(deckSlot.getQty()).isEqualTo(cardQty);
        assertThat(deckSlotResponse.getCardName()).isEqualTo("Swamp");
        assertThat(deckSlotResponse.getId()).isEqualTo(slotId);
        assertThat(deckSlotResponse.getQty()).isEqualTo(cardQty);
        verify(deckRepository).findById(deckId);
    }

    @Test
    void parseDeckList_shouldParseValidAndInvalidLines() {
        // ARRANGE
        String deckList = """
                3 Swamp
                1 Sol Ring
                [#~#{#~55#
                            
                TESTZADZA
                /////////////
                #comment
                0 truc
                """;
        // ACT
        DecklistParseResult result = deckService.parseDeckList(deckList);
        //ASSERT
        assertThat(result.getInvalidLines()).isEqualTo(3);
        assertThat(result.getIgnoredLines()).isEqualTo(3);
        assertThat(result.getSlots()).hasSize(2);
        assertThat(result.getSlots().get(0).getCardName()).isEqualTo("Swamp");
        assertThat(result.getSlots().get(0).getQty()).isEqualTo(3);
        assertThat(result.getSlots().get(1).getCardName()).isEqualTo("Sol Ring");
        assertThat(result.getSlots().get(1).getQty()).isEqualTo(1);
    }

    @Test
    void validateDeck_shouldRejectCommanderDeckWithoutCommander() {
        // ARRANGE
        Long deckId = 1L;
        Deck deck = new Deck("Test", Format.COMMANDER);
        DeckSlot deckSlot = new DeckSlot("Swamp", 100);
        deck.addSlot(deckSlot);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        // ACT
        DeckValidationResponse response = deckService.validateDeck(deckId);
        // ASSERT
        assertThat(response.getIssues().getFirst()).isEqualTo("Commander deck with no commander");
        assertThat(response.getIssues()).hasSize(1);
        assertThat(response.getDeckId()).isEqualTo(deckId);
        assertThat(response.getFormat()).isEqualTo(Format.COMMANDER);
        assertThat(response.isValid()).isFalse();
        assertThat(response.getTotalCards()).isEqualTo(100);
        assertThat(response.getDuplicateCards()).isEmpty();
        verify(deckRepository).findById(deckId);
    }

    @Test
    void importDeckList_shouldMergeDuplicatesWhenEnabled() {
        // ARRANGE
        Long deckId = 1L;
        String decklist = "5 Island\n1 Sol Ring\n1 Counterspell";
        Deck deck = new Deck("Test", Format.COMMANDER);
        DeckSlot deckSlot = new DeckSlot("Island", 10);
        deck.addSlot(deckSlot);
        ReflectionTestUtils.setField(deck, "id", deckId);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        when(deckSlotRepository.findByDeckIdAndCardName(deckId,"Island")).thenReturn(Optional.of(deckSlot));
        when(deckSlotRepository.findByDeckIdAndCardName(deckId, "Sol Ring")).thenReturn(Optional.empty());
        when(deckSlotRepository.findByDeckIdAndCardName(deckId, "Counterspell")).thenReturn(Optional.empty());
        // ACT
        ImportResultResponse response = deckService.importDeckList(deckId,decklist,true);
        // ASSERT
        assertThat(response.getAddedSlots()).isEqualTo(2);
        assertThat(response.getUpdatedSlots()).isEqualTo(1);
        assertThat(response.getDeckId()).isEqualTo(deckId);
        assertThat(response.getDuplicateLines()).isZero();
        assertThat(response.getInvalidLines()).isZero();
        assertThat(response.getIgnoredLines()).isZero();
        assertThat(deckSlot.getQty()).isEqualTo(15);
        assertThat(deck.getSlots()).hasSize(3);
        verify(deckRepository).findById(deckId);
        verify(deckRepository).save(deck);
    }

    @Test
    void importDeckList_shouldIgnoreDuplicatesWhenDisabled() {
        // ARRANGE
        Long deckId = 1L;
        String decklist = "5 Island\n1 Sol Ring\n1 Counterspell";
        Deck deck = new Deck("Test", Format.COMMANDER);
        DeckSlot deckSlot = new DeckSlot("Island", 10);
        deck.addSlot(deckSlot);
        ReflectionTestUtils.setField(deck, "id", deckId);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        when(deckSlotRepository.findByDeckIdAndCardName(deckId,"Island")).thenReturn(Optional.of(deckSlot));
        when(deckSlotRepository.findByDeckIdAndCardName(deckId, "Sol Ring")).thenReturn(Optional.empty());
        when(deckSlotRepository.findByDeckIdAndCardName(deckId, "Counterspell")).thenReturn(Optional.empty());
        // ACT
        ImportResultResponse response = deckService.importDeckList(deckId,decklist,false);
        // ASSERT
        assertThat(response.getAddedSlots()).isEqualTo(2);
        assertThat(response.getUpdatedSlots()).isZero();
        assertThat(response.getDeckId()).isEqualTo(deckId);
        assertThat(response.getDuplicateLines()).isOne();
        assertThat(response.getInvalidLines()).isZero();
        assertThat(response.getIgnoredLines()).isZero();
        assertThat(deckSlot.getQty()).isEqualTo(10);
        assertThat(deck.getSlots()).hasSize(3);
        verify(deckRepository).findById(deckId);
        verify(deckRepository).save(deck);
    }

    @Test
    void importDeckList_shouldContinueWhenCardQuantityIsInvalid() {
        // ARRANGE
        Long deckId = 1L;
        String decklist = """
                5 Island
                1 Sol Ring
                3 Rhystic Study
                1 Counterspell
                """;
        Deck deck = new Deck("Test", Format.COMMANDER);
        DeckSlot deckSlot = new DeckSlot("Sol Ring", 1);
        deck.addSlot(deckSlot);
        ReflectionTestUtils.setField(deck, "id", deckId);
        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));
        when(deckSlotRepository.findByDeckIdAndCardName(deckId,"Island")).thenReturn(Optional.empty());
        when(deckSlotRepository.findByDeckIdAndCardName(deckId,"Sol Ring")).thenReturn(Optional.of(deckSlot));
        when(deckSlotRepository.findByDeckIdAndCardName(deckId,"Rhystic Study")).thenReturn(Optional.empty());
        when(deckSlotRepository.findByDeckIdAndCardName(deckId,"Counterspell")).thenReturn(Optional.empty());
        // ACT
        ImportResultResponse response = deckService.importDeckList(deckId,decklist,true);
        // ASSERT
        assertThat(response.getAddedSlots()).isEqualTo(2);
        assertThat(response.getUpdatedSlots()).isZero();
        assertThat(response.getDeckId()).isEqualTo(deckId);
        assertThat(response.getDuplicateLines()).isZero();
        assertThat(response.getInvalidLines()).isEqualTo(2);
        assertThat(response.getIgnoredLines()).isZero();
        assertThat(deckSlot.getQty()).isEqualTo(1);
        assertThat(deck.getSlots()).hasSize(3);
        verify(deckRepository).findById(deckId);
        verify(deckRepository).save(deck);
    }

}