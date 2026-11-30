# Sistema de Gestão Clínica (GPC + GLM)

Aplicação web em Django que integra dois subsistemas de saúde. O **GPC** (Gestão de Prestação de Cuidados) gere utentes, profissionais, consultas, atos de enfermagem e receitas. O **GLM** (Gestão Logística de Medicamentos) gere fornecedores, medicamentos e stock.

Quando o médico regista uma consulta, o sistema pode emitir uma receita. Quando o farmacêutico dispensa essa receita, o stock do medicamento desce automaticamente no GLM.

Projeto desenvolvido na unidade curricular de Aplicações Distribuídas, no Mestrado em Engenharia Biomédica (Informática Médica), no ano letivo 2024/2025. 


## Funcionalidades

Cada utilizador tem um perfil e, depois do login, é enviado para o seu dashboard.

| Perfil | O que pode fazer |
|---|---|
| **Médico** | Registar consultas e ver as agendadas e efetuadas. Se a descrição indicar um medicamento e a quantidade (por exemplo `paracetamol, 2`), é emitida uma receita com validade de 6 meses |
| **Enfermeiro** | Registar atos de enfermagem e ver os agendados e realizados |
| **Utente** | Consultar as suas consultas, atos de enfermagem e receitas |
| **Farmacêutico** | Dispensar receitas, ver alertas de stock abaixo do mínimo e o histórico de dispensas |
| **Administrador** | Ver estatísticas gerais e pesquisar consultas, atos e dispensas por profissional |

Antes de dispensar uma receita, o sistema confirma que está dentro da validade, que ainda não foi dispensada e que há stock suficiente. A dispensa e a atualização do stock são gravadas na mesma transação.
Cada dashboard só está acessível ao perfil correspondente.

## Arquitetura

```mermaid
flowchart LR
    U[Browser] --> D[Django]
    D --> GPC[App GPC<br/>utentes, consultas,<br/>receitas, dispensas]
    D --> GLM[App GLM<br/>fornecedores,<br/>medicamentos, stock]
    GPC -- receita aponta para medicamento --> GLM
    GPC -- dispensa desce o stock --> GLM
    GPC --> DB[(SQLite)]
    GLM --> DB
```

Os dois subsistemas são apps Django dentro do mesmo projeto e partilham a base de dados. As páginas são renderizadas no servidor com templates Django e Bootstrap. Os dois subsistemas expõem também uma API REST com Django REST Framework.

## Tecnologias

- Python 3 e Django 5
- Django REST Framework
- SQLite 
- Bootstrap 5

## Como correr

```bash
git clone <url-do-repositorio>
cd <pasta-do-projeto>
pip install -r requirements.txt
python manage.py migrate
python manage.py createsuperuser
python manage.py runserver
```

Depois, em `http://127.0.0.1:8000/admin/`, cria os grupos `Utente`, `Medico`, `Enfermeiro` e `Farmaceutico` (sem acentos). Os utilizadores registam-se em `/register/` e entram em `/login/`.

Para testar o fluxo completo:
1. Com o administrador, regista um fornecedor e um medicamento em `/register_glm/fornecedor/` e define o stock no admin.
2. Regista um médico, um utente e um farmacêutico.
3. Como médico, cria uma consulta com a descrição `<nome do medicamento>, 2`.
4. Como farmacêutico, dispensa a receita e confirma que o stock desceu.

## API REST

Todos os endpoints exigem sessão iniciada.

| Endpoint | Descrição |
|---|---|
| `/Utente/`, `/Medico/`, `/Enfermeiro/`, `/Farmaceutico/` | Profissionais e utentes |
| `/Receita/` | Receitas emitidas |
| `/Fornecedor/`, `/Medicamento/`, `/StockMedicamento/` | Dados do GLM |
| `/alertas-stock/` | Medicamentos com stock igual ou abaixo do mínimo |
| `/dispensas/` (POST) | Regista uma dispensa e atualiza o stock |

## Estrutura

```
healthcare_system/   configuração do projeto
gpc/                 app clínica (models, views, templates)
glm/                 app de medicamentos e stock
```

## Autoria

<!-- Indicar se foi trabalho de grupo e qual foi a tua parte -->
Beatriz Amorim