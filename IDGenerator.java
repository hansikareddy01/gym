package util;

import java.util.concurrent.atomic.AtomicInteger;

public class IDGenerator {

    private static final AtomicInteger memberCounter  = new AtomicInteger(1000);
    private static final AtomicInteger paymentCounter = new AtomicInteger(5000);
    private static final AtomicInteger trainerCounter = new AtomicInteger(100);

    public static String nextMemberId()  { return "MEM" + memberCounter.incrementAndGet(); }
    public static String nextPaymentId() { return "PAY" + paymentCounter.incrementAndGet(); }
    public static String nextTrainerId() { return "TRN" + trainerCounter.incrementAndGet(); }
}
