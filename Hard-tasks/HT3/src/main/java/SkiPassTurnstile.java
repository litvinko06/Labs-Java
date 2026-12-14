import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SkiPassTurnstile {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy (EEE) HH:mm");

    public static void main(String[] args) {
        // сезон: з 1 грудня 2026 до 31 березня 2027
        SkiPassRegistry registry = new SkiPassRegistry(
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 3, 31));
        Turnstile turnstile = new Turnstile(registry);

        LocalDate monday = LocalDate.of(2026, 12, 14);   // понеділок
        LocalDate saturday = LocalDate.of(2026, 12, 19); // субота

        System.out.println("===== Випуск ski-pass =====");
        SkiPass morning = registry.issue(SkiPassType.WEEKDAY_HALF_DAY_MORNING, monday);
        SkiPass weekday5 = registry.issue(SkiPassType.WEEKDAY_5_DAYS, monday);
        SkiPass lifts10 = registry.issue(SkiPassType.WEEKDAY_10_LIFTS, monday);
        SkiPass weekendDay = registry.issue(SkiPassType.WEEKEND_DAY, saturday);
        SkiPass weekendLifts = registry.issue(SkiPassType.WEEKEND_20_LIFTS, saturday);
        SkiPass season = registry.issue(SkiPassType.SEASON, monday);
        SkiPass violator = registry.issue(SkiPassType.WEEKDAY_DAY, monday);
        for (SkiPass p : new SkiPass[]{morning, weekday5, lifts10, weekendDay, weekendLifts, season, violator}) {
            System.out.println("  " + p);
        }

        System.out.println();
        System.out.println("===== Робота турнікета =====");
        LocalDateTime mon10 = monday.atTime(10, 0);
        LocalDateTime mon14 = monday.atTime(14, 0);
        LocalDateTime sat11 = saturday.atTime(11, 0);

        pass(turnstile, morning, mon10);                 // дозволено: ранкова половина дня
        pass(turnstile, morning, mon14);                 // відмова: друга половина дня
        pass(turnstile, weekday5, mon10);                // дозволено
        pass(turnstile, weekday5, monday.plusDays(4).atTime(12, 0)); // п'ятниця, дозволено
        SkiPass weekdayLifts = registry.issue(SkiPassType.WEEKDAY_20_LIFTS, monday);
        pass(turnstile, weekdayLifts, sat11);            // відмова: картка лише для робочих днів
        pass(turnstile, weekday5, monday.plusDays(7).atTime(10, 0)); // відмова: прострочено

        System.out.println("  -- 10 підйомів: використовуємо всі й пробуємо 11-й --");
        for (int i = 1; i <= 11; i++) {
            LocalDateTime t = monday.atTime(9, 0).plusMinutes(20L * i);
            boolean ok = turnstile.pass(lifts10, t);
            if (i >= 9) {
                System.out.printf("  підйом %2d: %s, залишок %d%n", i, ok ? "ДОЗВОЛЕНО" : "ВІДМОВА", lifts10.getRemainingLifts());
            }
        }

        pass(turnstile, weekendDay, sat11);              // дозволено
        pass(turnstile, weekendDay, mon10);              // відмова: робочий день
        pass(turnstile, weekendLifts, sat11);            // дозволено, списано 1 підйом
        pass(turnstile, season, sat11);                  // дозволено
        pass(turnstile, season, monday.atTime(18, 30));  // відмова: підйомник не працює

        System.out.println("  -- блокування за порушення правил --");
        pass(turnstile, violator, mon10);                // дозволено
        registry.block(violator.getId(), "проїзд без черги");
        pass(turnstile, violator, mon14);                // відмова: заблоковано

        System.out.println("  -- картки, які не вдалося зчитати --");
        SkiPass damaged = registry.issue(SkiPassType.WEEKDAY_DAY, monday);
        damaged.damage();
        pass(turnstile, damaged, mon10);                 // відмова: пошкоджений чип
        SkiPass fake = SkiPass.counterfeit(SkiPassType.SEASON, monday, monday.plusDays(100));
        pass(turnstile, fake, mon10);                    // відмова: немає в реєстрі
        pass(turnstile, null, mon10);                    // відмова: картку не прикладено

        System.out.println();
        System.out.println(turnstile.totalReport());
        System.out.println();
        System.out.println(turnstile.reportByType());
    }

    private static void pass(Turnstile turnstile, SkiPass card, LocalDateTime time) {
        Turnstile.Result r = turnstile.check(card, time);
        String id = card == null ? "—" : String.valueOf(card.getIdSafe());
        System.out.printf("  %s | картка %-6s | %s%n", time.format(FMT), id, r);
    }
}

