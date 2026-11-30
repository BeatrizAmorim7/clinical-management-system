# gpc/models.py

from datetime import datetime, timedelta
from django.db import models
from django.contrib.auth.models import AbstractUser
from django.conf import settings  # Para usar o modelo CustomUser
from django.contrib.auth import get_user_model


class CustomUser(AbstractUser):
    groups = models.ManyToManyField(
        'auth.Group',
        related_name='gpc_customuser_set',  # Aqui definimos um nome único para o relacionamento reverso
        blank=True
    )
    user_permissions = models.ManyToManyField(
        'auth.Permission',
        related_name='gpc_customuser_permissions',  # Relacionamento reverso único para permissões
        blank=True
    )

class Utente(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)  #Liga o utente à sua conta utilizador
    numero_saude = models.CharField(max_length=50)
    nome_utente = models.CharField(max_length=100)
    data_nascimento = models.DateField()
    morada = models.CharField(max_length=200)
    telemovel = models.CharField(max_length=15)

    def __str__(self):
        return self.nome_utente


class Medico(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)
    nome_medico = models.CharField(max_length=100)
    especialidade = models.CharField(max_length=100)
    numero_celula = models.CharField(max_length=20) 



class Enfermeiro(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)
    nome_enfermeiro = models.CharField(max_length=100)
    cedula = models.CharField(max_length=20) 


class Farmaceutico(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)
    nome_farmaceutico = models.CharField(max_length=100)
    numero_profissional = models.CharField(max_length=20) 
  

class Agente(models.Model):
    nome = models.CharField(max_length=100)


class Consulta(models.Model):
    data_hora = models.DateTimeField()
    descricao = models.TextField()
    id_profissional = models.ForeignKey('Medico', on_delete=models.CASCADE, related_name='consultas')
    id_utente = models.ForeignKey('Utente', on_delete=models.CASCADE, related_name='consultas')

    def __str__(self):
        return f"Consulta {self.id} - {self.data_hora}"

class Atos_Enfermagem(models.Model):
    data_hora = models.DateTimeField()
    descricao = models.TextField()
    id_profissional = models.ForeignKey('Enfermeiro', on_delete=models.CASCADE, related_name='enfermagem')
    id_utente = models.ForeignKey('Utente', on_delete=models.CASCADE, related_name='enfermagem')

    def __str__(self):
        return f"Ato de enfermagem {self.id} - {self.data_hora}"


def default_validade():
    return datetime.now().date() + timedelta(days=180)  # 6 meses

class Receita(models.Model):
    consulta = models.ForeignKey(Consulta, on_delete=models.CASCADE, null=True, blank=True)
    data_emissao = models.DateTimeField(auto_now_add=True)
    validade = models.DateField(default=default_validade) # 6 meses 
    medicamento = models.ForeignKey('glm.Medicamento', on_delete=models.SET_NULL, null=True, blank=True)
    quantidade = models.IntegerField(default=0)


class Dispensa(models.Model):
    receita = models.ForeignKey(Receita, on_delete=models.CASCADE)
    farmaceutico = models.ForeignKey(Farmaceutico, on_delete=models.CASCADE)
    data_hora = models.DateTimeField(auto_now_add=True)
    #medicamentos_dispensados = models.JSONField()  # Lista de medicamentos dispensados
    # ou colocamos só a foreign key do medicamento e criamos uma dispensa para cada??
    #medicamento = models.ForeignKey('glm.Medicamento', on_delete=models.SET_NULL, null=True, blank=True)
    
    # para ir buscar o medicamento e quantidade através da receita
    def get_medicamento(self):
        return self.receita.medicamento
    
    def get_quantidade(self):
        return self.receita.quantidade
