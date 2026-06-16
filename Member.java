package model;

import java.io.Serializable;

public class Member implements Serializable {

    private static final long serialVersionUID = 1L;

    // Enum with constructor and methods (Week 2)
    public enum Plan {
        MONTHLY("Monthly", 999),
        QUARTERLY("Quarterly", 2499),
        YEARLY("Yearly", 7999);

        private final String displayName;
        private final int price;

        Plan(String displayName, int price) {
            this.displayName = displayName;
            this.price = price;
        }

        public String getDisplayName() { return displayName; }
        public int getPrice()          { return price; }

        @Override
        public String toString() { return displayName; }
    }

    public enum Status {
        ACTIVE("Active"),
        INACTIVE("Inactive");

        private final String displayName;

        Status(String d) { this.displayName = d; }

        public String getDisplayName() { return displayName; }

        @Override
        public String toString() { return displayName; }
    }

    // Encapsulation - private fields (Week 1)
    private String id;
    private String name;
    private String phone;
    private Plan   plan;
    private Status status;
    private String joinDate;
    private int    age;

    public Member(String id, String name, String phone, Plan plan, int age, String joinDate) {
        this.id       = id;
        this.name     = name;
        this.phone    = phone;
        this.plan     = plan;
        this.age      = age;
        this.joinDate = joinDate;
        this.status   = Status.ACTIVE;
    }

    // Getters
    public String getId()       { return id; }
    public String getName()     { return name; }
    public String getPhone()    { return phone; }
    public Plan   getPlan()     { return plan; }
    public Status getStatus()   { return status; }
    public String getJoinDate() { return joinDate; }
    public int    getAge()      { return age; }

    // Setters
    public void setName(String name)     { this.name   = name; }
    public void setPhone(String phone)   { this.phone  = phone; }
    public void setPlan(Plan plan)       { this.plan   = plan; }
    public void setStatus(Status status) { this.status = status; }
    public void setAge(int age)          { this.age    = age; }

    @Override
    public String toString() {
        return id + "," + name + "," + phone + "," + plan.name() + ","
             + age + "," + joinDate + "," + status.name();
    }
}
