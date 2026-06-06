package hospital;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

public class TreatmentRecord implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public String name;
    public String disease;
    public String med;
    public double bill;
    public long timestamp;

    public TreatmentRecord(Patient p, String med, double bill) {
        this.name = p.name;
        this.disease = p.disease;
        this.med = med;
        this.bill = bill;
        this.timestamp = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | Bill: $%.2f",
                Utils.formatDate(timestamp), name, disease, bill);
    }

    public String toCSV() {
        return name + "," + disease + "," + med + "," + bill + "," + new Date(timestamp);
    }
}