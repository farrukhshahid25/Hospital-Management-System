package hospital;

import java.io.Serial;
import java.io.Serializable;

// One patient admitted in the hospital.
// Serializable so the patient can be saved in the .dat file.
public class Patient implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public String name;
    public int age;
    public String disease;
    public String specialty;        // doctor specialty for this disease
    public int baseSeverity;        // 1 to 10, decided by the disease
    public Department department;
    public boolean emergencyOverride;
    public long arrivalTime;        // used for FCFS sorting

    public Patient(String name, int age, String disease, String specialty, int severity) {
        this.name = name;
        this.age = age;
        this.disease = disease;
        this.specialty = specialty;
        this.baseSeverity = severity;
        this.emergencyOverride = false;
        this.arrivalTime = System.currentTimeMillis();
    }

    // Emergency patients are always treated as most critical.
    public int getEffectiveSeverity() {
        if (emergencyOverride) {
            return 10;
        }
        return baseSeverity;
    }

    public String getCategory() {
        int sev = getEffectiveSeverity();
        if (sev >= 8) return "CRITICAL";
        if (sev >= 4) return "MODERATE";
        return "NORMAL";
    }

    @Override
    public String toString() {
        return name + " (" + disease + ", " + department + ")";
    }
}
