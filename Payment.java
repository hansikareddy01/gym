package model;

import java.io.Serializable;

public class Payment implements Serializable {

    private static final long serialVersionUID = 1L;

    // Enum with constructor (Week 2)
    public enum PaymentMethod {
        CASH("Cash"), CARD("Card"), UPI("UPI");

        private final String display;

        PaymentMethod(String display) { this.display = display; }

        public String getDisplay() { return display; }

        @Override
        public String toString() { return display; }
    }

    private String        paymentId;
    private String        memberId;
    private String        memberName;
    private double        amount;
    private PaymentMethod method;
    private String        date;
    private String        planName;

    public Payment(String paymentId, String memberId, String memberName,
                   double amount, PaymentMethod method, String planName, String date) {
        this.paymentId  = paymentId;
        this.memberId   = memberId;
        this.memberName = memberName;
        this.amount     = amount;
        this.method     = method;
        this.planName   = planName;
        this.date       = date;
    }

    public String        getPaymentId()  { return paymentId; }
    public String        getMemberId()   { return memberId; }
    public String        getMemberName() { return memberName; }
    public double        getAmount()     { return amount; }
    public PaymentMethod getMethod()     { return method; }
    public String        getDate()       { return date; }
    public String        getPlanName()   { return planName; }

    @Override
    public String toString() {
        return paymentId + "," + memberId + "," + memberName + ","
             + amount + "," + method.name() + "," + planName + "," + date;
    }
}
