package hospital;

import java.util.*;

// All the data of the hospital in one place.
// Maps are used so disease information can be found quickly by name.
public class HospitalData {

    // bed capacity of every ward
    public static final int MAX_OPD = 20;
    public static final int MAX_ER = 12;
    public static final int MAX_ICU = 8;

    public static Map<String, Patient> currentPatients = new LinkedHashMap<>();
    public static List<TreatmentRecord> history = new ArrayList<>();
    public static Map<Department, Queue<Patient>> queues = new EnumMap<>(Department.class);
    public static Map<Department, Integer> bedMap = new EnumMap<>(Department.class);

    // stack for the undo feature, last action is undone first
    public static Stack<Runnable> undoStack = new Stack<>();

    public static Map<String, Integer> severityMap = new LinkedHashMap<>();
    public static Map<String, String> doctorSpecialtyMap = new HashMap<>();
    public static Map<String, Double> priceMap = new HashMap<>();
    public static Map<String, String> medicineMap = new HashMap<>();

    public static double totalRevenue = 0;
    public static int dailyAdmissions = 0;
    public static int dailyTreatments = 0;
    public static boolean showSeverityColors = true;
    public static boolean sortBySeverity = true;

    static {
        for (Department d : Department.values()) {
            queues.put(d, new LinkedList<>());
        }
        bedMap.put(Department.OPD, MAX_OPD);
        bedMap.put(Department.ER, MAX_ER);
        bedMap.put(Department.ICU, MAX_ICU);

        // disease, severity, doctor specialty, treatment price, medicine
        addDisease("Cold",          1,  "General Physician", 500,  "Paracetamol");
        addDisease("Fever",         2,  "General Physician", 800,  "Panadol");
        addDisease("Flu",           3,  "General Physician", 1000, "Anti Flu");
        addDisease("Diabetes",      4,  "Endocrinologist",   2500, "Insulin");
        addDisease("Fracture",      5,  "Orthopedic",        6000, "Pain Killer");
        addDisease("Infection",     5,  "General Physician", 3000, "Antibiotics");
        addDisease("Asthma",        6,  "Pulmonologist",     4000, "Inhaler");
        addDisease("Cancer",        9,  "Oncologist",        25000,"Chemotherapy");
        addDisease("Heart Problem", 9,  "Cardiologist",      20000,"Aspirin");
        addDisease("Brain Issue",   10, "Neurologist",       30000,"Neuro Care");
    }

    private static void addDisease(String name, int severity, String doctor,
                                   double price, String medicine) {
        severityMap.put(name, severity);
        doctorSpecialtyMap.put(name, doctor);
        priceMap.put(name, price);
        medicineMap.put(name, medicine);
    }

    public static int getMaxBeds(Department d) {
        if (d == Department.OPD) return MAX_OPD;
        if (d == Department.ER) return MAX_ER;
        return MAX_ICU;
    }
}
