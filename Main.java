import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {
    public static void main(String[] args) {

        // Step 1: Use relative path for 'text' folder inside project
        File dir = new File("text"); // 'text' folder must be in the same directory as Main.java

        // Step 2: Get the list of all files in that directory
        File[] files = dir.listFiles();

        // Step 3: Handle case when directory is empty or invalid
        if (files == null || files.length == 0) {
            System.out.println("No files found in 'text' folder.");
            return;
        }

        // Step 4: Create maps to store word frequencies and total word counts
        HashMap<String, HashMap<String, Integer>> fileWordMap = new HashMap<>();
        HashMap<String, Integer> totalWordCountMap = new HashMap<>();

        // Step 5: Loop through all files
        for (File file : files) {
            if (file.isFile() && file.getName().endsWith(".txt")) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

                    String line;
                    ArrayList<String> wordList = new ArrayList<>();

                    while ((line = br.readLine()) != null) {
                        line = line.trim().toLowerCase().replaceAll("[^a-zA-Z0-9\\s]", "");
                        String[] words = line.split("\\s+");
                        for (String word : words) {
                            if (!word.isEmpty()) {
                                wordList.add(word);
                            }
                        }
                    }

                    // Count frequency of each word
                    HashMap<String, Integer> wordFreq = new HashMap<>();
                    for (String word : wordList) {
                        wordFreq.put(word, wordFreq.getOrDefault(word, 0) + 1);
                    }

                    fileWordMap.put(file.getName(), wordFreq);
                    totalWordCountMap.put(file.getName(), wordList.size());

                } catch (IOException e) {
                    System.out.println("Error reading file: " + file.getName());
                }
            }
        }

        // Step 6: Compare files pairwise
        List<String> fileNames = new ArrayList<>(fileWordMap.keySet());
        for (int i = 0; i < fileNames.size() - 1; i++) {
            String file1 = fileNames.get(i);
            HashMap<String, Integer> map1 = fileWordMap.get(file1);
            int totalWords1 = totalWordCountMap.get(file1);

            for (int j = i + 1; j < fileNames.size(); j++) {
                String file2 = fileNames.get(j);
                HashMap<String, Integer> map2 = fileWordMap.get(file2);

                int commonWords = 0;
                for (String word : map1.keySet()) {
                    if (map2.containsKey(word)) {
                        commonWords += Math.min(map1.get(word), map2.get(word));
                    }
                }

                float similarity = (float) commonWords / totalWords1;
                int matchPercentage = (int) (similarity * 100);

                System.out.println(file1 + " and " + file2 + " have " + matchPercentage + "% Plagiarism");
            }
        }
    }
}
