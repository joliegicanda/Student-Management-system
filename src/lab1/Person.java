package lab1;

import java.util.Objects;

public abstract class Person {
    private int id;
    private String name;
    private String email;

    protected Person(int id, String name, String email) {
        this.id = id;
        setName(name);
        if (email != null) setEmail(email);
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getName() { return name; }

    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getEmail() { return email; }

    public final void setEmail(String email) {
        if (email == null || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        this.email = email.trim();
    }

    public abstract String getRole();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person p) || getClass() != p.getClass()) return false;
        return id != 0 && id == p.id;
    }

    @Override
    public int hashCode() {
        return id == 0 ? System.identityHashCode(this) : Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + (email == null ? "" : " <" + email + ">");
    }
}
