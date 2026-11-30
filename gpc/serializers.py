from django.contrib.auth import get_user_model
from rest_framework import serializers
from django.contrib.auth import password_validation

from .models import Utente, Medico, Enfermeiro, Farmaceutico, Consulta, Atos_Enfermagem, Receita, Dispensa

class UtenteSerializer(serializers.ModelSerializer):
    class Meta:
        model = Utente
        fields = ['numero_saude', 'nome_utente', 'data_nascimento', 'morada', 'telemovel']

class MedicoSerializer(serializers.ModelSerializer):
    class Meta:
        model = Medico
        fields = ['nome_medico', 'especialidade', 'numero_celula']

class EnfermeiroSerializer(serializers.ModelSerializer):
    class Meta:
        model = Enfermeiro
        fields = ['nome_enfermeiro', 'cedula']

class FarmeceuticoSerializer(serializers.ModelSerializer):
    class Meta:
        model = Farmaceutico
        fields = ['nome_farmaceutico', 'numero_profissional']


class CustomUserSerializer(serializers.ModelSerializer):
    class Meta:
        model = get_user_model()
        fields = ['username', 'email', 'password']
    
    def create(self, validated_data):
        user = get_user_model().objects.create_user(
            username=validated_data['username'],
            email=validated_data['email'],
            password=validated_data['password']
        )
        return user

    def validate_password(self, value):
        password_validation.validate_password(value)
        return value

class ReceitaSerializer(serializers.ModelSerializer):
    class Meta:
        model = Receita
        fields = ['consulta', 'data_emissao', 'validade', 'medicamento', 'quantidade']


class DispensaSerializer(serializers.ModelSerializer):
    class Meta:
        model = Dispensa
        fields = ['receita', 'farmaceutico', 'data_hora']


class ConsultaSerializer(serializers.ModelSerializer):
    class Meta:
        model = Consulta
        fields = ['data_hora', 'descricao', 'id_profissional', 'id_utente']


class EnfermagemSerializer(serializers.ModelSerializer):
    class Meta:
        model = Atos_Enfermagem
        fields = ['data_hora', 'descricao', 'id_profissional', 'id_utente']

