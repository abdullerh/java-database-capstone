# Smart Clinic Management System – Schema Design

The Smart Clinic stores data in two places:

- **MySQL** for core, structured data with clear relationships (patients, doctors, appointments, admins). These records need strong consistency, foreign keys and validation.
- **MongoDB** for flexible, document-style data (prescriptions). Prescriptions vary in shape, often contain lists (several medicines, refills, attachments), and may gain new fields over time.

---

## MySQL Database Design

### Table: admin
| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| username | VARCHAR(50) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |

- Stores the password as a hash (for example BCrypt), never as plain text, so 255 characters leaves room for the hash.
- The usernames must be unique so that each login is unambiguous.

### Table: doctors
| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR(100) | NOT NULL |
| specialty | VARCHAR(50) | NOT NULL |
| email | VARCHAR(100) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |
| phone | VARCHAR(15) | NOT NULL |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

- Doctors log in with their email, so it must be unique.
- Stores the phone number as a VARCHAR so it keeps leading zeros and the `+234` country code.

### Table: doctor_available_times
| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| doctor_id | BIGINT | NOT NULL, FOREIGN KEY → doctors(id) ON DELETE CASCADE |
| time_slot | VARCHAR(20) | NOT NULL (e.g. "09:00-10:00") |

- One doctor has many time slots, so the slots go in a separate table. This keeps the schema normalized instead of storing a list in a single column.
- If a doctor is deleted, their slots are deleted too.
- (UNIQUE on doctor_id + time_slot) – a doctor can't have the same slot listed twice.

### Table: patients
| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(100) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |
| phone | VARCHAR(15) | NOT NULL |
| address | VARCHAR(255) | NOT NULL |
| date_of_birth | DATE | NULL |
| gender | VARCHAR(10) | NULL |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

- The email is the patient's login, so it must be unique.
- Date of birth and gender are optional, so patients can sign up quickly.

### Table: appointments
| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| doctor_id | BIGINT | NOT NULL, FOREIGN KEY → doctors(id) |
| patient_id | BIGINT | NOT NULL, FOREIGN KEY → patients(id) |
| appointment_time | DATETIME | NOT NULL |
| status | INT | NOT NULL, DEFAULT 0 (0 = Scheduled, 1 = Completed, 2 = Cancelled) |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |

- Every appointment lasts one hour, so the end time is `appointment_time + 1 hour` and is worked out in the service layer rather than stored.
- (UNIQUE on doctor_id + appointment_time) – stops a doctor from being double-booked.
- Doctors and patients aren't hard-deleted while they have appointments (no cascade here), so the appointment history stays intact. They can be deactivated instead.
- Storing the status as an integer keeps queries simple and maps cleanly to a Java enum.

### Relationships
- One **doctor** has many **appointments** (1:N).
- One **patient** has many **appointments** (1:N).
- One **doctor** has many **available time slots** (1:N).
- Each **prescription** (in MongoDB) belongs to one **appointment** (linked by `appointmentId`).

---

## MongoDB Collection Design

### Collection: prescriptions

```json
{
  "_id": "ObjectId('6760a1f2c3b9e4a1d2f0b123')",
  "appointmentId": 51,
  "patientId": 12,
  "patientName": "Aisha Bello",
  "doctorId": 3,
  "doctorName": "Dr. Ibrahim Musa",
  "issuedAt": "2026-12-15T10:30:00Z",
  "medications": [
    {
      "name": "Amoxicillin",
      "dosage": "500mg",
      "frequency": "Every 8 hours",
      "durationDays": 7,
      "instructions": "Take after meals"
    },
    {
      "name": "Paracetamol",
      "dosage": "1g",
      "frequency": "As needed, max 4 times daily",
      "durationDays": 3,
      "instructions": "For fever or pain"
    }
  ],
  "doctorNotes": "Review in one week if symptoms persist.",
  "refills": {
    "allowed": 1,
    "used": 0
  },
  "pharmacy": {
    "name": "ABU Medical Centre Pharmacy",
    "location": "Samaru, Zaria"
  },
  "tags": ["antibiotic", "follow-up"],
  "status": "active"
}
```

**Design decisions:**
- **Why MongoDB?** One prescription can contain any number of medicines, each with its own fields. An embedded array (`medications`) stores the whole prescription as one document, so it can be read in a single query with no joins.
- **References, not copies.** `appointmentId`, `patientId` and `doctorId` are the MySQL IDs, which link the two databases. `patientName` and `doctorName` are also copied in on purpose, so the prescription can be shown without a MySQL lookup and keeps a record of the names as they were when it was issued.
- **Nested objects** (`refills`, `pharmacy`) group related fields, and new fields can be added later without a schema migration.
- **Indexes:** `appointmentId` and `patientId` should be indexed, because those are the most common lookups (for example, "all prescriptions for this patient").
- **Room to grow:** other collections such as `feedback` or `logs` can be added later in the same way. These are high-volume or loosely structured data that suit documents better than tables.
