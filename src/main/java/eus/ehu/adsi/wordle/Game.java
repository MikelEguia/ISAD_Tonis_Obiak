package eus.ehu.adsi.wordle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Game {

    public static final int WORD_LENGTH = 5;
    public static final int MAX_ATTEMPTS = 6;

    /** Alderantzizko moduan pista-hitza bilatzeko gehienezko ahalegin kopurua. */
    private static final int PISTA_BILATZEKO_AHALEGINAK = 50;

    private final Dictionary dictionary;
    private final WordEvaluator evaluator;
    private final List<Attempt> attempts;
    private final JokoModua jokoModua;

    private String targetWord;
    private boolean finished;
    private boolean won;

    /** Alderantzizko moduan bakarrik: hasieran erakusten den ausazko hitza. */
    private String pistaHitza;
    /** Alderantzizko moduan bakarrik: asmatu beharreko hitzak pista-hitzaren aurrean dituen koloreak. */
    private List<LetterResult> pistaKoloreak;

    public Game(Dictionary dictionary) {
        this(dictionary, JokoModua.KLASIKOA);
    }

    public Game(Dictionary dictionary, JokoModua jokoModua) {
        this(dictionary, new WordEvaluator(), jokoModua);
    }

    public Game(Dictionary dictionary, WordEvaluator evaluator) {
        this(dictionary, evaluator, JokoModua.KLASIKOA);
    }

    public Game(Dictionary dictionary, WordEvaluator evaluator, JokoModua jokoModua) {
        if (jokoModua == null) {
            throw new IllegalArgumentException("Joko modua ezin da hutsa izan");
        }
        this.dictionary = dictionary;
        this.evaluator = evaluator;
        this.jokoModua = jokoModua;
        this.attempts = new ArrayList<>();
        startNewGame();
    }

    public Attempt tryWord(String word) {
        if (finished) {
            throw new IllegalStateException("Partida amaitu da");
        }

        String normalizedWord = normalize(word);

        if (normalizedWord.length() != jokoModua.hitzarenLuzera()) {
            throw new IllegalArgumentException(
                    "Hitzak " + jokoModua.hitzarenLuzera() + " letra izan behar ditu");
        }

        if (!dictionary.contains(normalizedWord)) {
            throw new IllegalArgumentException("Hitza ez dago hiztegian");
        }

        if (jokoModua == JokoModua.ZAILA) {
            moduZailaEgiaztatu(normalizedWord);
        }

        Attempt attempt = new Attempt(
                normalizedWord,
                evaluator.evaluate(targetWord, normalizedWord));
        attempts.add(attempt);

        if (normalizedWord.equals(targetWord)) {
            won = true;
            finished = true;
        } else if (attempts.size() == jokoModua.gehienezkoSaiakerak()) {
            finished = true;
        }

        return attempt;
    }

    public void startNewGame() {
        targetWord = dictionary.randomWord();
        attempts.clear();
        finished = false;
        won = false;

        if (jokoModua == JokoModua.ALDERANTZIZKOA) {
            pistaSortu();
        } else {
            pistaHitza = null;
            pistaKoloreak = null;
        }
    }

    public List<Attempt> getAttempts() {
        return List.copyOf(attempts);
    }

    public int getRemainingAttempts() {
        return jokoModua.gehienezkoSaiakerak() - attempts.size();
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean hasWon() {
        return won;
    }

    public String getTargetWord() {
        if (!finished) {
            throw new IllegalStateException(
                    "Asmatu beharreko hitza partida amaitzean bakarrik kontsulta daiteke");
        }
        return targetWord;
    }

    public JokoModua jokoModua() {
        return jokoModua;
    }

    /**
     * Alderantzizko moduan hasieran erakusten den ausazko hitza.
     * Beste moduetan null itzultzen du.
     */
    public String pistaHitza() {
        return pistaHitza;
    }

    /**
     * Alderantzizko moduan, asmatu beharreko hitzak pista-hitzaren aurrean
     * lortuko lituzkeen koloreak (posizio bakoitzeko bat). Beste moduetan null.
     */
    public List<LetterResult> pistaKoloreak() {
        return pistaKoloreak;
    }

    /**
     * Alderantzizko modua: ausazko hitz bat aukeratzen da (ahal bada asmatu
     * beharrekoaren desberdina) eta asmatu beharreko hitza hari ebaluatzen zaio.
     * Horrela, erabiltzaileak kolore horiek sortzen dituen hitza bilatu behar du.
     */
    private void pistaSortu() {
        String hautagaia = dictionary.randomWord();
        for (int i = 0; i < PISTA_BILATZEKO_AHALEGINAK && hautagaia.equals(targetWord); i++) {
            hautagaia = dictionary.randomWord();
        }
        pistaHitza = hautagaia;
        pistaKoloreak = evaluator.evaluate(pistaHitza, targetWord);
    }

    /**
     * Modu zaila: aurreko saiakeretan lortutako pistak erabili behar dira.
     * Letra berdeek posizio berean egon behar dute eta letra horiek (eta
     * berdeek) hitzean agertu behar dute, gutxienez lortutako kopuruan.
     */
    private void moduZailaEgiaztatu(String hitza) {
        Map<Character, Integer> beharrezkoLetrak = new HashMap<>();

        for (Attempt saiakera : attempts) {
            String aurrekoHitza = saiakera.getWord();
            List<LetterResult> emaitzak = saiakera.getResults();
            Map<Character, Integer> saiakerakoLetrak = new HashMap<>();

            for (int i = 0; i < aurrekoHitza.length(); i++) {
                char letra = aurrekoHitza.charAt(i);
                LetterResult emaitza = emaitzak.get(i);

                if (emaitza == LetterResult.CORRECT && hitza.charAt(i) != letra) {
                    throw new IllegalArgumentException(
                            (i + 1) + ". letrak '" + letra + "' izan behar du");
                }
                if (emaitza != LetterResult.ABSENT) {
                    saiakerakoLetrak.merge(letra, 1, Integer::sum);
                }
            }

            saiakerakoLetrak.forEach((letra, kopurua) ->
                    beharrezkoLetrak.merge(letra, kopurua, Math::max));
        }

        for (Map.Entry<Character, Integer> sarrera : beharrezkoLetrak.entrySet()) {
            if (letraKopuruaKontatu(hitza, sarrera.getKey()) < sarrera.getValue()) {
                throw new IllegalArgumentException(
                        "Hitzak '" + sarrera.getKey() + "' letra izan behar du");
            }
        }
    }

    private static int letraKopuruaKontatu(String hitza, char letra) {
        int kopurua = 0;
        for (int i = 0; i < hitza.length(); i++) {
            if (hitza.charAt(i) == letra) {
                kopurua++;
            }
        }
        return kopurua;
    }

    private String normalize(String word) {
        if (word == null) {
            return "";
        }
        return word.trim().toUpperCase(Locale.ROOT);
    }
}
