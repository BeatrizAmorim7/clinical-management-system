# Clinical Management System (GPC + GLM)

Django web application that integrates two healthcare subsystems. **GPC** (*Gestão de Prestação de Cuidados*, care delivery management) handles patients, healthcare professionals, appointments, nursing procedures and prescriptions. **GLM** (*Gestão Logística de Medicamentos*, medication logistics management) handles suppliers, medications and stock.

When a doctor records an appointment, the system can issue a prescription. When a pharmacist dispenses that prescription, the medication stock is automatically reduced in GLM.

Developed for the Distributed Applications course of the Master's in Biomedical Engineering (Medical Informatics), 2024/2025 academic year. The user interface is in Portuguese.

## Features

Each user has a role and, after logging in, is redirected to their own dashboard.

| Role | What they can do |
|---|---|
| **Doctor** | Record appointments and view upcoming and past ones. If the description names a medication and a quantity (e.g. `paracetamol, 2`), a prescription valid for 6 months is issued |
| **Nurse** | Record nursing procedures and view upcoming and past ones |
| **Patient** | View their appointments, nursing procedures and prescriptions |
| **Pharmacist** | Dispense prescriptions, see low-stock alerts and their dispensing history |
| **Administrator** | View overall statistics and search appointments, procedures and dispensations by professional |

Before dispensing a prescription, the system checks that it has not expired, has not been dispensed yet and that there is enough stock. The dispensation and the stock update are saved in a single transaction.

Each dashboard is only accessible to the matching role.

## Architecture
The two subsystems are Django apps within the same project and share the database. Pages are rendered server-side with Django templates and Bootstrap. Both subsystems also expose a REST API built with Django REST Framework.

## Tech stack

- Python 3 and Django 5
- Django REST Framework
- SQLite
- Bootstrap 5

## Getting started

```bash
git clone https://github.com/BeatrizAmorim7/sistema-gestao-clinica.git
cd sistema-gestao-clinica
pip install -r requirements.txt
python manage.py migrate
python manage.py createsuperuser
python manage.py runserver
```

The user roles (patient, doctor, nurse and pharmacist) are created automatically by the migrations. Users sign up at `/register/` and log in at `/login/`. The superuser has access to the admin panel at `/admin/` and to the statistics dashboard.


To try the full flow:

1. As the administrator, add a supplier and a medication at `/register_glm/fornecedor/` and set its stock in the admin panel.
2. Register a doctor, a patient and a pharmacist.
3. As the doctor, create an appointment with the description `<medication name>, 2`.
4. As the pharmacist, dispense the prescription and check that the stock went down.

## REST API

All endpoints require an authenticated session.

| Endpoint | Description |
|---|---|
| `/Utente/`, `/Medico/`, `/Enfermeiro/`, `/Farmaceutico/` | Patients and professionals |
| `/Receita/` | Issued prescriptions |
| `/Fornecedor/`, `/Medicamento/`, `/StockMedicamento/` | GLM data (suppliers, medications, stock) |
| `/alertas-stock/` | Medications at or below minimum stock |
| `/dispensas/` (POST) | Records a dispensation and updates the stock |

## Project structure

```
healthcare_system/   project settings
gpc/                 clinical app (models, views, templates)
glm/                 medication and stock app
```

## Team
Academic project for the Distributed Applications course, 2024/2025.

- [Beatriz Amorim](https://github.com/BeatrizAmorim7)
- [Carolina Santos](https://github.com/a92652)
- [Catarina Nunes](https://github.com/catarinnanunes)