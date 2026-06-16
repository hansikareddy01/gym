package model;

import java.io.Serializable;

public class AttendanceRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private String memberId;
    private String memberName;
    private String date;
    private String time;

    public AttendanceRecord(String memberId, String memberName, String date, String time) {
        this.memberId   = memberId;
        this.memberName = memberName;
        this.date       = date;
        this.time       = time;
    }

    public String getMemberId()   { return memberId; }
    public String getMemberName() { return memberName; }
    public String getDate()       { return date; }
    public String getTime()       { return time; }

    @Override
    public String toString() {
        return memberId + "," + memberName + "," + date + "," + time;
    }
}
