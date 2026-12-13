import java.time.*;

public class Employeer {
    String id, name, status;
    LocalTime timeIn, timeOut;

    public Employeer(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void timeIn() {
        timeIn = LocalTime.now();
    
        status = timeIn.isAfter(LocalTime.of(8, 0)) ? "Late" : "Present";
    }

    public void timeOut() {
        timeOut = LocalTime.now();
    }

    public double getHours() {
        if (timeIn == null || timeOut == null) return 0;
        return Duration.between(timeIn, timeOut).toMinutes() / 60.0;
    }

    public double getOT() {
        double h = getHours();
        return h > 8 ? h - 8 : 0; // Simplified OT
    }
}