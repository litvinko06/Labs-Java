import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HtmlTagCounterApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.print("Введіть URL сторінки (або натисніть Enter для https://example.com): ");
        String urlInput = scanner.nextLine().trim();

        if (urlInput.isEmpty()) {
            urlInput = "https://example.com";
        }

        try {
            String htmlContent = fetchHtmlContent(urlInput);
            Map<String, Integer> tagFrequency = countHtmlTags(htmlContent);

            if (tagFrequency.isEmpty()) {
                System.out.println("На сторінці не знайдено жодного HTML-тегу.");
                return;
            }

            // a. В порядку зростання для тегів в лексикографічному порядку
            System.out.println("\n=== 1. ТЕГИ В ЛЕКСИКОГРАФІЧНОМУ ПОРЯДКУ ===");
            Map<String, Integer> sortedByTag = new TreeMap<>(tagFrequency);
            for (Map.Entry<String, Integer> entry : sortedByTag.entrySet()) {
                System.out.printf("<%-15s : %d%n", entry.getKey() + ">", entry.getValue());
            }

            // b. В порядку зростання по частоті появи тегів
            System.out.println("\n=== 2. ТЕГИ В ПОРЯДКУ ЗРОСТАННЯ ЧАСТОТИ ПОЯВИ ===");
            List<Map.Entry<String, Integer>> sortedByFrequency = new ArrayList<>(tagFrequency.entrySet());
            sortedByFrequency.sort(Map.Entry.<String, Integer>comparingByValue()
                    .thenComparing(Map.Entry.comparingByKey()));

            for (Map.Entry<String, Integer> entry : sortedByFrequency) {
                System.out.printf("<%-15s : %d%n", entry.getKey() + ">", entry.getValue());
            }

        } catch (URISyntaxException | IOException | IllegalArgumentException e) {
            System.err.println("Помилка при завантаженні або обробці сторінки: " + e.getMessage());
        }
    }

    private static String fetchHtmlContent(String urlString) throws URISyntaxException, IOException {
        URL url = new URI(urlString).toURL();
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);

        int responseCode = connection.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("Сервер повернув код відповіді: " + responseCode);
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    private static Map<String, Integer> countHtmlTags(String html) {
        Map<String, Integer> frequencyMap = new HashMap<>();
        // Регулярний вираз знаходить відкриваючі теги (ігнорує закриваючі </tag> та коментарі <!-- -->)
        Pattern tagPattern = Pattern.compile("<([a-zA-Z][a-zA-Z0-9-]*)\\b[^>]*>");
        Matcher matcher = tagPattern.matcher(html);

        while (matcher.find()) {
            String tagName = matcher.group(1).toLowerCase(Locale.ROOT);
            frequencyMap.put(tagName, frequencyMap.getOrDefault(tagName, 0) + 1);
        }
        return frequencyMap;
    }
}
