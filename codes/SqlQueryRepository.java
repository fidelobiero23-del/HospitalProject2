package org.example;

public class SqlQueryRepository {
    // 1. Count of visits per patient
    public static final String Q1_VISITS_PER_PATIENT_COUNT =
            "SELECT p.patient_id, p.age, COUNT(v.visit_id) AS visit_count\n" +
                    "FROM Patients p JOIN Visits v ON p.patient_id = v.patient_id\n" +
                    "GROUP BY p.patient_id, p.age\n" +
                    "ORDER BY p.patient_id ASC;";

    // 2. Average visits per age group (Derived in Java from Q1 results)
    public static final String Q2_AVERAGE_VISITS =
            "Q2: Average Visits per Age Group is derived in Java using the results of Q1 (patient visits and age).";

    // 3. Most common conditions
    public static final String Q3_TOP_CONDITIONS =
            "SELECT condition_name, COUNT(*) AS count FROM diagnoses\n" +
                    "GROUP BY condition_name ORDER BY count DESC LIMIT 10;";

    // 4. Severity distribution
    public static final String Q4_SEVERITY_DISTRIBUTION =
            "SELECT severity, COUNT(*) AS count FROM diagnoses\n" +
                    "GROUP BY severity;";

    // 5. Treatment counts (Total number of treatment records)
    public static final String Q5_TOTAL_TREATMENT_COUNT =
            "SELECT COUNT(treatment_id) AS total_count FROM treatments;";

    // 6. Most-prescribed medications
    public static final String Q6_TOP_MEDICATIONS =
            "SELECT medication, COUNT(*) AS count\n" +
                    "FROM treatments\n" +
                    "GROUP BY medication\n" +
                    "ORDER BY count DESC\n" +
                    "LIMIT 10;";
}