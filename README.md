# Clinical Management System (GPC + GLM)

A system that connects clinical care with medication logistics: doctors issue prescriptions during appointments, pharmacists dispense them, and the medication stock goes down.

The same system was built **twice, with different technologies**, for the *Distributed Applications* course (MSc in Medical Informatics, University of Minho, 2024/2025):

1. [`java-rmi/`](java-rmi): a **distributed system in Java RMI**, with two servers and console clients.
2. [`django-web/`](django-web): a **web application in Django**, with dashboards and a REST API.

Both versions split the system into the same two parts, GPC (care delivery) and GLM (medication logistics), and share the same domain model: patients, doctors, nurses, pharmacists, appointments, prescriptions, dispensations, suppliers, medications and stock.

---

## 1. Java RMI version

The system is split across two server processes that talk to each other over Java RMI. All clients run in the console: there is no graphical interface and no dashboard.

- **GLM server** (`GLMRMIServer`): suppliers, medications, stock, purchases and low-stock alerts.
- **GPC server** (`GPCRMIServer`): patients, professionals, appointments, prescriptions and dispensations. When a prescription is dispensed, it calls the GLM server to check each medication and reduce its stock.
- **Clients**, one per role, each a scripted sequence of operations that pauses for Enter between steps:
  - `AdminRMIClient` registers patients and professionals, lists them and prints 5 statistics: appointments by specialty, by doctor and by age group, most prescribed medications, and prescriptions per patient.
  - `FarmaceuticoRMIClient` registers suppliers and medications, dispenses a prescription, records purchases and checks stock.
  - `MedicoRMIClient` records an appointment. If the description lists medications as `MED001:2, MED002:1`, a prescription is issued.
  - `EnfermeiroRMIClient` only connects to the server.

When a prescription is dispensed, the GPC server checks that it exists and has not been dispensed yet, and the GLM server checks that each medication exists and has enough stock. The stock and dispensing methods are `synchronized`, so two simultaneous requests cannot both pass the stock check.

### Run

Requires a JDK (developed with OpenJDK 23, also tested with JDK 21). From the `java-rmi` folder:

```bash
javac -d out -sourcepath src src/gestaoclinica/app/*.java src/gestaoclinica/clientes/*.java
```

Then, each in its own terminal and in this order:

```bash
java -cp out gestaoclinica.app.GLMRMIServer      # 1. GLM server (the GPC server looks it up at start)
java -cp out gestaoclinica.app.GPCRMIServer      # 2. GPC server
java -cp out gestaoclinica.clientes.AdminRMIClient          # 3. registers patients (U001...) and professionals (M001, FARM001...)
java -cp out gestaoclinica.clientes.FarmaceuticoRMIClient   # 4. stop when it asks for the prescription ID
java -cp out gestaoclinica.clientes.MedicoRMIClient         # 5. e.g. patient U001, doctor M001, "MED001:2"
```

Back in the pharmacist client, enter the prescription ID shown by the doctor client and a pharmacist ID such as `FARM001` to dispense it.

### Limitations

- Data is kept in memory, so it is lost when a server stops.
- Dispensing is not atomic across the two servers: if a prescription has two medications and the second one fails, the stock of the first has already been reduced.
- Prescriptions have no expiry date in this version.

---

## 2. Django version

A web application where each user signs in and sees a dashboard for their role.

### Highlights

- **Two integrated apps.** GPC (care delivery) and GLM (medication logistics) are separate Django apps that share one database.
- **5 user roles**, each with its own dashboard and access restricted to that role: doctor, nurse, patient, pharmacist and administrator.
- **Safe dispensing.** Before a prescription is dispensed, the system runs 3 checks (not expired, not already dispensed, enough stock). The dispensation and the stock update are saved in a single transaction, so stock never gets out of sync.
- **Stock alerts.** Pharmacists see which medications are at or below their minimum stock.
- **Admin statistics page** with the number of doctors, nurses, patients and pharmacists, scheduled and completed appointments, nursing acts, and searches of appointments, nursing acts and dispensations by professional.
- **REST API** with 10 endpoints built with Django REST Framework.

### How it works

1. A **doctor** records an appointment. If the description names a medication and a quantity (e.g. `paracetamol, 2`), a prescription valid for 6 months is issued.
2. The **patient** can see the prescription in their dashboard.
3. A **pharmacist** dispenses it. The system checks the prescription and the stock.
4. The **medication stock** in GLM goes down automatically, and a low-stock alert appears if it reaches the minimum.
5. The **administrator** sees overall statistics and can search appointments, procedures and dispensations by professional.

### Screenshots

| Login | Doctor dashboard |
|---|---|
| ![Login](docs/login.png) | ![Doctor dashboard](docs/doctor.png) |
| **Pharmacist dashboard** | **Nurse dashboard** |
| ![Pharmacist dashboard](docs/pharmacist.png) | ![Nurse dashboard](docs/nurse.png) |

### Tech stack

Python · Django 5 · Django REST Framework · SQLite · Bootstrap 5

### Run locally

```bash
git clone https://github.com/BeatrizAmorim7/clinical-management-system.git
cd clinical-management-system/django-web
pip install -r requirements.txt
python manage.py migrate
python manage.py createsuperuser
python manage.py runserver
```

The user roles are created automatically by the migrations. Users sign up at `/register/` and log in at `/login/`. The superuser has access to the admin panel at `/admin/` and to the statistics page.

To try the full flow:

1. As the administrator, add a supplier and a medication at `/register_glm/fornecedor/` and set its stock in the admin panel.
2. Register a doctor, a patient and a pharmacist.
3. As the doctor, create an appointment with the description `<medication name>, 2`.
4. As the pharmacist, dispense the prescription and check that the stock went down.

### REST API

All endpoints require an authenticated session.

| Endpoint | Description |
|---|---|
| `/Utente/`, `/Medico/`, `/Enfermeiro/`, `/Farmaceutico/` | Patients and professionals |
| `/Receita/` | Issued prescriptions |
| `/Fornecedor/`, `/Medicamento/`, `/StockMedicamento/` | Suppliers, medications and stock |
| `/alertas-stock/` | Medications at or below minimum stock |
| `/dispensas/` (POST) | Records a dispensation and updates the stock |

---

## Project structure

```
java-rmi/src/gestaoclinica/
  app/          RMI servers and remote interfaces
  gestores/     server logic (GestorGPC, GestorGLM)
  modelo/       domain classes
  clientes/     one console client per role
django-web/
  healthcare_system/   project settings
  gpc/                 clinical app (models, views, templates)
  glm/                 medication and stock app
docs/                  screenshots of the Django version
```

## Team

- [Beatriz Amorim](https://github.com/BeatrizAmorim7)
- [Carolina Santos](https://github.com/a92652)
- [Catarina Nunes](https://github.com/catarinnanunes)
