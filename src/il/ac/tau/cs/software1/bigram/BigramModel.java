package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////
    private static boolean isInPrefix(String[] arr, int length, String target) {
    for (int i = 0; i < length; i++) {
        if (arr[i] != null && arr[i].equals(target)) {
            return true;
        }
    }
    return false;
}
    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] temp = new String[MAX_VOCABULARY_SIZE];
        int count = 0;

        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        String line;

        while ((line = reader.readLine()) != null && count < MAX_VOCABULARY_SIZE) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            String[] tokens = trimmed.split("\\s+");
            for (int i = 0; i < tokens.length && count < MAX_VOCABULARY_SIZE; i++) {
                String normalized = normalizeWord(tokens[i]);
                if (normalized != null && !isInPrefix(temp, count, normalized)) {
                    temp[count] = normalized;
                    count++;
                }
            }
        }

        reader.close();

        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
        }
    
    /*
     * @post: mVocabulary = prev(mVocabulary) 
     * @post: mBigramCounts = prev(mBigramCounts)
     */

    public static int[] returnArrIndex(String[] textArr, String word) {
        String temp="";
        int[] no=new int[0];
        if (word == null) {
            return no;
        }
        for (int i = 0; i < textArr.length; i++) {
            if (word.equals(textArr[i])) {
                temp+=i+" ";
            }
        }
        if (temp==""){
            return no;
        }
        else{
            String[] help= temp.split(" ");
            int[] ans=new int[help.length];
            for (int i = 0; i < ans.length; i++){
                ans[i]=Integer.parseInt(help[i]);
            }
            return ans;
        }
        
    }

    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int[][] count = new int[vocabulary.length][vocabulary.length];
        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        String line;

        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            String[] tokens = trimmed.split("\\s+");
            String[] norm = new String[tokens.length];
            for (int i = 0; i < tokens.length; i++) {
                norm[i] = normalizeWord(tokens[i]);
            }

            for (int i = 0; i < norm.length - 1; i++) {
                int idx1 = findIndex(vocabulary, norm[i]);
                int idx2 = findIndex(vocabulary, norm[i + 1]);
                if (idx1 != ELEMENT_NOT_FOUND && idx2 != ELEMENT_NOT_FOUND) {
                    count[idx1][idx2]++;
                }
            }
        }

        reader.close();
        return count;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        BufferedWriter vocWriter = new BufferedWriter(new FileWriter(fileName + VOC_FILE_SUFFIX));
        vocWriter.write(mVocabulary.length + " words\n");
        for (int i = 0; i < mVocabulary.length; i++) {
            vocWriter.write(i + "," + mVocabulary[i] + "\n");
        }
        vocWriter.close();

        BufferedWriter countsWriter = new BufferedWriter(new FileWriter(fileName + COUNTS_FILE_SUFFIX));
        for (int i = 0; i < mBigramCounts.length; i++) {
            for (int j = 0; j < mBigramCounts[i].length; j++) {
                if (mBigramCounts[i][j] > 0) {
                    countsWriter.write(i + "," + j + ":" + mBigramCounts[i][j] + "\n");
                }
            }
        }
        countsWriter.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        BufferedReader vocReader = new BufferedReader(new FileReader(fileName + VOC_FILE_SUFFIX));
    String firstLine = vocReader.readLine();
    int vocabSize = Integer.parseInt(firstLine.trim().split("\\s+")[0]);
    String[] newVocab = new String[vocabSize];

    String line;
    while ((line = vocReader.readLine()) != null) {
        if (line.isEmpty()) {
            continue;
        }
        String[] pair = line.split(",", 2);
        int idx = Integer.parseInt(pair[0].trim());
        newVocab[idx] = pair[1];
    }
    vocReader.close();
    mVocabulary = newVocab;

    int[][] newCounts = new int[mVocabulary.length][mVocabulary.length];
    BufferedReader countsReader = new BufferedReader(new FileReader(fileName + COUNTS_FILE_SUFFIX));
    while ((line = countsReader.readLine()) != null) {
        if (line.isEmpty()) {
            continue;
        }
        String[] parts = line.split(":");
        String[] indices = parts[0].split(",");
        int i1 = Integer.parseInt(indices[0].trim());
        int i2 = Integer.parseInt(indices[1].trim());
        int count = Integer.parseInt(parts[1].trim());
        newCounts[i1][i2] = count;
    }
    countsReader.close();
    mBigramCounts = newCounts;
}
    

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence == null) {
        return false;
    }

    String trimmed = sentence.trim();
    if (trimmed.isEmpty()) {
        return false;
    }

    String[] tokens = trimmed.split("\\s+");
    String[] normWords = new String[tokens.length];

    for (int i = 0; i < tokens.length; i++) {
        String normalized = normalizeWord(tokens[i]);
        if (normalized == null || findIndex(mVocabulary, normalized) == ELEMENT_NOT_FOUND) {
            return false;
        }
        normWords[i] = normalized;
    }

    for (int i = 0; i < normWords.length - 1; i++) {
        int idx1 = findIndex(mVocabulary, normWords[i]);
        int idx2 = findIndex(mVocabulary, normWords[i + 1]);
        if (mBigramCounts[idx1][idx2] <= 0) {
            return false;
        }
    }

    return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.S
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
