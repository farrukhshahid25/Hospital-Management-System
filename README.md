# 🏥 Hospital Management System

A Java-based desktop application built to simulate and manage hospital workflows, patient queues, and department capacities. Developed as a collaborative project, this system focuses on efficient data structures, exception handling, and persistent data storage.

## ✨ Core Features

* 🩺 **Patient Registration & Wards:** Checks the patient's disease severity and automatically assigns them to the correct ward (OPD, ER, or ICU).
* 🚨 **Emergency Override:** If a patient is critical, the system skips the regular waiting line and moves them directly to the ICU.
* 🛏️ **Bed Limit Checker:** Keeps a live count of available beds in each department to make sure no ward gets overloaded.
* ↩️ **Undo Feature (Using Stacks):** Implemented the `Stack` data structure to let users easily undo the last patient entry or treatment if they made a mistake.
* 💾 **Save & Load (File I/O):** Uses Java Serialization to save all hospital data into `.dat` files, so no records are lost when the app closes.
* 📊 **CSV Export & Audit Logs:** Automatically generates a `.csv` file for patient bills and keeps a simple text log of all actions performed in the app.
* 🔍 **Searching & Queue Sorting:** Search for patients by name or disease, and sort the waiting lists either by "First Come First Serve" (FCFS) or by who is the most critical.

## 🛠️ Tech Stack

* **Language:** Core Java ☕
* **GUI Interface:** Java Swing 🖥️
* **Concepts Applied:** Object-Oriented Programming (OOP), Data Structures (Queues, Stacks, HashMaps), Exception Handling, and File I/O.

## 🚀 How to Run

1. Clone this repository to your local machine:
   ```bash
   git clone [https://github.com/farrukhshahid25/Hospital-Management-System.git](https://github.com/farrukhshahid25/Hospital-Management-System.git)
   ```
2. Open the folder and compile all the files:
   ```bash
   javac -d out *.java
   ```
3. Run the program:
   ```bash
   java -cp out hospital.Main
   ```

You need Java 17 or newer. No database is needed, data is saved in a local
`hospital_data.dat` file when you press Save Data.

## Project Files

* `Main.java` - starting point of the program
* `HospitalGUI.java` - main window, buttons and patient table
* `HospitalService.java` - register, treat, search, undo, save and load
* `HospitalData.java` - patients, queues, beds and disease information
* `Patient.java` - one admitted patient
* `TreatmentRecord.java` - record of a treated patient
* `Department.java` - the three wards, OPD, ER and ICU
* `AuditLogger.java` - simple log of every action
* `Utils.java` - small helper methods
