from django.contrib import admin

# Register your models here.

from glm.models import Fornecedor, Medicamento, StockMedicamento

admin.site.register(Fornecedor)
admin.site.register(Medicamento)
admin.site.register(StockMedicamento)

