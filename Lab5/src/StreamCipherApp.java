import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

// Фільтр-потік для шифрування при записі
class EncryptFilterWriter extends FilterWriter {
    private final int keyShift;

    public EncryptFilterWriter(Writer out, char keyChar) {
        super(out);
        this.keyShift = keyChar;
    }

    @Override
    public void write(int c) throws IOException {
        super.write(c + keyShift);
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        for (int i = off; i < off + len; i++) {
            write(cbuf[i]);
        }
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        for (int i = off; i < off + len; i++) {
            write(str.charAt(i));
        }
    }
}

// Фільтр-потік для дешифрування при читанні
class DecryptFilterReader extends FilterReader {
    private final int keyShift;

    public DecryptFilterReader(Reader in, char keyChar) {
        super(in);
        this.keyShift = keyChar;
    }

    @Override
    public int read() throws IOException {
        int c = super.read();
        return (c == -1) ? -1 : (c - keyShift);
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        int charsRead = super.read(cbuf, off, len);
        if (charsRead == -1) {
            return -1;
        }
        for (int i = off; i < off + charsRead; i++) {
            cbuf[i] = (char) (cbuf[i] - keyShift);
        }
        return charsRead;
    }
}

public class StreamCipherApp {
    // Метод шифрування тексту у файл
    public static void encryptToFile(String text, String filePath, char keyChar) throws IOException {
        try (Writer writer = new EncryptFilterWriter(
                new BufferedWriter(new FileWriter(filePath, StandardCharsets.UTF_8)), keyChar)) {
            writer.write(text);
        }
    }

    // Метод дешифрування тексту з файлу
    public static String decryptFromFile(String filePath, char keyChar) throws IOException {
        StringBuilder decrypted = new StringBuilder();
        try (Reader reader = new DecryptFilterReader(
                new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8)), keyChar)) {
            int ch;
            while ((ch = reader.read()) != -1) {
                decrypted.append((char) ch);
            }
        }
        return decrypted.toString();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        try {
            System.out.print("Введіть текст для шифрування: ");
            String sourceText = scanner.nextLine();

            System.out.print("Введіть ключовий символ (один символ): ");
            String keyInput = scanner.nextLine();
            if (keyInput.isEmpty()) {
                throw new IllegalArgumentException("Ключовий символ не може бути порожнім.");
            }
            char keyChar = keyInput.charAt(0);

            System.out.print("Введіть шлях та ім'я файлу для запису (наприклад, encrypted.txt): ");
            String filePath = scanner.nextLine().trim();

            encryptToFile(sourceText, filePath, keyChar);
            System.out.println("Дані успішно зашифровано та записано у файл: " + filePath);

            String restoredText = decryptFromFile(filePath, keyChar);
            System.out.println("Дешифрований текст із файлу: " + restoredText);

        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Помилка роботи зі шифруванням: " + e.getMessage());
        }
    }
}
