package com.airline.model;

/**
 * Represents a passenger who books flights.
 */
public class Passenger {
    private final String passengerId;
    private String fullName;
    private String email;
    private String phone;
    private String passportNumber;
    private int age;
    private String gender;

    public Passenger(String passengerId, String fullName, String email, String phone,
                      String passportNumber, int age, String gender) {
        this.passengerId = passengerId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.passportNumber = passportNumber;
        this.age = age;
        this.gender = gender;
    }

    public String getPassengerId() { return passengerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassportNumber() { return passportNumber; }
    public void setPassportNumber(String passportNumber) { this.passportNumber = passportNumber; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    @Override
    public String toString() {
        return fullName + " (" + passengerId + ")";
    }
}