// ======================================================================
// Види ski-pass
// ======================================================================

/** У які дні діє ski-pass. */
enum DayKind {
    WEEKDAY("робочі дні"),
    WEEKEND("вихідні дні"),
    ANY("будь-які дні");

    private final String title;

    DayKind(String title) {
        this.title = title;
    }

    boolean matches(LocalDate date) {
        DayOfWeek d = date.getDayOfWeek();
        boolean weekend = d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY;
        switch (this) {
            case WEEKDAY: return !weekend;
            case WEEKEND: return weekend;
            default:      return true;
        }
    }

    @Override
    public String toString() {
        return title;
    }
}

/**
 * Усі види ski-pass з умови.
 *  - days > 0  — картка на певну кількість днів, без обліку підйомів;
 *  - lifts > 0 — картка на певну кількість підйомів;
 *  - from/to   — обмеження за часом доби (половина дня).
 */
enum SkiPassType {
    // 1. Робочі дні, а) без обліку підйомів
    WEEKDAY_HALF_DAY_MORNING ("Робочі: пів дня 9-13", DayKind.WEEKDAY, 1, 0, LocalTime.of(9, 0), LocalTime.of(13, 0)),
    WEEKDAY_HALF_DAY_AFTERNOON("Робочі: пів дня 13-17", DayKind.WEEKDAY, 1, 0, LocalTime.of(13, 0), LocalTime.of(17, 0)),
    WEEKDAY_DAY              ("Робочі: день",          DayKind.WEEKDAY, 1, 0, null, null),
    WEEKDAY_2_DAYS           ("Робочі: 2 дні",         DayKind.WEEKDAY, 2, 0, null, null),
    WEEKDAY_5_DAYS           ("Робочі: 5 днів",        DayKind.WEEKDAY, 5, 0, null, null),
    // 1. Робочі дні, б) за кількістю підйомів
    WEEKDAY_10_LIFTS         ("Робочі: 10 підйомів",   DayKind.WEEKDAY, 0, 10, null, null),
    WEEKDAY_20_LIFTS         ("Робочі: 20 підйомів",   DayKind.WEEKDAY, 0, 20, null, null),
    WEEKDAY_50_LIFTS         ("Робочі: 50 підйомів",   DayKind.WEEKDAY, 0, 50, null, null),
    WEEKDAY_100_LIFTS        ("Робочі: 100 підйомів",  DayKind.WEEKDAY, 0, 100, null, null),
    // 2. Вихідні дні, а) без обліку поїздок
    WEEKEND_HALF_DAY_MORNING ("Вихідні: пів дня 9-13", DayKind.WEEKEND, 1, 0, LocalTime.of(9, 0), LocalTime.of(13, 0)),
    WEEKEND_HALF_DAY_AFTERNOON("Вихідні: пів дня 13-17", DayKind.WEEKEND, 1, 0, LocalTime.of(13, 0), LocalTime.of(17, 0)),
    WEEKEND_DAY              ("Вихідні: день",         DayKind.WEEKEND, 1, 0, null, null),
    WEEKEND_2_DAYS           ("Вихідні: 2 дні",        DayKind.WEEKEND, 2, 0, null, null),
    // 2. Вихідні дні, б) за кількістю підйомів
    WEEKEND_10_LIFTS         ("Вихідні: 10 підйомів",  DayKind.WEEKEND, 0, 10, null, null),
    WEEKEND_20_LIFTS         ("Вихідні: 20 підйомів",  DayKind.WEEKEND, 0, 20, null, null),
    WEEKEND_50_LIFTS         ("Вихідні: 50 підйомів",  DayKind.WEEKEND, 0, 50, null, null),
    WEEKEND_100_LIFTS        ("Вихідні: 100 підйомів", DayKind.WEEKEND, 0, 100, null, null),
    // 3. Абонемент на сезон
    SEASON                   ("Абонемент на сезон",    DayKind.ANY, 0, 0, null, null);

    private final String title;
    private final DayKind dayKind;
    private final int days;
    private final int lifts;
    private final LocalTime from;
    private final LocalTime to;

    SkiPassType(String title, DayKind dayKind, int days, int lifts, LocalTime from, LocalTime to) {
        this.title = title;
        this.dayKind = dayKind;
        this.days = days;
        this.lifts = lifts;
        this.from = from;
        this.to = to;
    }

    DayKind getDayKind()   { return dayKind; }
    int getDays()          { return days; }
    int getLifts()         { return lifts; }
    boolean countsLifts()  { return lifts > 0; }
    boolean isSeason()     { return this == SEASON; }

