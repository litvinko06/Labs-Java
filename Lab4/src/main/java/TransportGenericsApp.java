import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

class Human {
    private final String name;

    public Human(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{name='" + name + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Human human = (Human) o;
        return Objects.equals(name, human.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}

class Firefighter extends Human {
    public Firefighter(String name) {
        super(name);
    }
}

class Policeman extends Human {
    public Policeman(String name) {
        super(name);
    }
}

class NoAvailableSeatsException extends RuntimeException {
    public NoAvailableSeatsException(String message) {
        super(message);
    }
}

class PassengerNotFoundException extends RuntimeException {
    public PassengerNotFoundException(String message) {
        super(message);
    }
}

abstract class Vehicle<T extends Human> {
    private final int maxSeats;
    private final List<T> passengers = new ArrayList<>();

    protected Vehicle(int maxSeats) {
        if (maxSeats <= 0) {
            throw new IllegalArgumentException("Кількість місць має бути більшою за 0.");
        }
        this.maxSeats = maxSeats;
    }

    // Отримання максимальної кількості місць
    public int getMaxSeats() {
        return maxSeats;
    }

    // Отримання кількості зайнятих місць
    public int getOccupiedSeats() {
        return passengers.size();
    }

    // Посадка пасажира у транспортний засіб
    public void boardPassenger(T passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Пасажир не може бути null.");
        }
        if (passengers.size() >= maxSeats) {
            throw new NoAvailableSeatsException(
                    "Немає вільних місць у " + getClass().getSimpleName() + " (максимум: " + maxSeats + ")"
            );
        }
        if (passengers.contains(passenger)) {
            throw new IllegalArgumentException("Цей пасажир уже перебуває в транспортному засобі.");
        }
        passengers.add(passenger);
    }

    // Висадка пасажира із транспортного засобу
    public void disembarkPassenger(T passenger) {
        if (!passengers.remove(passenger)) {
            throw new PassengerNotFoundException(
                    "Пасажир " + passenger + " не сидить у " + getClass().getSimpleName()
            );
        }
    }

    public List<T> getPassengers() {
        return new ArrayList<>(passengers);
    }
}

// Автобус може перевозити будь-яких пасажирів
class Bus extends Vehicle<Human> {
    public Bus(int maxSeats) {
        super(maxSeats);
    }
}

// Абстрактний клас Автомобіль
abstract class Car<T extends Human> extends Vehicle<T> {
    protected Car(int maxSeats) {
        super(maxSeats);
    }
}

// Таксі може перевозити будь-яких пасажирів
class Taxi extends Car<Human> {
    public Taxi(int maxSeats) {
        super(maxSeats);
    }
}

// Пожежна машина — тільки пожежників
class FireTruck extends Car<Firefighter> {
    public FireTruck(int maxSeats) {
        super(maxSeats);
    }
}

// Поліцейська машина — тільки поліцейських
class PoliceCar extends Car<Policeman> {
    public PoliceCar(int maxSeats) {
        super(maxSeats);
    }
}

class Road {
    public List<Vehicle<? extends Human>> carsInRoad = new ArrayList<>();

    public int getCountOfHumans() {
        int totalHumans = 0;
        for (Vehicle<? extends Human> vehicle : carsInRoad) {
            totalHumans += vehicle.getOccupiedSeats();
        }
        return totalHumans;
    }

    public void addCarToRoad(Vehicle<? extends Human> vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Транспортний засіб не може бути null.");
        }
        carsInRoad.add(vehicle);
    }
}

public class TransportGenericsApp {
    public static void main(String[] args) {
        Human citizen = new Human("Олена");
        Firefighter firefighter = new Firefighter("Тарас");
        Policeman policeman = new Policeman("Максим");

        Bus bus = new Bus(20);
        bus.boardPassenger(citizen);
        bus.boardPassenger(firefighter);
        bus.boardPassenger(policeman);

        Taxi taxi = new Taxi(4);
        taxi.boardPassenger(citizen);

        FireTruck fireTruck = new FireTruck(6);
        fireTruck.boardPassenger(firefighter);
        // fireTruck.boardPassenger(policeman); // Помилка компіляції! Дозволено лише Firefighter

        PoliceCar policeCar = new PoliceCar(4);
        policeCar.boardPassenger(policeman);
        // policeCar.boardPassenger(citizen);   // Помилка компіляції! Дозволено лише Policeman

        Road road = new Road();
        road.addCarToRoad(bus);
        road.addCarToRoad(taxi);
        road.addCarToRoad(fireTruck);
        road.addCarToRoad(policeCar);

        System.out.println("Загальна кількість людей на ділянці дороги: " + road.getCountOfHumans());
    }
}
