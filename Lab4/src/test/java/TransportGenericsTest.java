public class TransportGenericsTest {
    public static void main(String[] args) {
        testBusAndTaxiAcceptAllPassengers();
        testSpecializedVehiclesStrictTypes();
        testSeatLimitAndOverflowException();
        testDisembarkAndNotFoundException();
        testRoadCountOfHumans();

        System.out.println("Усі модульні тести успішно пройдено!");
    }

    // Тест 1: Автобус та таксі приймають звичайних пасажирів, пожежників і поліцейських
    private static void testBusAndTaxiAcceptAllPassengers() {
        Bus bus = new Bus(10);
        Taxi taxi = new Taxi(3);

        Human h = new Human("Іван");
        Firefighter f = new Firefighter("Петро");
        Policeman p = new Policeman("Сергій");

        bus.boardPassenger(h);
        bus.boardPassenger(f);
        bus.boardPassenger(p);
        assert bus.getMaxSeats() == 10 : "Невірна макс. кількість місць у автобусі";
        assert bus.getOccupiedSeats() == 3 : "В автобусі має бути 3 пасажири";

        taxi.boardPassenger(h);
        taxi.boardPassenger(f);
        taxi.boardPassenger(p);
        assert taxi.getOccupiedSeats() == 3 : "У таксі має бути 3 пасажири";
    }

    // Тест 2: Пожежна та поліцейська машини приймають відповідних спеціалістів
    private static void testSpecializedVehiclesStrictTypes() {
        FireTruck fireTruck = new FireTruck(2);
        fireTruck.boardPassenger(new Firefighter("Пожежник 1"));
        fireTruck.boardPassenger(new Firefighter("Пожежник 2"));
        assert fireTruck.getOccupiedSeats() == 2 : "У пожежній машині має бути 2 пожежники";

        PoliceCar policeCar = new PoliceCar(2);
        policeCar.boardPassenger(new Policeman("Поліцейський 1"));
        assert policeCar.getOccupiedSeats() == 1 : "У поліцейській машині має бути 1 поліцейський";
    }

    // Тест 3: Перевірка винятку при перевищенні кількості місць
    private static void testSeatLimitAndOverflowException() {
        Taxi taxi = new Taxi(2);
        taxi.boardPassenger(new Human("Пасажир 1"));
        taxi.boardPassenger(new Human("Пасажир 2"));

        boolean exceptionThrown = false;
        try {
            taxi.boardPassenger(new Human("Зайвий пасажир"));
        } catch (NoAvailableSeatsException e) {
            exceptionThrown = true;
        }
        assert exceptionThrown : "Очікувався виняток NoAvailableSeatsException при посадці у заповнене таксі";
    }

    // Тест 4: Висадка пасажира та перевірка винятку, якщо пасажира немає в салоні
    private static void testDisembarkAndNotFoundException() {
        PoliceCar policeCar = new PoliceCar(2);
        Policeman p1 = new Policeman("Офіцер А");
        Policeman p2 = new Policeman("Офіцер Б");

        policeCar.boardPassenger(p1);
        assert policeCar.getOccupiedSeats() == 1;

        policeCar.disembarkPassenger(p1);
        assert policeCar.getOccupiedSeats() == 0 : "Після висадки кількість зайнятих місць має бути 0";

        boolean exceptionThrown = false;
        try {
            policeCar.disembarkPassenger(p2);
        } catch (PassengerNotFoundException e) {
            exceptionThrown = true;
        }
        assert exceptionThrown : "Очікувався виняток PassengerNotFoundException при висадці відсутнього пасажира";
    }

    // Тест 5: Підрахунок усіх людей у різних транспортних засобах на ділянці дороги
    private static void testRoadCountOfHumans() {
        Bus bus = new Bus(30);
        bus.boardPassenger(new Human("А"));
        bus.boardPassenger(new Policeman("Б"));

        FireTruck fireTruck = new FireTruck(4);
        fireTruck.boardPassenger(new Firefighter("В"));
        fireTruck.boardPassenger(new Firefighter("Г"));
        fireTruck.boardPassenger(new Firefighter("Д"));

        PoliceCar policeCar = new PoliceCar(2);
        policeCar.boardPassenger(new Policeman("Е"));

        Road road = new Road();
        road.addCarToRoad(bus);
        road.addCarToRoad(fireTruck);
        road.addCarToRoad(policeCar);

        assert road.getCountOfHumans() == 6 : "Загальна кількість людей на дорозі має дорівнювати 6";
    }
}
