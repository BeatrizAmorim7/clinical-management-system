# Clinical Management System (GPC + GLM)

Django web application that connects clinical care with medication logistics. Doctors issue prescriptions during appointments, pharmacists dispense them, and the medication stock updates automatically.

Developed for the *Distributed Applications* course (MSc in Biomedical Engineering, University of Minho, 2024/2025). The interface is in Portuguese.

## Highlights

- **Two integrated subsystems.** GPC (care delivery) and GLM (medication logistics) are separate Django apps that share one database.
- **5 user roles**, each with its own dashboard and access restricted to that role: doctor, nurse, patient, pharmacist and administrator.
- **Safe dispensing.** Before a prescription is dispensed, the system runs 3 checks (not expired, not already dispensed, enough stock). The dispensation and the stock update are saved in a single transaction, so stock never gets out of sync.
- **Stock alerts.** Pharmacists see which medications are at or below their minimum stock.
- **REST API** with 10 endpoints built with Django REST Framework.

## How it works

1. A **doctor** records an appointment. If the description names a medication and a quantity (e.g. `paracetamol, 2`), a prescription valid for 6 months is issued.
2. The **patient** can see the prescription in their dashboard.
3. A **pharmacist** dispenses it. The system checks the prescription and the stock.
4. The **medication stock** in GLM goes down automatically, and a low-stock alert appears if it reaches the minimum.
5. The **administrator** sees overall statistics and can search appointments, procedures and dispensations by professional.

## Screenshots

| Login | Doctor dashboard |
|---|---|
| ![Login](docs/login.png) | ![Doctor dashboard](docs/doctor.png) |
| **Pharmacist dashboard** | **Nurse dashboard** |
| ![Pharmacist dashboard](docs/pharmacist.png) | ![Nurse dashboard](docs/nurse.png) |

## Tech stack

Python · Django 5 · Django REST Framework · SQLite · Bootstrap 5

## Run locally

```bash
git clone https://github.com/BeatrizAmorim7/clinical-management-system.git
cd clinical-management-system
pip install -r requirements.txt
python manage.py migrate
python manage.py createsuperuser
python manage.py runserver
```

The user roles are created automatically by the migrations. Users sign up at `/register/` and log in at `/login/`. The superuser has access to the admin panel at `/admin/` and to the statistics dashboard.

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
| `/Fornecedor/`, `/Medicamento/`, `/StockMedicamento/` | Suppliers, medications and stock |
| `/alertas-stock/` | Medications at or below minimum stock |
| `/dispensas/` (POST) | Records a dispensation and updates the stock |

## Project structure

```
healthcare_system/   project settings
gpc/                 clinical app (models, views, templates)
glm/                 medication and stock app
docs/                screenshots
```

## Team

- [Beatriz Amorim](https://github.com/BeatrizAmorim7)
- [Carolina Santos](https://github.com/a92652)
- [Catarina Nunes](https://github.com/catarinnanunes)
