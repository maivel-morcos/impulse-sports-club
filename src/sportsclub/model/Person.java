package sportsclub.model;

import java.util.Objects;

import sportsclub.interfaces.Displayable;
import sportsclub.util.Validator;

/**
 * Abstract superclass of every person in the club (members and coaches).
 * Holds the common data; subclasses define {@link #getRole()} and {@link #getDetails()}.
 */
public abstract class Person implements Displayable {

    /** Club membership ID - unique and never changes. */
    private final int id;
    private String name;
    private int age;
    private String phone;
    private String email;

    protected Person(int id, String name, int age, String phone, String email) {
        this.id = Validator.requirePositive(id, "ID");
        setName(name);
        setAge(age);
        setPhone(phone);
        setEmail(email);
    }

    /** @return a short role label, e.g. "Member" or "Coach" (polymorphic). */
    public abstract String getRole();

    /** Common part of {@link #getDetails()}, reused by subclasses. */
    protected String basicDetails() {
        return String.format("[%s #%d] %s | Age: %d | Phone: %s | Email: %s",
                getRole(), id, name, age, phone, email);
    }

    // ---------- getters & setters ----------

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.requireText(name, "Name");
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = Validator.requireRange(age, 4, 100, "Age");
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = Validator.requirePhone(phone);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Validator.requireEmail(email);
    }

    // ---------- Object methods ----------

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((Person) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return getRole() + " #" + id + " - " + name;
    }
}
