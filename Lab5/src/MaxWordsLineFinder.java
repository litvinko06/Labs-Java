import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class MaxWordsLineFinder {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.print("Введіть шлях та ім'я текстового файлу: ");
        String filePath = scanner.nextLine().trim();

        String maxWordsLine = "";
        int maxWordCount = 0;
        int maxLineNumber = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            int currentLineNumber = 0;

            while ((line = reader.readLine()) != null) {
                currentLineNumber++;
                String trimmed = line.trim();
                int wordCount = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;

                if (wordCount > maxWordCount) {
                    maxWordCount = wordCount;
                    maxWordsLine = line;
                    maxLineNumber = currentLineNumber;
                }
            }

            if (maxWordCount > 0) {
                System.out.println("\nРядок №" + maxLineNumber + " (кількість слів: " + maxWordCount + "):");
                System.out.println(maxWordsLine);
            } else {
                System.out.println("Файл порожній або не містить слів.");
            }
        } catch (IOException e) {
            System.err.println("Помилка читання файлу: " + e.getMessage());
        }
    }
}
