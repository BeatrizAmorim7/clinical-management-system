from django.db import models
from django.conf import settings  # Para usar o modelo CustomUser

class Fornecedor(models.Model):
    nome = models.CharField(max_length=100)
    contacto = models.CharField(max_length=9)
    tipo = models.CharField(max_length=50)
    localidade = models.CharField(max_length=100)


class Medicamento(models.Model):
    codigo = models.CharField(max_length=20, unique=True)
    descricao = models.CharField(max_length=100)
    fornecedor = models.ForeignKey(Fornecedor, on_delete=models.CASCADE)


class StockMedicamento(models.Model):
    medicamento = models.ForeignKey(Medicamento, on_delete=models.CASCADE)
    stock_atual = models.IntegerField()
    stock_minimo = models.IntegerField()
