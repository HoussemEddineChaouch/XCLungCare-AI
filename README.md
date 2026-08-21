<div align="center">

# XCLungCare-AI

**AI-Assisted Chest X-Ray Radiology Platform**

XCLungCare-AI is a full-stack clinical workflow application that helps doctors upload chest X-rays, get an AI-generated pneumonia prediction, receive a plain-language AI explanation of the findings, and produce a validated, exportable diagnostic report.

[![Java](https://img.shields.io/badge/Java-17%2B-007396?logo=openjdk&logoColor=white)](#tech-stack)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?logo=springboot&logoColor=white)](#tech-stack)
[![Python](https://img.shields.io/badge/Python-3.10%2B-3776AB?logo=python&logoColor=white)](#tech-stack)
[![Flask](https://img.shields.io/badge/Flask-000000?logo=flask&logoColor=white)](#tech-stack)
[![TensorFlow](https://img.shields.io/badge/TensorFlow-FF6F00?logo=tensorflow&logoColor=white)](#model-training)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)](#1-database)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](#license)
[![Status](https://img.shields.io/badge/status-active-success.svg)](#roadmap-ideas)

</div>

---

The project is split into two services:

1. **`java-app` (Spring Boot)** - the doctor-facing web application: authentication, patient records, scan management, report generation/PDF export, and dashboard KPIs.
2. **`ai-server` (Flask)** - a lightweight Python microservice that serves a trained MobileNetV2 model and returns a `PNEUMONIA` / `NORMAL` prediction with a confidence score.

> ⚠️ **Disclaimer:** XCLungCare-AI is a decision-support tool only. The AI prediction and generated explanation are not a medical diagnosis. Final diagnosis remains the responsibility of the signing physician.

---

## Table of Contents

- [Architecture](#architecture)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
  - [1. Database](#1-database)
  - [2. Flask AI Service](#2-flask-ai-service)
  - [3. Spring Boot Application](#3-spring-boot-application)
- [Model Training](#model-training)
- [Configuration](#configuration)
- [API Overview](#api-overview)
- [Security Notes](#security-notes)
- [Roadmap Ideas](#roadmap-ideas)
- [License](#license)

---

## Architecture

```mermaid
flowchart TB
    Doctor["Doctor<br/>(Browser)"]

    subgraph JavaApp["java-app - Spring Boot (port 8083)"]
        Auth["AuthController<br/>/login /register"]
        Dashboard["DashboardController<br/>/dashboard"]
        Patients["PatientController<br/>/patients"]
        Scans["ScanController<br/>/scans/upload · /explain · /validate"]
        Reports["ReportController<br/>/reports · PDF export"]
        DB[("MySQL<br/>xclungcare_db")]
    end

    subgraph AiServer["ai-server - Flask (port 5000)"]
        Predict["/predict<br/>MobileNetV2 CNN"]
        Health["/health"]
    end

    OpenRouter["OpenRouter API<br/>(LLM explanation, multi-model fallback)"]

    Doctor -->|"HTTP / Thymeleaf views"| Auth
    Doctor --> Dashboard
    Doctor --> Patients
    Doctor -->|"upload X-ray"| Scans
    Doctor --> Reports

    Auth --> DB
    Dashboard --> DB
    Patients --> DB
    Scans --> DB
    Reports --> DB

    Scans -->|"POST image<br/>multipart/form-data"| Predict
    Predict -->|"prediction + confidence"| Scans

    Scans -->|"POST /explain"| OpenRouter
    OpenRouter -->|"plain-language explanation"| Scans

    Reports -->|"embed X-ray + generate PDF"| Doctor
```

**Typical flow:**

1. Doctor logs in and uploads a chest X-ray for a patient.
2. Spring Boot saves the image to disk and forwards it to the Flask `/predict` endpoint.
3. Flask preprocesses the image and runs it through the trained CNN, returning `prediction` + `confidence`.
4. The scan is persisted with status `ANALYZED`.
5. The doctor can request an AI-generated explanation (via OpenRouter/LLM) and assign disease tags.
6. The doctor validates the scan with notes and a final diagnosis, creating a `DiagnosisReport`.
7. The report can be exported as a PDF with the embedded X-ray image.

---

## Features

- Doctor registration & login (Spring Security, BCrypt password hashing)
- Patient management (create, edit, search, delete)
- X-ray upload with automatic AI prediction (pneumonia vs. normal + confidence score)
- On-demand AI-generated plain-language explanation of the finding (LLM via OpenRouter, with multi-model fallback and rate-limit retry)
- Disease tagging (Pneumonia, Normal, Viral Infection, Pleural Effusion, Cardiomegaly, Atelectasis, Consolidation)
- Scan validation workflow producing a formal `DiagnosisReport`
- One-click PDF export of the report with the embedded X-ray image
- Dashboard with KPIs: total patients, total scans, pneumonia rate, scans today
- Doctor profile/settings management

---

## Tech Stack

**Web-app (`java-app`)**

- Java, Spring Boot
- Spring Security (form login, BCrypt)
- Spring Data JPA / Hibernate
- MySQL
- Thymeleaf (server-rendered views)
- Lombok
- OpenPDF (`com.lowagie`) for PDF report generation
- RestTemplate for service-to-service calls

**AI Microservice (`ai-server`)**

- Python, Flask
- TensorFlow / Keras
- Pillow, NumPy

**Model Training**

- TensorFlow/Keras, MobileNetV2 (transfer learning, ImageNet weights, frozen base)
- Dataset: [Chest X-Ray Images (Pneumonia)](https://www.kaggle.com/datasets/paultimothymooney/chest-xray-pneumonia) via Kaggle API
- Trained on Google Colab

**External AI**

- OpenRouter API, cycling through free LLM models (with retry/backoff on rate limiting) to generate a clinical-style explanation of each AI result

---

## Project Structure

```
XCLungCare-AI/
├── ai-server/                       # Flask microservice
│   ├── venv/                        # Python virtual environment (gitignored)
│   ├── .gitignore
│   ├── app.py                       # /predict, /health endpoints
│   ├── pneumonia_model.h5           # trained model
│   ├── Pneumonia_Xray_CNN.ipynb     # training notebook (dataset, MobileNetV2, eval)
│   └── requirements.txt
│
└── java-app/                        # Spring Boot application
    ├── .idea/
    ├── .mvn/
    ├── src/
    │   └── main/
    │       └── java/com/medscan/radiologie/
    │           ├── controller/      # Auth, Dashboard, Patient, Scan, Report, Settings
    │           ├── dao/             # Spring Data JPA repositories
    │           ├── entities/        # Doctor, Patient, XRayScan, DiagnosisReport, DiseaseTag
    │           ├── security/        # CustomUserDetailsService, SecurityConfig
    │           ├── service/         # Business logic + Flask/OpenRouter clients
    │           └── RadiologieApplication.java
    ├── target/
    ├── .gitattributes
    ├── .gitignore
    ├── HELP.md
    ├── mvnw
    ├── mvnw.cmd
    ├── pom.xml
    └── LICENSE
```

---

## Prerequisites

- Java 17+ and Maven
- Python 3.10+
- MySQL 8+
- A Kaggle account + API token (only needed if you want to retrain the model)
- An OpenRouter API key (for AI-generated explanations)

---

## Setup & Installation

### 1. Database

Create a MySQL database (or let Spring Boot auto-create it):

```sql
CREATE DATABASE xclungcare_db;
```

Update `src/main/resources/application.properties` with your own credentials (see [Security Notes](#security-notes) — **do not use the defaults from this repo**).

### 2. Flask AI Service

```bash
cd ai-service
python -m venv venv
source venv/bin/activate        # Windows: venv\Scripts\activate
pip install -r requirements.txt

# Place your trained model at ai-service/pneumonia_model.h5
python app.py
```

The service starts on `http://localhost:5000`. Verify it's running:

```bash
curl http://localhost:5000/health
```

Test a prediction:

```bash
curl -X POST http://localhost:5000/predict \
  -F "file=@/path/to/xray.jpg"
```

### 3. Spring Boot Application

```bash
cd java-app
mvn clean install
mvn spring-boot:run
```

The app starts on `http://localhost:8083`. Register a doctor account at `/register`, then log in at `/login`.

> Make sure the Flask service is running first — scan uploads will fail gracefully (status `UNKNOWN`, confidence `0`) if it's unreachable, but predictions obviously require it.

---

## Model Training

The training pipeline (Colab-friendly):

1. Downloads the **Chest X-Ray Images (Pneumonia)** dataset from Kaggle.
2. Builds train/val/test generators with light augmentation (rotation, zoom, horizontal flip) on the training set.
3. Uses **MobileNetV2** (ImageNet weights, frozen) as a feature extractor, topped with global average pooling, a dense layer, dropout, and a sigmoid output.
4. Trains with early stopping and checkpointing on validation accuracy.
5. Evaluates on the held-out test set (accuracy, AUC, loss) and visualizes predictions on sample images.
6. Exports the model in both `.keras` and `.h5` formats - the Flask service expects the `.h5` file.

> **Note:** If you retrain, use your own Kaggle API token via an environment variable rather than hardcoding it in the notebook.

---

## Configuration

The Spring Boot app expects the following properties (in `application.properties` or, preferably, environment variables / a secrets manager):

| Property                                  | Description                                      |
| ----------------------------------------- | ------------------------------------------------ |
| `spring.datasource.url`                   | MySQL JDBC URL                                   |
| `spring.datasource.username` / `password` | DB credentials                                   |
| `app.upload.dir`                          | Directory where uploaded X-ray images are stored |
| `app.flask.url`                           | URL of the Flask `/predict` endpoint             |
| `app.openrouter.api-key`                  | OpenRouter API key used to generate explanations |

---

## API Overview

### Flask AI Service

| Method | Endpoint   | Description                                                                                         |
| ------ | ---------- | --------------------------------------------------------------------------------------------------- |
| `POST` | `/predict` | Multipart form, key `file`. Returns `{ "prediction": "PNEUMONIA"\|"NORMAL", "confidence": number }` |
| `GET`  | `/health`  | Basic health check                                                                                  |

### Spring Boot (selected routes)

| Method     | Endpoint                                            | Description                                 |
| ---------- | --------------------------------------------------- | ------------------------------------------- |
| `GET/POST` | `/register`, `/login`                               | Doctor auth                                 |
| `GET`      | `/dashboard`                                        | KPI dashboard                               |
| `GET/POST` | `/patients`, `/patients/new`, `/patients/edit/{id}` | Patient CRUD                                |
| `POST`     | `/scans/upload`                                     | Upload X-ray → runs AI prediction           |
| `GET`      | `/scans/{id}`                                       | View scan detail                            |
| `POST`     | `/scans/{id}/explain`                               | Generate AI explanation of the result       |
| `POST`     | `/scans/validate/{id}`                              | Validate scan → creates a `DiagnosisReport` |
| `GET`      | `/reports`                                          | List reports                                |
| `GET`      | `/reports/pdf/{id}`                                 | Download report as PDF                      |
| `GET/POST` | `/settings`                                         | Doctor profile settings                     |

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
