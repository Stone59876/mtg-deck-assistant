package com.clementcogo.mtgdeckassistant.service.impl;

import com.clementcogo.mtgdeckassistant.dto.response.CardAutocompleteResponse;
import com.clementcogo.mtgdeckassistant.dto.response.CardPreviewResponse;
import com.clementcogo.mtgdeckassistant.dto.response.SearchPageResponse;
import com.clementcogo.mtgdeckassistant.exception.NotFoundException;
import com.clementcogo.mtgdeckassistant.integration.scryfall.ScryfallClient;
import com.clementcogo.mtgdeckassistant.integration.scryfall.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
 class ScryfallServiceImplTest {

    @Mock
    private ScryfallClient scryfallClient;

    private ScryfallServiceImpl scryfallService;

    @Captor
    ArgumentCaptor<ScryfallCollectionRequest> collectionRequestArgumentCaptor;

    @BeforeEach
    void setUp() {
        // Nouveau service avant chaque test avec les dépendances mockées
        scryfallService = new ScryfallServiceImpl(scryfallClient);
    }

    @Test
    void getCardPreviewByExactName_shouldReturnCardPreview() {
        // ARANGE
        ScryfallCardRaw scryfallCardRaw = new ScryfallCardRaw();
        scryfallCardRaw.setName("Test");
        scryfallCardRaw.setSetCode("TST");
        scryfallCardRaw.setCmc(3.0);
        scryfallCardRaw.setId("1");
        when(scryfallClient.getCardByExactName("Test")).thenReturn(scryfallCardRaw);
        // ACT
        CardPreviewResponse card = scryfallService.getCardPreviewByExactName("         Test    ");
        //ASSERT
        assertThat(card).isNotNull();
        verify(scryfallClient).getCardByExactName("Test");
        assertThat(card.getName()).isEqualTo(scryfallCardRaw.getName());
        assertThat(card.getScryfallId()).isEqualTo(scryfallCardRaw.getId());
        assertThat(card.getCmc()).isEqualTo(scryfallCardRaw.getCmc());
        assertThat(card.getSetCode()).isEqualTo(scryfallCardRaw.getSetCode());
    }

    @Test
    void searchScryfall_shouldThrowWhenLimitIsInvalid() {
        // ARRANGE
        int limit = 250;
        String query = "t:dragon";
        String order = "edhrec";
        int page = 1;
        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> scryfallService.searchScryfall(query, order, limit, page));
        assertThat(exception.getMessage()).isEqualTo("limit should be at least 1 and less than or equal to 175");
        verify(scryfallClient,never()).searchScryfall(query, order, page);
    }

    @Test
    void getCardCollectionByNames_shouldSplitRequestsInBatches() {
        // ARRANGE
        List<String> names = new ArrayList<>(Arrays.asList("Sol Ring","Arcane Signet","Command Tower","Lightning Greaves","Swiftfoot Boots","Rhystic Study","Mystic Remora","Cyclonic Rift","Swords to Plowshares","Path to Exile","Counterspell","Mana Drain","Demonic Tutor","Vampiric Tutor","Enlightened Tutor","Worldly Tutor","Dockside Extortionist","Smothering Tithe","Jeska's Will","Farewell","Toxic Deluge","Wrath of God","Damnation","Blasphemous Act","Heroic Intervention","Teferi's Protection","Deflecting Swat","Fierce Guardianship","Force of Will","Force of Negation","Brainstorm","Ponder","Preordain","Faithless Looting","Reanimate","Animate Dead","Victimize","Living Death","Buried Alive","Entomb","Cultivate","Kodama's Reach","Farseek","Nature's Lore","Three Visits","Rampant Growth","Birds of Paradise","Llanowar Elves","Elvish Mystic","Bloom Tender","Seedborn Muse","Avenger of Zendikar","Craterhoof Behemoth","Eternal Witness","Beast Within","Generous Gift","Chaos Warp","Anguished Unmaking","Vindicate","Assassin's Trophy","Abrupt Decay","Terminate","Go for the Throat","Reality Shift","Pongify","Rapid Hybridization","Negate","Swan Song","Flusterstorm","Dovin's Veto","Skullclamp","Sensei's Divining Top","The One Ring","Chromatic Lantern","Fellwar Stone","Thought Vessel","Mind Stone","Talisman of Dominance","Talisman of Progress","Talisman of Impulse","Talisman of Indulgence","Talisman of Resilience","Talisman of Creativity","Talisman of Curiosity","Talisman of Conviction","Talisman of Hierarchy","Talisman of Unity","Reliquary Tower","Exotic Orchard","Reflecting Pool","City of Brass","Mana Confluence","Ancient Tomb","Temple of the False God","Bojuka Bog","Strip Mine","Wasteland","Maze of Ith","Field of the Dead","Urza's Saga"));
        ScryfallCardCollection result = new ScryfallCardCollection();
        result.setCollectionData(new ArrayList<>(List.of(new ScryfallCardRaw())));
        when(scryfallClient.getCardCollection(any(ScryfallCollectionRequest.class))).thenReturn(result);
        // ACT
        ScryfallCardCollection collection = scryfallService.getCardCollectionByNames(names);
        // ASSERT
        verify(scryfallClient,times(2)).getCardCollection(collectionRequestArgumentCaptor.capture());
        List<ScryfallCollectionRequest> requestCaptured = collectionRequestArgumentCaptor.getAllValues();
        ScryfallCollectionRequest request1 = requestCaptured.get(0);
        ScryfallCollectionRequest request2 = requestCaptured.get(1);
        assertThat(request1.getIdentifiers()).hasSize(75);
        assertThat(request1.getIdentifiers().getFirst()).containsEntry("name","Sol Ring");
        assertThat(request2.getIdentifiers()).hasSize(25);
        assertThat(request2.getIdentifiers().getFirst()).containsEntry("name","Thought Vessel");
        assertThat(collection.getCollectionData()).hasSize(2);
    }

    @Test
    void getCardAutocomplete_shouldReturnMatchingCards() {
        // ARRANGE
        String query = "sol";
        List<String> result = List.of("Sol Ring", "Sol Test");
        ScryfallAutocompleteRaw autocomplete = new ScryfallAutocompleteRaw();
        autocomplete.setResult(result);
        autocomplete.setTotalValues(2);
        when(scryfallClient.getCardAutocomplete(query)).thenReturn(autocomplete);
        // ACT
        CardAutocompleteResponse response = scryfallService.getCardAutocomplete(query);
        // ASSERT
        assertThat(response).isNotNull();
        verify(scryfallClient).getCardAutocomplete(query);
        assertThat(response.getResults()).isEqualTo(autocomplete.getResult());
        assertThat(response.getTotalCards()).isEqualTo(autocomplete.getTotalValues());
    }

    @Test
    void getCardAutocomplete_shouldReturnEmptyResultsWhenNoMatch() {
        // ARRANGE
        String query = "azodzkdaodkzaodza";
        List<String> result = List.of();
        ScryfallAutocompleteRaw autocomplete = new ScryfallAutocompleteRaw();
        autocomplete.setResult(result);
        autocomplete.setTotalValues(0);
        when(scryfallClient.getCardAutocomplete(query)).thenReturn(autocomplete);
        // ACT
        CardAutocompleteResponse response = scryfallService.getCardAutocomplete(query);
        // ASSERT
        assertThat(response).isNotNull();
        verify(scryfallClient).getCardAutocomplete(query);
        assertThat(response.getResults()).isEqualTo(autocomplete.getResult());
        assertThat(response.getTotalCards()).isEqualTo(autocomplete.getTotalValues());
    }

    @Test
    void getCardAutocomplete_shouldNotCallScryfallWhenQueryIsInvalid() {
        // ARRANGE
        String query = "";
        // ACT
        CardAutocompleteResponse response = scryfallService.getCardAutocomplete(query);
        // ASSERT
        assertThat(response).isNotNull();
        assertThat(response.getResults()).isEmpty();
        verifyNoInteractions(scryfallClient);
        assertThat(response.getTotalCards()).isZero();

    }

    @Test
    void isValidCommander_shouldReturnTrueWhenCommanderIsValid() {
        // ARRANGE
        String query = "!\"Edgar Markov\" is:commander legal:commander";
        ScryfallSearchResponseRaw result = new ScryfallSearchResponseRaw();
        result.setTotalCards(1);
        List<ScryfallCardRaw> searchData = List.of(new ScryfallCardRaw());
        result.setSearchData(searchData);
        when(scryfallClient.searchScryfall(query,"edhrec",1)).thenReturn(result);
        // ACT
        boolean response = scryfallService.isValidCommander("Edgar Markov");
        // ASSERT
        assertThat(response).isTrue();
        verify(scryfallClient).searchScryfall(query,"edhrec",1);
    }

    @Test
    void isValidCommander_shouldReturnFalseWhenCardIsNotEligible() {
        // ARRANGE
        String query = "!\"Sol Ring\" is:commander legal:commander";
        when(scryfallClient.searchScryfall(query,"edhrec",1)).thenThrow(NotFoundException.class);
        // ACT
        boolean response = scryfallService.isValidCommander("Sol Ring");
        // ASSERT
        assertThat(response).isFalse();
        verify(scryfallClient).searchScryfall(query,"edhrec",1);
    }

    @Test
    void isValidCommander_shouldThrowWhenCardNameIsInvalid() {
        // ARRANGE
        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> scryfallService.isValidCommander("      "));
        assertThat(exception.getMessage()).isEqualTo("cardName cannot be null or blank:      ");
        verifyNoInteractions(scryfallClient);
    }
}
