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


    /**
     * Constucts an instance of the Autocorrect class.
     * @param words The dictionary of acceptable words.
     * @param threshold The maximum number of edits a suggestion can have.
     */
    public Autocorrect(String[] words, int threshold) {
         dictionary = words;
         this.threshold = threshold;
    }

    public int ed(String word1, String word2) {
        int[][] table = new int[word1.length() + 1][word2.length() + 1];

        // Initialize
        for (int i = 0; i <= word1.length(); i++) {
            table[i][0] = i;
        }

        for (int i = 0; i <= word2.length(); i++) {
            table[0][i] = i;
        }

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

    /**
     * Runs a test from the tester file, AutocorrectTester.
     * @param typed The (potentially) misspelled word, provided by the user.
     * @return An array of all dictionary words with an edit distance less than or equal
     * to threshold, sorted by edit distnace, then sorted alphabetically.
     */
    public String[] runTest(String typed) {
        List<SDP> suggestedWords = new ArrayList<SDP>();

        for (int i = 0; i < dictionary.length; i++) {
            int ed = ed(typed, dictionary[i]);
            if (ed <= threshold) {
                suggestedWords.add(new SDP(ed, dictionary[i]));
            }
        }

        suggestedWords.sort(Comparator.comparing(SDP::getEd).thenComparing(SDP::getWord));

        String[] finWords = new String[suggestedWords.size()];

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