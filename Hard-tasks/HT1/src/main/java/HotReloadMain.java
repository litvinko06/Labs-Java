import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;

/**
 * Головний клас програми.
 *
 * 1. Компілює modules/TestModule.java у папку out-modules.
 * 2. Завантажує клас власним завантажувачем, створює екземпляр
 *    і виводить його через System.out.println(t).
 * 3. Залишається в пам'яті й щосекунди перевіряє, чи змінився файл.
 *    Якщо змінився: перекомпілює, завантажує нову версію новим
 *    завантажувачем і знову виводить об'єкт.
 *
 * Запуск (з кореня проєкту):
 *   javac -d out src/*.java
 *   java -cp out HotReloadMain
 * Потім відредагуйте modules/TestModule.java і збережіть.
 * Вихід: Ctrl+C.
 */
public class HotReloadMain {

    private static final String CLASS_NAME = "TestModule";
    private static final long CHECK_INTERVAL_MS = 1000;

    private final Path sourceFile;
    private final Path outputDir;
    private final JavaCompiler compiler;

    private FileTime lastModified;
    private int reloadCount = 0;

    public HotReloadMain(Path sourceFile, Path outputDir) {
        this.sourceFile = sourceFile;
        this.outputDir = outputDir;
        this.compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException(
                    "Компілятор недоступний. Запускайте програму через JDK, а не JRE.");
        }
    }

    public static void main(String[] args) throws Exception {
        Path source = Paths.get(args.length > 0 ? args[0] : "modules/TestModule.java");
        Path output = Paths.get(args.length > 1 ? args[1] : "out-modules");

        if (!Files.exists(source)) {
            System.err.println("Файл не знайдено: " + source.toAbsolutePath());
            return;
        }

        HotReloadMain app = new HotReloadMain(source, output);
        System.out.println("Стежу за файлом: " + source.toAbsolutePath());
        System.out.println("Змініть і збережіть його, щоб побачити нову версію. Вихід: Ctrl+C.");
        System.out.println();

        app.reload();
        app.watch();
    }

    /** Нескінченний цикл: програма «висить» у пам'яті й стежить за файлом. */
    private void watch() throws InterruptedException {
        while (true) {
            Thread.sleep(CHECK_INTERVAL_MS);
            try {
                FileTime current = Files.getLastModifiedTime(sourceFile);
                if (!current.equals(lastModified)) {
                    // невелика пауза, щоб редактор встиг дописати файл
                    Thread.sleep(200);
                    System.out.println("Файл змінено, перекомпіляція...");
                    reload();
                }
            } catch (IOException e) {
                System.err.println("Не вдалося перевірити файл: " + e.getMessage());
            }
        }
    }

    /** Компіляція + завантаження новим завантажувачем + виведення об'єкта. */
    private void reload() throws IOException {
        lastModified = Files.getLastModifiedTime(sourceFile);

        if (!compile()) {
            System.out.println("Попередня версія класу залишається, чекаю на виправлення.");
            System.out.println();
            return;
        }

        try {
            HotReloadClassLoader loader =
                    new HotReloadClassLoader(outputDir, HotReloadMain.class.getClassLoader());
            Class<?> clazz = loader.loadClass(CLASS_NAME);
            Object t = clazz.getDeclaredConstructor().newInstance();

            reloadCount++;
            System.out.println("[завантаження №" + reloadCount + ", завантажувач "
                    + Integer.toHexString(System.identityHashCode(clazz.getClassLoader())) + "]");
            System.out.println(t);
            System.out.println();
        } catch (ReflectiveOperationException | LinkageError e) {
            System.err.println("Не вдалося завантажити клас: " + e);
        }
    }

    /** Компілює java-файл у outputDir за допомогою javax.tools.JavaCompiler. */
    private boolean compile() throws IOException {
        Files.createDirectories(outputDir);
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        int result = compiler.run(null, null, errors,
                "-encoding", "UTF-8",
                "-d", outputDir.toString(),
                sourceFile.toString());
        if (result != 0) {
            System.err.println("Помилка компіляції:");
            System.err.println(errors.toString(StandardCharsets.UTF_8));
            return false;
        }
        return true;
    }
}
