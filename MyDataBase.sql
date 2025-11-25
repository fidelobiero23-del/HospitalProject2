DROP DATABASE IF EXISTS hospital_database;

CREATE DATABASE hospital_database;
USE hospital_database;
CREATE TABLE Patients (
    patient_id VARCHAR(40) PRIMARY KEY, 
    first_name VARCHAR(500) NOT NULL,
    last_name VARCHAR(500) NOT NULL,
    age INT,
    gender CHAR(1),
    city VARCHAR(50)
);

CREATE TABLE Visits (
    visit_id VARCHAR(50) PRIMARY KEY,
    patient_id VARCHAR(40) NOT NULL,
    doctor VARCHAR(100) NOT NULL,
    visit_date DATE NOT NULL,
    reason VARCHAR(100),
    
    FOREIGN KEY (patient_id) REFERENCES Patients(patient_id)
);

CREATE TABLE Diagnoses (
    diagnosis_id VARCHAR(50),
    visit_id VARCHAR(50) NOT NULL,
    condition_name VARCHAR(100),
    severity VARCHAR(100),
    
    FOREIGN KEY (visit_id) REFERENCES Visits(visit_id)
);

CREATE TABLE Treatments (
    treatment_id VARCHAR(10),
    diagnosis_id VARCHAR(10),                   
    medication VARCHAR(50) NOT NULL,
    dosage VARCHAR(50),
    duration VARCHAR(50)
);

SET SQL_SAFE_UPDATES = 0;
DELETE FROM diagnoses;
DELETE FROM visits;
DELETE FROM patients;
SET SQL_SAFE_UPDATES = 1;


SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE treatments;
TRUNCATE TABLE diagnoses;
TRUNCATE TABLE visits;
TRUNCATE TABLE patients;
SET FOREIGN_KEY_CHECKS =1;

SELECT
    severity,
    COUNT(diagnosis_id) AS Diagnosis_Count
FROM
    Diagnoses
GROUP BY
    severity
ORDER BY
    Diagnosis_Count DESC; 
    
 SELECT
    P.patient_id,
    COUNT(V.visit_id) AS total_visits
FROM Patients P
JOIN Visits V ON P.patient_id = V.patient_id
GROUP BY P.patient_id
ORDER BY total_visits DESC;

SELECT
    CASE
        WHEN age BETWEEN 0 AND 9 THEN '0-9'
    WHEN age BETWEEN 10 AND 19 THEN '10-19'
    WHEN age BETWEEN 20 AND 29 THEN '20-29'
    WHEN age BETWEEN 30 AND 39 THEN '30-39'
    WHEN age BETWEEN 40 AND 49 THEN '40-49'
    WHEN age BETWEEN 50 AND 59 THEN '50-59'
    WHEN age BETWEEN 60 AND 69 THEN '60-69'
    WHEN age BETWEEN 70 AND 79 THEN '70-79'
    WHEN age BETWEEN 80 AND 89 THEN '80-89'
    ELSE '90+'
    END AS age_group,
    AVG(T.total_visits) AS average_visits
FROM Patients P
JOIN (
    SELECT patient_id, COUNT(visit_id) AS total_visits
    FROM Visits
    GROUP BY patient_id
) T ON P.patient_id = T.patient_id
GROUP BY age_group
ORDER BY age_group;


SELECT
    severity,
    COUNT(*) AS severity_count
FROM Diagnoses
GROUP BY severity
ORDER BY severity_count DESC;

SELECT d.condition_name, COUNT(t.treatment_id) AS treatment_count
FROM treatments t
JOIN diagnoses d ON t.diagnosis_id = d.diagnosis_id
GROUP BY d.condition_name
ORDER BY treatment_count DESC
LIMIT 10;

SELECT
    age,
    COUNT(patient_id) AS patient_count
FROM Patients
GROUP BY age
ORDER BY age;