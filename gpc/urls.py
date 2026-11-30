from django.urls import path, include
from rest_framework import routers

from . import views
from .views import (
    UtenteViewSet, MedicoViewSet, EnfermeiroViewSet, FarmaceuticoViewSet, ReceitaViewSet,
    RegisterView, LoginView, CustomLogoutView,
    CriarConsultaView, CriarAtosEnfermagemView, DispensaCreateView,
)

# API REST do GPC
# O router gera automaticamente os endpoints de cada modelo,
# por exemplo /Utente/ (listar e criar) e /Utente/<id>/ (ver, editar e apagar)
router = routers.DefaultRouter()
router.register(r'Utente', UtenteViewSet)
router.register(r'Medico', MedicoViewSet)
router.register(r'Enfermeiro', EnfermeiroViewSet)
router.register(r'Farmaceutico', FarmaceuticoViewSet)
router.register(r'Receita', ReceitaViewSet)

# Wire up our API using automatic URL routing.
# Additionally, we include login URLs for the browsable API.

urlpatterns = [
    path('', include(router.urls)),
    
    #Autenticacao
    path('register/', RegisterView.as_view(), name='register'),
    path('login/', LoginView.as_view(), name='login'),  
    path('logout/', CustomLogoutView.as_view(), name='logout'),

    #dashboards por perfil
    path('medico_dashboard/', views.medico_dashboard, name='medico_dashboard'),
    path('enfermeiro_dashboard/', views.enfermeiro_dashboard, name='enfermeiro_dashboard'),
    path('utente_dashboard/', views.utente_dashboard, name='utente_dashboard'),
    path('farmaceutico_dashboard/', views.farmaceutico_dashboard, name='farmaceutico_dashboard'),
    path('estatisticas/', views.estatisticas_admin, name='estatisticas_admin'),

    # Registos clínicos (consultas, que podem gerar receitas e atos de enfermagem))
    path('consultas/criar/', CriarConsultaView.as_view(), name='criar_consulta'),
    path('atos_enfermagem/criar/', CriarAtosEnfermagemView.as_view(), name='criar_ato_enfermagem'),

    #Farmácia (dispensa de receitas e atualização do stock do GLM)
    path('dispensar/<int:receita_id>/', views.dispensar_receita, name='dispensar_receita'),
    path('dispensas/', DispensaCreateView.as_view(), name='dispensas'),
]
