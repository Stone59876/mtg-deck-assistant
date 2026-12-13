package com.clementcogo.mtgdeckassistant.service;

import com.clementcogo.mtgdeckassistant.dto.request.AddCardRequest;
import com.clementcogo.mtgdeckassistant.dto.request.DeckSuggestionRequest;
import com.clementcogo.mtgdeckassistant.dto.request.SetCommanderRequest;
import com.clementcogo.mtgdeckassistant.dto.response.DeckStatsResponse;
import com.clementcogo.mtgdeckassistant.dto.response.DeckSuggestionResponse;
import com.clementcogo.mtgdeckassistant.dto.response.SetCommanderResponse;
import com.clementcogo.mtgdeckassistant.dto.response.SlotDetailsResponse;

import java.util.List;

/**
 * Orchestrateur du projet
 * <p>
 * Rôle:
 * - Récupérer le deck (et surtout le commandant) via la couche DeckService/Repository.
 * - Construire le contexte (nom/texte du commandant, options utilisateur).
 * - Appeler Gemini pour obtenir un plan de requêtes Scryfall (JSON structuré).
 * - Exécuter ces requêtes sur Scryfall (limité à N cartes) pour enrichir la réponse.
 * - Retourner une réponse prête pour le front (suggestions + preview de cartes).
 * <p>
 * Important :
 * - Ce service ne contient pas la logique HTTP (controller) ni la logique d’accès Scryfall/Gemini “bas niveau”.
 * - Il coordonne les dépendances (DeckService, ScryfallService, GeminiClient, etc.).
 *
 */

public interface DeckAssistantService {
    DeckSuggestionResponse getSuggestion(Long id, DeckSuggestionRequest request);

    DeckStatsResponse getDeckStats(Long deckId);

    List<SlotDetailsResponse> getCardsWithDetails(Long deckId);

    SlotDetailsResponse addCardToDeckWithDetails(Long deckId, AddCardRequest request);

    SetCommanderResponse setCommanderWithValidation(Long deckId, SetCommanderRequest request);
}
