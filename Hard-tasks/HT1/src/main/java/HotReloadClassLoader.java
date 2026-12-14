import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Власний завантажувач класів.
 *
 * Читає байт-код (.class) з указаної папки і сам визначає з нього клас
 * методом defineClass(). Класи, яких у папці немає (String, Object тощо),
 * передаються батьківському завантажувачу.
 *
 * Важливо: один і той самий завантажувач не може завантажити клас двічі,
 * тому для кожного перезавантаження створюється НОВИЙ екземпляр
 * HotReloadClassLoader. Старий завантажувач разом зі старою версією класу
 * стає непотрібним і прибирається збирачем сміття.
 */
public class HotReloadClassLoader extends ClassLoader {

    private final Path classesDir;

    public HotReloadClassLoader(Path classesDir, ClassLoader parent) {
        super(parent);
        this.classesDir = classesDir;
    }

    /**
     * Порушуємо стандартну модель делегування для класів з нашої папки:
     * спершу шукаємо клас у себе, і лише якщо його там немає, звертаємося
     * до батьківського завантажувача. Інакше батько міг би віддати стару
     * версію класу, і перезавантаження не відбулося б.
     */
    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            Class<?> c = findLoadedClass(name);
            if (c == null) {
                Path classFile = toClassFile(name);
                if (Files.exists(classFile)) {
                    c = findClass(name);
                } else {
                    c = super.loadClass(name, false);
                }
            }
            if (resolve) {
                resolveClass(c);
            }
            return c;
        }
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        Path classFile = toClassFile(name);
        try {
            byte[] bytes = Files.readAllBytes(classFile);
            return defineClass(name, bytes, 0, bytes.length);
        } catch (IOException e) {
            throw new ClassNotFoundException("Не вдалося прочитати " + classFile, e);
        }
    }

    private Path toClassFile(String name) {
        return classesDir.resolve(name.replace('.', '/') + ".class");
    }
}
