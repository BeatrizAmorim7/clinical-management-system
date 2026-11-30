from django.contrib import admin
from .models import CustomUser
from .views import CustomUserAdmin
# Register your models here.

from gpc.models import Utente, Agente, Medico, Enfermeiro, Farmaceutico, Receita, Dispensa, Consulta, Atos_Enfermagem

admin.site.register(Utente)
admin.site.register(Agente)
admin.site.register(Medico)
admin.site.register(Enfermeiro)
admin.site.register(Farmaceutico)
admin.site.register(Consulta)
admin.site.register(Atos_Enfermagem)

admin.site.register(Receita)
admin.site.register(Dispensa)
admin.site.register(CustomUser, CustomUserAdmin)
