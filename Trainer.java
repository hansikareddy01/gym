package model;

import java.io.Serializable;

public class Trainer implements Serializable {

    private static final long serialVersionUID = 1L;

    // Enum with constructor and method (Week 2)
    public enum Specialization {
        STRENGTH("Strength Training"),
        CARDIO("Cardio & Endurance"),
        YOGA("Yoga & Flexibility"),
        CROSSFIT("CrossFit"),
        NUTRITION("Nutrition Coaching");

        private final String display;

        Specialization(String display) { this.display = display; }

        public String getDisplay() { return display; }

        @Override
        public String toString() { return display; }
    }

    private String         trainerId;
    private String         name;
    private String         phone;
    private Specialization specialization;
    private String         assignedMemberId;

    public Trainer(String trainerId, String name, String phone, Specialization specialization) {
        this.trainerId        = trainerId;
        this.name             = name;
        this.phone            = phone;
        this.specialization   = specialization;
        this.assignedMemberId = "None";
    }

    public String         getTrainerId()        { return trainerId; }
    public String         getName()             { return name; }
    public String         getPhone()            { return phone; }
    public Specialization getSpecialization()   { return specialization; }
    public String         getAssignedMemberId() { return assignedMemberId; }

    public void setAssignedMemberId(String id) { this.assignedMemberId = id; }
    public void setPhone(String phone)          { this.phone = phone; }

    @Override
    public String toString() {
        return trainerId + "," + name + "," + phone + ","
             + specialization.name() + "," + assignedMemberId;
    }
}
