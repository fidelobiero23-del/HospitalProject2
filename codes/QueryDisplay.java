package org.example;

public class QueryDisplay {
    public static void displayAllQueries() {
        System.out.println("\n==============================================");
        System.out.println("====== 6 DISTINCT SQL QUERIES TO BE EXECUTED ======");
        System.out.println("==============================================\n");

        System.out.println("--- Query 1: Detailed count of visits per patient ---");
        System.out.println(SqlQueryRepository.Q1_VISITS_PER_PATIENT_COUNT + "\n");

        System.out.println("--- Query 2: Average visits per age group (Derived) ---");
        System.out.println(SqlQueryRepository.Q2_AVERAGE_VISITS + "\n");

        System.out.println("--- Query 3: Most common conditions ---");
        System.out.println(SqlQueryRepository.Q3_TOP_CONDITIONS + "\n");

        System.out.println("--- Query 4: Severity distribution ---");
        System.out.println(SqlQueryRepository.Q4_SEVERITY_DISTRIBUTION + "\n");

        System.out.println("--- Query 5: Patient age distribution (Data for Histogram) ---");
        System.out.println(SqlQueryRepository.Q5_TOTAL_TREATMENT_COUNT + "\n");

        System.out.println("--- Query 6: Most-prescribed medications ---");
        System.out.println(SqlQueryRepository.Q6_TOP_MEDICATIONS);

        System.out.println("\n==============================================");
    }
}