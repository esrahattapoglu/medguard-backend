# MedGuard — Intelligent Clinical Drug Safety System

A Spring Boot backend that detects dangerous drug interactions in real-time when prescriptions are written. Built with chemistry domain knowledge integrated into software engineering.

## Features

- **5-Layer Drug Interaction Engine**
    - Layer 1: Drug-Drug Interactions
    - Layer 2: Active Ingredient Duplication (overdose detection)
    - Layer 3: CYP450 Enzyme Analysis
    - Layer 4: Disease-Drug Contraindications
    - Layer 5: Herbal Supplement Interactions

- **JWT Authentication** — Role-based access (ADMIN, DOCTOR, PATIENT)
- **Patient Management** — Chronic diseases, herbal supplements, prescriptions
- **Doctor & Appointment Management**
- **Reporting Module** — Most prescribed drugs, doctor statistics, major interactions
- **DataLoader** — Auto-populates database on startup with real clinical data

## Tech Stack

- Java 17
- Spring Boot 3.5
- Spring Security (JWT)
- PostgreSQL
- JPA / Hibernate
- Lombok
- Maven

## Getting Started

### Prerequisites
- Java 17+
- PostgreSQL
- Maven

### Setup

1. Clone the repository
```bash
git clone https://github.com/esrahattapoglu/medguard.git
```

2. Create a PostgreSQL database and schema
```sql
CREATE DATABASE medguard;
CREATE SCHEMA medguard;
```

3. Update `application.properties`
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/medguard?currentSchema=medguard
spring.datasource.username=your_username
spring.datasource.password=your_password
```

4. Run the application
```bash
mvn spring-boot:run
```

The DataLoader will automatically populate the database with drugs, interactions, and clinical data on first startup.

## API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /auth/register | Register new user |
| POST | /auth/login | Login and get JWT token |

### Drugs
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /drugs | List all drugs |
| POST | /drugs | Add new drug |
| PATCH | /drugs/{id} | Update drug |
| DELETE | /drugs/{id} | Delete drug |

### Patients
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /patients | List all patients |
| POST | /patients | Add new patient |
| PATCH | /patients/{id}/diseases/{diseaseId} | Add disease to patient |
| PATCH | /patients/{id}/herbals/{herbalId} | Add herbal supplement to patient |

### Prescriptions
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /prescriptions | Create prescription (triggers 5-layer safety check) |
| GET | /prescriptions/patient/{patientId} | Get patient prescriptions |

### Reports
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /reports/most-prescribed | Most prescribed drugs |
| GET | /reports/doctors | Doctor prescription statistics |
| GET | /reports/major-interactions | All major drug interactions |

## Interaction Engine Example

When a prescription is created with Warfarin + Aspirin for a patient with Kidney Failure using St. Johns Wort:

```json
{
  "warnings": [
    {
      "severity": "MAJOR",
      "type": "DRUG_DRUG",
      "involved_drug": "Warfarin",
      "interacting_with": "Aspirin",
      "description": "Serious bleeding risk when combined",
      "mechanism": "Both inhibit platelet aggregation; additive anticoagulant effect"
    },
    {
      "severity": "MAJOR",
      "type": "HERBAL",
      "involved_drug": "Warfarin",
      "interacting_with": "St. Johns Wort",
      "description": "St. Johns Wort significantly reduces Warfarin effectiveness",
      "mechanism": "Induces CYP2C9 increasing Warfarin metabolism"
    }
  ]
}
```

## Data Sources

Drug interaction data sourced from:
- [DrugBank](https://www.drugbank.com)
- [Flockhart Table — Indiana University](https://drug-interactions.medicine.iu.edu)
- [Drugs.com](https://www.drugs.com)

## Author

**Esra Hattapoğlu**

Backend developer with a chemistry background.

[LinkedIn](https://linkedin.com/in/esrahattapoglu) | [GitHub](https://github.com/esrahattapoglu)