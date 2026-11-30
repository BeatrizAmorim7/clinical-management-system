# gpc/signals.py
from django.db.models.signals import post_save
from django.dispatch import receiver
from gpc.models import Dispensa
from glm.models import StockMedicamento

# lógica para registrar automaticamente o consumo de medicamentos no sistema GLM 
# quando uma dispensa é registrada no sistema GPC.

# @receiver(post_save, sender=Dispensa)
# def atualizar_stock(sender, instance, **kwargs):
#     medicamentos = instance.medicamentos_dispensados
#     for codigo, quantidade in medicamentos.items():
#         try:
#             stock = StockMedicamento.objects.get(medicamento__codigo=codigo)
#             stock.stock_atual -= quantidade
#             stock.save()
#         except StockMedicamento.DoesNotExist:
#             pass