    /** Чи підходить час доби (для карток на пів дня). */
    boolean matchesTime(LocalTime time) {
        if (from == null) return true;
        return !time.isBefore(from) && time.isBefore(to);
    }

    @Override
    public String toString() {
        return title;
    }
}

// ======================================================================
// Картка ski-pass
// ======================================================================

/** Помилка зчитування даних з картки. */
class CardReadException extends Exception {
    private static final long serialVersionUID = 1L;

    CardReadException(String message) {
        super(message);
    }
}

/**
 * Ski-pass. Усі дані зберігаються на самій картці:
 * унікальний ідентифікатор, тип, термін дії, залишок підйомів.
 */
class SkiPass {

    private final long id;
    private final SkiPassType type;
    private final LocalDate validFrom;
    private final LocalDate validUntil;
    private int remainingLifts;
    private boolean damaged; // імітація пошкодженого чипа

    SkiPass(long id, SkiPassType type, LocalDate validFrom, LocalDate validUntil, int lifts) {
        this.id = id;
        this.type = type;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.remainingLifts = lifts;
    }

    /** Підроблена картка, якої немає в реєстрі (для демонстрації). */
    static SkiPass counterfeit(SkiPassType type, LocalDate from, LocalDate until) {
        return new SkiPass(999_999, type, from, until, 0);
    }

    /** Робить картку нечитабельною (для демонстрації). */
    void damage() {
        damaged = true;
    }

    /** Зчитування ідентифікатора; кидає виняток, якщо чип пошкоджено. */
    long readId() throws CardReadException {
        if (damaged) throw new CardReadException("не вдалося зчитати дані з картки");
        return id;
    }

    long getIdSafe()              { return id; }
    long getId()                  { return id; }
    SkiPassType getType()         { return type; }
    LocalDate getValidFrom()      { return validFrom; }
    LocalDate getValidUntil()     { return validUntil; }
    int getRemainingLifts()       { return remainingLifts; }

    /** Списує один підйом з картки. */
    void useLift() {
        if (remainingLifts <= 0) throw new IllegalStateException("На картці немає підйомів");
        remainingLifts--;
    }

    @Override
    public String toString() {
        String s = "№" + id + " [" + type + "], діє " + validFrom + " - " + validUntil;
        if (type.countsLifts()) s += ", підйомів: " + remainingLifts;
        return s;
    }
}

// ======================================================================
// Система реєстру виданих карток
// ======================================================================

/** Реєстр виданих ski-pass: випуск і блокування карток. */
class SkiPassRegistry {

    private final LocalDate seasonStart;
    private final LocalDate seasonEnd;
    private final Map<Long, SkiPass> issued = new HashMap<>();
    private final Set<Long> blocked = new HashSet<>();
    private final Map<Long, String> blockReasons = new HashMap<>();
    private long nextId = 1001;

    SkiPassRegistry(LocalDate seasonStart, LocalDate seasonEnd) {
        if (seasonEnd.isBefore(seasonStart)) {
            throw new IllegalArgumentException("Кінець сезону раніше за початок");
        }
        this.seasonStart = seasonStart;
        this.seasonEnd = seasonEnd;
    }

    /**
     * Випускає ski-pass.
     *  - картки на дні діють N днів поспіль від дати початку;
     *  - картки на підйоми і сезонний абонемент діють до кінця сезону.
     */
    SkiPass issue(SkiPassType type, LocalDate startDate) {
        if (type == null || startDate == null) {
            throw new IllegalArgumentException("Тип і дата початку обов'язкові");
        }
        if (startDate.isBefore(seasonStart) || startDate.isAfter(seasonEnd)) {
            throw new IllegalArgumentException("Дата " + startDate + " поза сезоном");
        }
        LocalDate until;
        if (type.getDays() > 0) {
            until = startDate.plusDays(type.getDays() - 1L);
            if (until.isAfter(seasonEnd)) until = seasonEnd;
        } else {
            until = seasonEnd;
        }
        LocalDate from = type.isSeason() ? seasonStart : startDate;
        SkiPass pass = new SkiPass(nextId++, type, from, until, type.getLifts());
        issued.put(pass.getId(), pass);
        return pass;
    }

    /** Блокує ski-pass через порушення правил підйому. */
    void block(long id, String reason) {
        if (!issued.containsKey(id)) {
            throw new IllegalArgumentException("Картку №" + id + " не видавали");
        }
        blocked.add(id);
        blockReasons.put(id, reason);
        System.out.println("  Реєстр: картку №" + id + " заблоковано (" + reason + ")");
    }

    boolean isIssued(long id)  { return issued.containsKey(id); }
    boolean isBlocked(long id) { return blocked.contains(id); }
    String blockReason(long id) { return blockReasons.get(id); }
}

