package hospital;

import javax.swing.*;
import java.io.*;
import java.util.*;

public class HospitalService {

    public static void toggleTableColor() {
        HospitalData.showSeverityColors = !HospitalData.showSeverityColors;
        JOptionPane.showMessageDialog(null, "Table Severity Colors: " + (HospitalData.showSeverityColors ? "ON" : "OFF"));
    }

    public static void registerPatient() {
        JTextField nameF = new JTextField();
        JTextField ageF = new JTextField();
        JComboBox<String> disBox = new JComboBox<>(HospitalData.severityMap.keySet().toArray(new String[0]));
        Object[] msg = { "Name:", nameF, "Age:", ageF, "Disease:", disBox };

        if (JOptionPane.showConfirmDialog(null, msg, "Register", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String name = nameF.getText().trim();
            String ageStr = ageF.getText().trim();

            if (name.isEmpty() || ageStr.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Error: Name and Age cannot be empty.");
                return;
            }

            if (!name.matches("^[a-zA-Z][a-zA-Z0-9\\s]*$")) {
                JOptionPane.showMessageDialog(null, "Error: Name must start with an alphabet and contain no special symbols.");
                return;
            }

            if (HospitalData.currentPatients.containsKey(name.toLowerCase())) {
                JOptionPane.showMessageDialog(null, "Error: Patient '" + name + "' is already registered.\nPlease use a unique name.");
                return;
            }

            try {
                int age = Integer.parseInt(ageStr);
                if (age < 0 || age > 120) {
                    JOptionPane.showMessageDialog(null, "Error: Please enter a valid age (0-120).");
                    return;
                }
                String dis = (String) disBox.getSelectedItem();
                int sev = HospitalData.severityMap.get(dis);
                Department dept = (sev >= 8) ? Department.ICU : (sev >= 4 ? Department.ER : Department.OPD);

                if (HospitalData.bedMap.get(dept) > 0) {
                    Patient p = new Patient(name, age, dis, HospitalData.doctorSpecialtyMap.get(dis), sev);
                    p.department = dept;

                    HospitalData.bedMap.put(dept, HospitalData.bedMap.get(dept) - 1);
                    HospitalData.currentPatients.put(name.toLowerCase(), p);
                    HospitalData.queues.get(dept).add(p);
                    HospitalData.dailyAdmissions++;

                    HospitalData.undoStack.push(() -> {
                        HospitalData.currentPatients.remove(name.toLowerCase());
                        HospitalData.queues.get(dept).remove(p);
                        incrementBedSafe(dept);
                        HospitalData.dailyAdmissions--;
                        AuditLogger.log("Undo: Removed " + name);
                    });
                    AuditLogger.log("Registered: " + name);
                } else {
                    JOptionPane.showMessageDialog(null, "Error: " + dept + " ward is FULL! (Max Limit Reached)");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error: Age must be a number.");
            }
        }
    }

    public static void treatNext() {
        Department[] priority = { Department.ICU, Department.ER, Department.OPD };
        Patient target = null;
        Department dept = null;
        for (Department d : priority) {
            if (!HospitalData.queues.get(d).isEmpty()) {
                target = HospitalData.queues.get(d).poll();
                dept = d;
                break;
            }
        }
        if (target != null) {
            double bill = HospitalData.priceMap.get(target.disease) + (dept == Department.ICU ? 1500 : 500);
            String med = HospitalData.medicineMap.get(target.disease);
            HospitalData.totalRevenue += bill;

            incrementBedSafe(dept);

            HospitalData.currentPatients.remove(target.name.toLowerCase());
            TreatmentRecord rec = new TreatmentRecord(target, med, bill);
            HospitalData.history.add(rec);
            HospitalData.dailyTreatments++;

            final Patient pRef = target;
            final Department dRef = dept;
            final double bRef = bill;
            final TreatmentRecord recRef = rec;

            HospitalData.undoStack.push(() -> {
                HospitalData.totalRevenue -= bRef;
                HospitalData.history.remove(recRef);
                if (HospitalData.bedMap.get(dRef) > 0) {
                    HospitalData.bedMap.put(dRef, HospitalData.bedMap.get(dRef) - 1);
                    HospitalData.currentPatients.put(pRef.name.toLowerCase(), pRef);
                    HospitalData.queues.get(dRef).add(pRef);
                    HospitalData.dailyTreatments--;
                    AuditLogger.log("Undo: Re-admitted " + pRef.name);
                } else {
                    JOptionPane.showMessageDialog(null, "Undo Failed: Bed unavailable.");
                }
            });

            JOptionPane.showMessageDialog(null, "Treated: " + target.name + "\nBill: $" + bill);
            AuditLogger.log("Treated: " + target.name);
        } else {
            JOptionPane.showMessageDialog(null, "No patients in queue!");
        }
    }

    private static void incrementBedSafe(Department d) {
        int current = HospitalData.bedMap.get(d);
        int max = HospitalData.getMaxBeds(d);
        if (current < max) {
            HospitalData.bedMap.put(d, current + 1);
        }
    }

    public static void fastTrackICU() {
        List<String> criticalDiseases = Arrays.asList("Heart Problem", "Brain Issue", "Cancer");
        List<String> newlyMoved = new ArrayList<>();
        List<String> alreadyInICU = new ArrayList<>();
        boolean anyCriticalInSystem = false;

        for (Patient p : HospitalData.currentPatients.values()) {
            if (criticalDiseases.contains(p.disease) || p.getEffectiveSeverity() >= 8) {
                anyCriticalInSystem = true;
                if (p.department == Department.ICU) {
                    alreadyInICU.add(p.name);
                } else {
                    if (HospitalData.bedMap.get(Department.ICU) > 0) {
                        HospitalData.queues.get(p.department).remove(p);
                        incrementBedSafe(p.department);

                        p.department = Department.ICU;
                        HospitalData.bedMap.put(Department.ICU, HospitalData.bedMap.get(Department.ICU) - 1);
                        HospitalData.queues.get(Department.ICU).add(p);
                        newlyMoved.add(p.name);
                    }
                }
            }
        }

        if (!anyCriticalInSystem) {
            JOptionPane.showMessageDialog(null, "No critical patients found in system.");
        } else if (newlyMoved.isEmpty() && !alreadyInICU.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Critical patients already in ICU: " + alreadyInICU);
        } else if (!newlyMoved.isEmpty()) {
            String names = String.join(", ", newlyMoved);
            JOptionPane.showMessageDialog(null, "Successfully moved to ICU: " + names);
            AuditLogger.log("Fast-Tracked: " + names);
        } else {
            JOptionPane.showMessageDialog(null, "ICU is FULL! Cannot shift critical patients.");
        }
    }

    public static void emergencyOverride() {
        String name = JOptionPane.showInputDialog("Enter Patient Name for Emergency ICU Transfer:");
        if (name == null || name.trim().isEmpty()) return;

        Patient p = HospitalData.currentPatients.get(name.trim().toLowerCase());
        if (p == null) {
            JOptionPane.showMessageDialog(null, "Error: Patient not found!");
            return;
        }
        if (p.department == Department.ICU) {
            JOptionPane.showMessageDialog(null, "Info: Patient is already in ICU.");
            return;
        }

        if (HospitalData.bedMap.get(Department.ICU) > 0) {
            HospitalData.queues.get(p.department).remove(p);
            incrementBedSafe(p.department);

            p.department = Department.ICU;
            p.emergencyOverride = true;
            p.baseSeverity = 10;

            HospitalData.bedMap.put(Department.ICU, HospitalData.bedMap.get(Department.ICU) - 1);
            HospitalData.queues.get(Department.ICU).add(p);

            JOptionPane.showMessageDialog(null, p.name + " successfully moved to ICU (Critical Override).");
            AuditLogger.log("Override: " + p.name + " (Severity set to 10)");
        } else {
            JOptionPane.showMessageDialog(null, "ICU is FULL! Cannot perform emergency override.");
        }
    }

    public static void updateDiagnosis() {
        String name = JOptionPane.showInputDialog("Enter Name:");
        if (name == null || name.trim().isEmpty()) return;

        Patient p = HospitalData.currentPatients.get(name.trim().toLowerCase());
        if (p == null) {
            JOptionPane.showMessageDialog(null, "Error: Patient not found.");
            return;
        }
        String[] diseases = HospitalData.severityMap.keySet().toArray(new String[0]);
        String newDis = (String) JOptionPane.showInputDialog(null, "New Disease", "Update",
                JOptionPane.QUESTION_MESSAGE, null, diseases, p.disease);

        if (newDis != null) {
            if (p.disease.equals(newDis)) {
                JOptionPane.showMessageDialog(null, "No Change: Patient already has " + newDis);
                return;
            }
            int newSev = HospitalData.severityMap.get(newDis);
            Department newDept = (newSev >= 8) ? Department.ICU : (newSev >= 4 ? Department.ER : Department.OPD);

            if (newDept != p.department) {
                if (HospitalData.bedMap.get(newDept) > 0) {
                    HospitalData.queues.get(p.department).remove(p);
                    incrementBedSafe(p.department);

                    p.department = newDept;
                    HospitalData.bedMap.put(newDept, HospitalData.bedMap.get(newDept) - 1);
                } else {
                    JOptionPane.showMessageDialog(null, "Error: Target ward (" + newDept + ") is full.");
                    return;
                }
            } else {
                HospitalData.queues.get(p.department).remove(p);
            }
            p.disease = newDis;
            p.baseSeverity = newSev;
            p.specialty = HospitalData.doctorSpecialtyMap.get(newDis);
            HospitalData.queues.get(p.department).add(p);

            AuditLogger.log("Diagnosis Updated: " + p.name);
            String newCat = (newSev >= 8) ? "CRITICAL" : (newSev >= 4) ? "MODERATE" : "NORMAL";
            JOptionPane.showMessageDialog(null, "Diagnosis Updated!\nNew Severity: " + newSev + "\nNew Category: " + newCat);
        }
    }

    public static void generateRandom() {
        int totalCapacity = HospitalData.MAX_OPD + HospitalData.MAX_ER + HospitalData.MAX_ICU;
        String in = JOptionPane.showInputDialog("Count (Max " + totalCapacity + "):");
        if (in == null) return;
        try {
            int count = Integer.parseInt(in);
            if (count <= 0) {
                JOptionPane.showMessageDialog(null, "Count must be positive.");
                return;
            }
            if (count > totalCapacity) {
                JOptionPane.showMessageDialog(null, "Too many! Limit is " + totalCapacity + " to prevent overload.");
                return;
            }

            String[] names = { "Ali", "Sara", "Zara", "Bilal", "Ahmed", "Hina", "Omar", "Sana" };
            Random r = new Random();
            String[] diseases = HospitalData.severityMap.keySet().toArray(new String[0]);

            int added = 0;
            for (int i = 0; i < count; i++) {
                String d = diseases[r.nextInt(diseases.length)];
                int sev = HospitalData.severityMap.get(d);
                Department dept = (sev >= 8) ? Department.ICU : (sev >= 4 ? Department.ER : Department.OPD);

                if (HospitalData.bedMap.get(dept) > 0) {
                    String baseName = names[r.nextInt(names.length)];
                    String uniqueName = baseName + "-" + (r.nextInt(9000) + 1000);
                    Patient p = new Patient(uniqueName, 20 + r.nextInt(50), d, HospitalData.doctorSpecialtyMap.get(d), sev);
                    p.department = dept;
                    HospitalData.bedMap.put(dept, HospitalData.bedMap.get(dept) - 1);
                    HospitalData.currentPatients.put(uniqueName.toLowerCase(), p);
                    HospitalData.queues.get(dept).add(p);
                    HospitalData.dailyAdmissions++;
                    added++;
                }
            }
            if(added < count) {
                JOptionPane.showMessageDialog(null, "Added " + added + " patients. (Some wards became full)");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Invalid number.");
        }
    }

    public static void searchPatient() {
        String name = JOptionPane.showInputDialog("Enter Name:");
        if (name == null || name.trim().isEmpty()) return;
        Patient p = HospitalData.currentPatients.get(name.trim().toLowerCase());
        if (p != null)
            JOptionPane.showMessageDialog(null, "Found: " + p.name + "\nDept: " + p.department);
        else
            JOptionPane.showMessageDialog(null, "Not Found");
    }

    public static void searchDisease() {
        String d = JOptionPane.showInputDialog("Enter Disease to Search:");
        if (d == null || d.trim().isEmpty()) return;
        StringBuilder sb = new StringBuilder("Patients with " + d + ":\n");
        boolean found = false;
        for (Patient p : HospitalData.currentPatients.values()) {
            if (p.disease.equalsIgnoreCase(d.trim())) {
                sb.append("- ").append(p.name).append(" (").append(p.department).append(")\n");
                found = true;
            }
        }
        JOptionPane.showMessageDialog(null, found ? sb.toString() : "No patients found with " + d);
    }

    public static void statistics() {
        String sb = "=== GENERAL STATISTICS ===\n" + "Total Patients Waiting: " + HospitalData.currentPatients.size() + "\n" +
                "Total Treated: " + HospitalData.history.size() + "\n";
        JOptionPane.showMessageDialog(null, sb);
    }

    public static void showDeptSummary() {
        int opdMax = HospitalData.MAX_OPD;
        int erMax = HospitalData.MAX_ER;
        int icuMax = HospitalData.MAX_ICU;

        int opdEmpty = HospitalData.bedMap.get(Department.OPD);
        int erEmpty = HospitalData.bedMap.get(Department.ER);
        int icuEmpty = HospitalData.bedMap.get(Department.ICU);

        String msg = "--- DEPARTMENT SUMMARY ---\n\n" +
                "OPD: " + (opdMax - opdEmpty) + "/" + opdMax + " Used | " + opdEmpty + " Empty\n" +
                "ER: " + (erMax - erEmpty) + "/" + erMax + " Used | " + erEmpty + " Empty\n" +
                "ICU: " + (icuMax - icuEmpty) + "/" + icuMax + " Used | " + icuEmpty + " Empty";
        JOptionPane.showMessageDialog(null, msg);
    }

    public static void showDoctorList() {
        Map<String, Integer> docCount = new HashMap<>();
        for (Patient p : HospitalData.currentPatients.values()) {
            docCount.put(p.specialty, docCount.getOrDefault(p.specialty, 0) + 1);
        }
        StringBuilder sb = new StringBuilder("Active Patients per Doctor:\n");
        docCount.forEach((k, v) -> sb.append(k).append(": ").append(v).append("\n"));
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    public static void showHistory() {
        StringBuilder sb = new StringBuilder("=== HISTORY ===\n");
        for (TreatmentRecord r : HospitalData.history) sb.append(r).append("\n");
        JOptionPane.showMessageDialog(null, new JScrollPane(new JTextArea(sb.toString(), 15, 40)));
    }

    public static void showAudit() {
        StringBuilder sb = new StringBuilder("=== AUDIT LOG ===\n");
        for (String s : AuditLogger.getLog()) sb.append(s).append("\n");
        JOptionPane.showMessageDialog(null, new JScrollPane(new JTextArea(sb.toString(), 15, 50)));
    }

    public static void promptSort() {
        String[] options = { "Severity (Critical First)", "Time Arrival (FCFS)" };
        int choice = JOptionPane.showOptionDialog(null, "Select Sorting Method:", "Sort Patients",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            HospitalData.sortBySeverity = true;
            JOptionPane.showMessageDialog(null, "Sorting by Severity.");
        } else if (choice == 1) {
            HospitalData.sortBySeverity = false;
            JOptionPane.showMessageDialog(null, "Sorting by Arrival Time.");
        }
    }

    public static void undoLast() {
        if (!HospitalData.undoStack.isEmpty()) {
            HospitalData.undoStack.pop().run();
            AuditLogger.log("Undo performed.");
            JOptionPane.showMessageDialog(null, "Last action undone.");
        } else {
            JOptionPane.showMessageDialog(null, "Nothing to undo.");
        }
    }

    public static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("hospital_data.dat"))) {
            oos.writeObject(HospitalData.currentPatients);
            oos.writeObject(HospitalData.history);
            oos.writeObject(HospitalData.bedMap);
            oos.writeDouble(HospitalData.totalRevenue);
            JOptionPane.showMessageDialog(null, "Saved!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error Saving");
        }
    }

    @SuppressWarnings("unchecked")
    public static void loadData() {
        File f = new File("hospital_data.dat");
        if (!f.exists()) {
            JOptionPane.showMessageDialog(null, "No saved data found.");
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            HospitalData.currentPatients = (Map<String, Patient>) ois.readObject();
            HospitalData.history = (List<TreatmentRecord>) ois.readObject();
            HospitalData.bedMap = (Map<Department, Integer>) ois.readObject();
            HospitalData.totalRevenue = ois.readDouble();
            HospitalData.queues.forEach((k, v) -> v.clear());
            for (Patient p : HospitalData.currentPatients.values())
                HospitalData.queues.get(p.department).add(p);
            HospitalData.dailyAdmissions = HospitalData.currentPatients.size();
            HospitalData.dailyTreatments = HospitalData.history.size();
            JOptionPane.showMessageDialog(null, "Loaded!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error Loading");
        }
    }

    public static void exportCSV() {
        try (FileWriter fw = new FileWriter("history.csv")) {
            fw.write("Name,Disease,Med,Bill,Date\n");
            for (TreatmentRecord r : HospitalData.history)
                fw.write(r.toCSV() + "\n");
            JOptionPane.showMessageDialog(null, "Exported!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Export Failed");
        }
    }
}