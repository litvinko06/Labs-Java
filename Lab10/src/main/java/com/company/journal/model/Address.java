package com.company.journal.model;

import java.util.Objects;

/** Домашня адреса студента: вулиця, будинок, квартира (може бути відсутня). */
public final class Address {

    private final String street;
    private final String house;
    private final String apartment; // null — приватний будинок без квартири

    public Address(String street, String house, String apartment) {
        this.street = street;
        this.house = house;
        this.apartment = apartment;
    }

    public String getStreet() {
        return street;
    }

    public String getHouse() {
        return house;
    }

    public String getApartment() {
        return apartment;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Address)) {
            return false;
        }
        Address other = (Address) o;
        return Objects.equals(street, other.street)
                && Objects.equals(house, other.house)
                && Objects.equals(apartment, other.apartment);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street, house, apartment);
    }

    @Override
    public String toString() {
        String result = "вул. " + street + ", буд. " + house;
        return apartment == null ? result : result + ", кв. " + apartment;
    }
}
