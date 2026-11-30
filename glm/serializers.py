from rest_framework import serializers
from django.contrib.auth.models import Group, User
from glm.models import *
from django.db import models


class FornecedorSerializer(serializers.ModelSerializer):
    class Meta:
        model = Fornecedor
        fields = ['nome', 'contacto', 'tipo', 'localidade']


class MedicamentoSerializer(serializers.ModelSerializer):
    fornecedor = serializers.PrimaryKeyRelatedField(queryset=Fornecedor.objects.all())
    
    class Meta:
        model = Medicamento
        fields = ['codigo', 'descricao', 'fornecedor']

    def validate(self, data):
        # Verifica se já existe um medicamento com o mesmo código, descrição e fornecedor
        medicamento_existente = Medicamento.objects.filter(
            codigo=data.get('codigo'),
            descricao=data.get('descricao'),
            fornecedor=data.get('fornecedor')
        ).exists()

        if medicamento_existente:
            raise serializers.ValidationError

        return data


class StockMedicamentoSerializer(serializers.ModelSerializer):
    medicamento = serializers.PrimaryKeyRelatedField(queryset=Medicamento.objects.all())

    class Meta:
        model = StockMedicamento
        fields = ['medicamento', 'stock_atual', 'stock_minimo']



