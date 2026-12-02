import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CuratorJournalEntry {
    private final String lastName;
    private final String firstName;
    private final LocalDate birthDate;
    private final String phone;
    private final Address address;

    // Вкладений клас для ручного представлення адреси
    public static class Address {
        private final String street;
        private final String building;
        private final String apartment;

        public Address(String street, String building, String apartment) {
            this.street = street;
            this.building = building;
            this.apartment = apartment;
        }

        @Override
        public String toString() {
            return "вул. " + street + ", буд. " + building
                    + ", кв. " + apartment;
        }
    }

    public CuratorJournalEntry(String lastName, String firstName,
                               LocalDate birthDate, String phone,
                               Address address) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.birthDate = birthDate;
        this.phone = phone;
        this.address = address;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd.MM.yyyy");

        return String.format(
                "Студент: %s %s | Дата народження: %s | Тел.: %s | Адреса: %s",
                lastName, firstName, birthDate.format(formatter),
                phone, address
        );
    }
}