import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Autocorrect
 * <p>
 * A command-line tool to suggest similar words when given one not in the dictionary.
 * </p>
 * @author Zach Blick
 * @author Hannah
 */
public class Autocorrect {
    public String[] dictionary;
    public int threshold;
    public String[] twoGrams;

    // 2D array where each cell will store an arrayList of strings grouped by their twoGrams.
    public ArrayList<String>[][] dictionaryTwoGrams = new ArrayList[26][26];


    /**
     * Constucts an instance of the Autocorrect class.
     * @param words The dictionary of acceptable words.
     * @param threshold The maximum number of edits a suggestion can have.
     */
    public Autocorrect(String[] words, int threshold) {
         dictionary = words;
         this.threshold = threshold;
    }

    // Edit distance algorithm
    public int ed(String word1, String word2) {
        int[][] table = new int[word1.length() + 1][word2.length() + 1];

        // Initialize
        for (int i = 0; i <= word1.length(); i++) {
            table[i][0] = i;
        }

        for (int i = 0; i <= word2.length(); i++) {
            table[0][i] = i;
        }

        // Go through the words add to the table based on tabulation.
        for (int i = 0; i < word1.length(); i++) {
            for (int j = 0; j < word2.length(); j++) {
                if (word1.charAt(i) == word2.charAt(j)) {
                    table[i + 1][j + 1] = table[i][j];
                }
                else {
                    table[i + 1][j + 1] = 1 + Math.min(Math.min(table[i + 1][j], table[i][j + 1]), table[i][j]);
                }
            }
        }

        return table[word1.length()][word2.length()];

    }

    public void optimization(String typed) {
        // Array of the twoGrams of the typed word.
        twoGrams = new String[typed.length() - 1];

        // Fill in the twoGrams array.
        for (int i = 0; i < typed.length() - 1; i += 1) {
            twoGrams[i] = typed.substring(i, i + 2);
        }

        // Fill in 2D array with empty arraylists.
        for (int i = 0; i < 26; i++) {
            for (int j = 0; j < 26; j++) {
                dictionaryTwoGrams[i][j] = new ArrayList<>();
            }
        }

        // Fill in the 2D array with the actual words based on twoGrams.
        for (int i = 0; i < dictionary.length; i++) {
            String word = dictionary[i];
            for (int j = 0; j < word.length() - 1; j++) {
                int letterOne = word.charAt(j) - 'a';
                int letterTwo = word.charAt(j+1) - 'a';
                dictionaryTwoGrams[letterOne][letterTwo].add(word);
            }
        }

    }


    /**
     * Runs a test from the tester file, AutocorrectTester.
     * @param typed The (potentially) misspelled word, provided by the user.
     * @return An array of all dictionary words with an edit distance less than or equal
     * to threshold, sorted by edit distnace, then sorted alphabetically.
     */
    public String[] runTest(String typed) {
        List<SDP> suggestedWords = new ArrayList<SDP>();

        // Fills in the 2D array from the dictionary.
        optimization(typed);

        ArrayList<String> candidates = new ArrayList<>();

        // This code finds candidate words from the dictionary that contain the same twoGrams.
        for (String twoGram : twoGrams) {
            int a = twoGram.charAt(0) - 'a';
            int b = twoGram.charAt(1) - 'a';

            if (a >= 0 && a < 26 && b >= 0 && b < 26) {
                for (String word : dictionaryTwoGrams[a][b]) {
                    if (!candidates.contains(word)) {
                        candidates.add(word);
                    }
                }
            }
        }

        // Goes through the candidate words and runs edit distance on them.
        for (String word : candidates) {
            int ed = ed(typed, word);
            if (ed <= threshold) {
                suggestedWords.add(new SDP(ed, word));
            }
        }

        // Sorts suggeested words first by edit distance and then alphabetically if the distances are the same.
        suggestedWords.sort(Comparator.comparing(SDP::getEd).thenComparing(SDP::getWord));

        String[] finWords = new String[suggestedWords.size()];

        // Add the sorted list into an array and then return said array.
        for (int i = 0; i < suggestedWords.size(); i++) {
            finWords[i] = suggestedWords.get(i).getWord();
        }

        return finWords;
    }


    /**
     * Loads a dictionary of words from the provided textfiles in the dictionaries directory.
     * @param dictionary The name of the textfile, [dictionary].txt, in the dictionaries directory.
     * @return An array of Strings containing all words in alphabetical order.
     */
    private static String[] loadDictionary(String dictionary)  {
        try {
            String line;
            BufferedReader dictReader = new BufferedReader(new FileReader("dictionaries/" + dictionary + ".txt"));
            line = dictReader.readLine();

            // Update instance variables with test data
            int n = Integer.parseInt(line);
            String[] words = new String[n];

            for (int i = 0; i < n; i++) {
                line = dictReader.readLine();
                words[i] = line;
            }
            return words;
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}