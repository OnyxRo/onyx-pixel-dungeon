package com.shatteredpixel.shatteredpixeldungeon.flashcard;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class FlashDecks {
	public static final int MAX_DECKS = 8;
	private static List<IFlashDeck> decks = load();
	private static final String DECK_STRING = "decks";
	private static final String SAVE_LOC = "saved_decks.dat";

	public static void addDeck(IFlashDeck newDeck) {
		decks.add(newDeck);
	}

	public static List<IFlashDeck> getFlashDecks() {
		return Collections.unmodifiableList(decks);
	}

	public static List<IFlashDeck> getActiveDecks() {
		if (decks.isEmpty()) {
			FlashDecks.addDeck(FlashDeck.retrieveTestDeck());
		}

		List<IFlashDeck> activeDecks = new ArrayList<IFlashDeck>();

		for (IFlashDeck deck : decks) {
			if (deck.isActive()) {
				activeDecks.add(deck);
			}
		}

		if (activeDecks.isEmpty()) {
			IFlashDeck activeDeck = decks.get(0);
			activeDeck.setIsActive(true);
			activeDecks.add(activeDeck);
		}

		return Collections.unmodifiableList(activeDecks);
	}

	public static IFlashDeck importFromFile(File file) throws Exception {
		//flashcard, the mod read a deck out of a JSON file the player wrote. Our decks
		//live in misc.properties instead, so there is no file to read
		throw new UnsupportedOperationException("decks are built in");
	}

	// todo someday: give decks their own weights
	public static IFlashQuestion getQuestion() {
		// random card from random deck
		return FlashDecks.getActiveDecks().get(Random.Int(FlashDecks.getActiveDecks().size())).retrieveQuestion();
	}

	public static int getCount() {
		return decks.size();
	}

	public static boolean isDeckActive(String deckName) {
		for (IFlashDeck deck : decks) {
			if (deck.getDeckName().equals(deckName)) {
				return deck.isActive();
			}
		}

		return false;
	}

	public static boolean setDeckActive(String deckName, boolean shouldBeActive) {
		for (IFlashDeck deck : decks) {
			if (deck.getDeckName().equals(deckName)) {
				deck.setIsActive(shouldBeActive);
				return true;
			}
		}

		return false;
	}

	public static boolean removeDeck(String deckName) {
		for (IFlashDeck deck : decks) {
			if (deck.getDeckName().equals(deckName)) {
				decks.remove(deck);
				return true;
			}
		}

		return false;
	}
	public static void save()
	{
		//nothing writes a deck any more, see importFromFile
	}
	private static List<IFlashDeck> load()
	{
		//flashcard, the mod loaded decks the player had written. That scene did not come
		//across, so the deck that ships with the game is the only one
		List<IFlashDeck> result = new ArrayList<IFlashDeck>();
		result.add(dungeonDeck());
		return result;
	}

	//flashcard, the mod let the player write their own decks in a scene that did not come across.
	//This one ships with the game, so a mystical card always has something to ask.
	private static IFlashDeck dungeonDeck() {
		List<IFlashQuestion> questions = new ArrayList<>();
		for (int i = 1; i <= 10; i++) {
			questions.add(new FlashQuestion(
					com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(FlashDecks.class, "q" + i),
					com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(FlashDecks.class, "a" + i)));
		}
		FlashDeck deck = new FlashDeck(questions,
				com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(FlashDecks.class, "deck_name"));
		deck.setIsActive(true);
		return deck;
	}
}