// ======================================================================
// Турнікет
// ======================================================================

/** Вбудований процесор турнікета. */
class Turnstile {

    /** Час роботи підйомника. */
    private static final LocalTime OPEN = LocalTime.of(9, 0);
    private static final LocalTime CLOSE = LocalTime.of(17, 0);

    /** Результат перевірки картки. */
    static final class Result {
        final boolean allowed;
        final String message;

        Result(boolean allowed, String message) {
            this.allowed = allowed;
            this.message = message;
        }

        @Override
        public String toString() {
            return (allowed ? "ДОЗВОЛЕНО" : "ВІДМОВА  ") + " — " + message;
        }
    }

    /** Лічильники дозволів і відмов. */
    private static final class Counter {
        int allowed;
        int denied;
    }

    private final SkiPassRegistry registry;
    private final Counter total = new Counter();
    private final Map<SkiPassType, Counter> byType = new EnumMap<>(SkiPassType.class);
    private int unreadable; // відмови, коли тип картки невідомий

    Turnstile(SkiPassRegistry registry) {
        this.registry = registry;
    }

    /** Спрощений виклик: лише так чи ні. */
    boolean pass(SkiPass card, LocalDateTime time) {
        return check(card, time).allowed;
    }

    /** Повна перевірка картки з поясненням результату. */
    Result check(SkiPass card, LocalDateTime time) {
        // 1. Зчитування даних
        if (card == null) {
            return denyUnreadable("картку не прикладено");
        }
        long id;
        try {
            id = card.readId();
        } catch (CardReadException e) {
            return denyUnreadable(e.getMessage());
        }
        if (!registry.isIssued(id)) {
            return denyUnreadable("картки немає в реєстрі виданих");
        }

        SkiPassType type = card.getType();
        LocalDate date = time.toLocalDate();
        LocalTime t = time.toLocalTime();

        // 2. Блокування
        if (registry.isBlocked(id)) {
            return deny(type, "картку заблоковано: " + registry.blockReason(id));
        }
        // 3. Час роботи підйомника
        if (t.isBefore(OPEN) || !t.isBefore(CLOSE)) {
            return deny(type, "підйомник працює з " + OPEN + " до " + CLOSE);
        }
        // 4. Термін дії
        if (date.isBefore(card.getValidFrom())) {
            return deny(type, "термін дії ще не почався");
        }
        if (date.isAfter(card.getValidUntil())) {
            return deny(type, "картка прострочена (діяла до " + card.getValidUntil() + ")");
        }
        // 5. Тип дня і половина дня
        if (!type.getDayKind().matches(date)) {
            return deny(type, "картка діє лише у " + type.getDayKind());
        }
        if (!type.matchesTime(t)) {
            return deny(type, "картка не діє в цей час доби");
        }
        // 6. Кредити підйомів
        if (type.countsLifts()) {
            if (card.getRemainingLifts() <= 0) {
                return deny(type, "на картці не залишилося підйомів");
            }
            card.useLift();
            return allow(type, "списано 1 підйом, залишок " + card.getRemainingLifts());
        }
        return allow(type, type.toString());
    }

    private Result allow(SkiPassType type, String message) {
        total.allowed++;
        counter(type).allowed++;
        return new Result(true, message);
    }

    private Result deny(SkiPassType type, String message) {
        total.denied++;
        counter(type).denied++;
        return new Result(false, message);
    }

    private Result denyUnreadable(String message) {
        total.denied++;
        unreadable++;
        return new Result(false, message);
    }

    private Counter counter(SkiPassType type) {
        return byType.computeIfAbsent(type, k -> new Counter());
    }

    /** 1) Сумарні дані. */
    String totalReport() {
        return "===== Сумарні дані =====\n"
                + "  Дозволів: " + total.allowed + "\n"
                + "  Відмов:   " + total.denied + "\n"
                + "  Усього спроб: " + (total.allowed + total.denied);
    }

    /** 2) Дані, розбиті за типами ski-pass. */
    String reportByType() {
        StringBuilder sb = new StringBuilder("===== Дані за типами ski-pass =====\n");
        sb.append(String.format("  %-26s %9s %7s%n", "Тип", "Дозволів", "Відмов"));
        for (Map.Entry<SkiPassType, Counter> e : byType.entrySet()) {
            sb.append(String.format("  %-26s %9d %7d%n",
                    e.getKey(), e.getValue().allowed, e.getValue().denied));
        }
        sb.append(String.format("  %-26s %9d %7d", "Не зчитано / невідомі", 0, unreadable));
        return sb.toString();
    }
}
