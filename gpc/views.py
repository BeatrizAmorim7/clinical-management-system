from datetime import datetime
from django.contrib import admin, messages
from django.contrib.auth import login, logout
from django.contrib.auth.decorators import user_passes_test
from django.contrib.auth.forms import AuthenticationForm
from django.contrib.auth.models import Group
from django.db import transaction
from django.db.models import F
from django.http import HttpResponseRedirect
from django.shortcuts import render, redirect, get_object_or_404
from django.utils import timezone
from django.utils.timezone import make_aware
from django.views import View
from django.views.decorators.http import require_POST
from rest_framework import status, permissions, viewsets
from rest_framework.permissions import IsAuthenticated
from rest_framework.renderers import TemplateHTMLRenderer
from rest_framework.response import Response
from rest_framework.views import APIView

from glm.models import Medicamento, StockMedicamento
from .models import Utente, Medico, Enfermeiro, Farmaceutico, Consulta, Atos_Enfermagem, Receita, Dispensa
from .serializers import (
    UtenteSerializer, MedicoSerializer, EnfermeiroSerializer, FarmeceuticoSerializer,
    CustomUserSerializer, ConsultaSerializer, EnfermagemSerializer, ReceitaSerializer, DispensaSerializer,
)


def do_grupo(nome):
    return user_passes_test(lambda u: u.groups.filter(name=nome).exists())

class CustomUserAdmin(admin.ModelAdmin):
    list_display = ['username', 'email', 'is_active', 'date_joined']
    search_fields = ['username', 'email']
    list_filter = ['is_active']

#VIEW PARA A PÁGINA DO REGISTO
class RegisterView(APIView):
    permission_classes = [permissions.AllowAny]
    renderer_classes = [TemplateHTMLRenderer]
    template_name = 'register.html'

    def get(self, request):
        return Response({'groups': Group.objects.all()})

    def post(self, request):
        username = request.data.get('username')
        email = request.data.get('email')
        password = request.data.get('password')
        group_id = request.data.get('group')

        # Verificar se todos os dados necessários foram fornecidos
        if not all([username, email, password, group_id]):
            return Response({'error': 'Dados incompletos.'}, template_name=self.template_name)

        try:
            # Serializador para criar o utilizador
            user_serializer = CustomUserSerializer(data=request.data)
            if user_serializer.is_valid():
                user = user_serializer.save()

                # Atribuir grupo ao utilizador
                group_instance = Group.objects.get(id=group_id)
                user.groups.add(group_instance)

                # Verificar o grupo e salvar dados específicos
                if group_instance.name == 'Utente':
                    utente_serializer = UtenteSerializer(data=request.data)
                    if utente_serializer.is_valid():
                        utente_serializer.save(user=user)
                    else:
                        return Response({'error': 'Erro ao salvar os dados do Utente.'}, template_name=self.template_name)

                elif group_instance.name == 'Medico':
                    medico_serializer = MedicoSerializer(data=request.data)
                    if medico_serializer.is_valid():
                        medico_serializer.save(user=user)
                    else:
                        return Response({'error': 'Erro ao salvar os dados do Médico.'}, template_name=self.template_name)

                elif group_instance.name == 'Enfermeiro':
                    enfermeiro_serializer = EnfermeiroSerializer(data=request.data)
                    if enfermeiro_serializer.is_valid():
                        enfermeiro_serializer.save(user=user)
                    else:
                        return Response({'error': 'Erro ao salvar os dados do Enfermeiro.'}, template_name=self.template_name)

                elif group_instance.name == 'Farmaceutico':
                    farmaceutico_serializer = FarmeceuticoSerializer(data=request.data)
                    if farmaceutico_serializer.is_valid():
                        farmaceutico_serializer.save(user=user)
                    else:
                        return Response({'error': 'Erro ao salvar os dados do Farmaceutico.'}, template_name=self.template_name)

                # Redireciona para a página de login após o registo
                return redirect('login')  # Aqui redirecionamos para a página de login

            else:
                #return Response({'error': 'Erro ao salvar utilizador.'}, template_name=self.template_name)
                return Response({'error': 'Erro ao salvar utilizador.', 'details': user_serializer.errors}, template_name=self.template_name)

        except Group.DoesNotExist:
            return Response({'error': 'Grupo não encontrado.'}, template_name=self.template_name)


#VIEW PARA A PÁGINA DO LOGIN
class LoginView(APIView):
    permission_classes = [permissions.AllowAny]
    renderer_classes = [TemplateHTMLRenderer]
    template_name = 'login.html'

    def get(self, request):
        return Response({}, template_name=self.template_name)

    def post(self, request):
        form = AuthenticationForm(request, data=request.POST)
        if not form.is_valid():
            return Response({'error': 'Nome de utilizador ou password incorretos.'}, template_name=self.template_name)

        user = form.get_user()
        login(request, user)

        # Envia cada perfil para o seu dashboard
        if user.groups.filter(name='Medico').exists():
            return redirect('medico_dashboard')
        if user.groups.filter(name='Enfermeiro').exists():
            return redirect('enfermeiro_dashboard')
        if user.groups.filter(name='Farmaceutico').exists():
            return redirect('farmaceutico_dashboard')
        if user.groups.filter(name='Utente').exists():
            return redirect('utente_dashboard')
        if user.is_superuser:
            return redirect('estatisticas_admin')
        return redirect('login')

#VIEW PARA O LOGOUT
class CustomLogoutView(View):
    def get(self, request):   
        logout(request)

        # Redireciona para a página de login ou inicial
        return redirect('login')  


@do_grupo('Medico')
def medico_dashboard(request):
    medico = request.user.medico
    
    # Obter as consultas do médico logado
    consultas = Consulta.objects.filter(id_profissional=medico)

    # Separar consultas agendadas e efetuadas
    consultas_agendadas = consultas.filter(data_hora__gt=timezone.now())
    consultas_efetuadas = consultas.filter(data_hora__lte=timezone.now())

    return render(request, 'medico_dashboard.html', {
        'consultas_agendadas': consultas_agendadas,
        'consultas_efetuadas': consultas_efetuadas,
        'utentes': Utente.objects.all(),
    })

@do_grupo('Enfermeiro')
def enfermeiro_dashboard(request):
    # Obter o enfermeiro autenticado
    enfermeiro = request.user.enfermeiro  # Supondo que o usuário logado é um enfermeiro
    
    # Obter todos os atos de enfermagem do enfermeiro
    atos_enfermagem = Atos_Enfermagem.objects.filter(id_profissional=enfermeiro)

    # Separar atos de enfermagem agendados e realizados
    atos_enfermagem_agendados = atos_enfermagem.filter(data_hora__gt=timezone.now())
    atos_enfermagem_realizados = atos_enfermagem.filter(data_hora__lte=timezone.now())

    return render(request, 'enfermeiro_dashboard.html', {
        'atos_enfermagem_agendados': atos_enfermagem_agendados,
        'atos_enfermagem_realizados': atos_enfermagem_realizados,
        'utentes': Utente.objects.all(),  # Passando os utentes para o template
    })


#UTENTE VÊ AS SUAS CONSULTAS
@do_grupo('Utente')
def utente_dashboard(request):
    utente = request.user.utente

    # Filtrar consultas por utente logado
    consultas = Consulta.objects.filter(id_utente=utente)

    # Separar consultas por data/hora
    consultas_agendadas = consultas.filter(data_hora__gt=timezone.now())
    consultas_efetuadas = consultas.filter(data_hora__lte=timezone.now())

    # Filtrar receitas e dispensas associadas ao utente
    receitas = Receita.objects.filter(consulta__id_utente=utente)
    # dispensas = Dispensa.objects.filter(id_utente=utente)

    return render(request, 'utente_dashboard.html', {
        'consultas_agendadas': consultas_agendadas,
        'consultas_efetuadas': consultas_efetuadas,
        'atos_enfermagem': Atos_Enfermagem.objects.filter(id_utente=utente),
        'receitas': receitas,
        # 'dispensas': dispensas,
    })

# Dashboard para o Farmacêutico
@do_grupo('Farmaceutico')
def farmaceutico_dashboard(request):
    farmaceutico = request.user.farmaceutico

    # Receitas que ainda não têm nenhuma dispensa associada
    receitas_pendentes = (
        Receita.objects
        .filter(dispensa__isnull=True)
        .select_related('consulta__id_utente', 'medicamento')
        .order_by('validade')
    )

    # Medicamentos com stock igual ou abaixo do mínimo
    alertas_stock = (
        StockMedicamento.objects
        .filter(stock_atual__lte=F('stock_minimo'))
        .select_related('medicamento')
    )

    # Dispensas feitas por este farmacêutico, das mais recentes para as mais antigas
    historico = (
        Dispensa.objects
        .filter(farmaceutico=farmaceutico)
        .select_related('receita__medicamento', 'receita__consulta__id_utente')
        .order_by('-data_hora')
    )

    return render(request, 'farmaceutico_dashboard.html', {
        'receitas_pendentes': receitas_pendentes,
        'alertas_stock': alertas_stock,
        'historico': historico,
        'hoje': timezone.now().date(),
    })


@do_grupo('Farmaceutico')
@require_POST
def dispensar_receita(request, receita_id):
    farmaceutico = request.user.farmaceutico
    receita = get_object_or_404(Receita, id=receita_id)

    if Dispensa.objects.filter(receita=receita).exists():
        messages.error(request, "Esta receita já foi dispensada.")

    elif receita.validade < timezone.now().date():
        messages.error(request, "A receita está fora da validade.")

    else:
        stock = StockMedicamento.objects.filter(medicamento=receita.medicamento).first()

        if stock is None or stock.stock_atual < receita.quantidade:
            messages.error(request, "Não há stock suficiente deste medicamento.")
        else:
            with transaction.atomic():
                Dispensa.objects.create(receita=receita, farmaceutico=farmaceutico)
                stock.stock_atual -= receita.quantidade
                stock.save()
            messages.success(request, f"Receita de {receita.medicamento.descricao} dispensada.")

    return redirect('farmaceutico_dashboard')



# Cria consulta e emite receita se a descrição corresponder a um medicamento   
class CriarConsultaView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        medico = request.user.medico
        data = request.POST.copy()

        # Converter a data_hora para um objeto datetime (se fornecido)
        if 'data_hora' in data:
            try:
                data_hora = datetime.fromisoformat(data['data_hora'])
                data['data_hora'] = make_aware(data_hora)
            except ValueError:
                return Response(
                    {"error": "Formato de data e hora inválido."},
                    status=status.HTTP_400_BAD_REQUEST,
                )
        else:
            # Define a data_hora como o momento atual se não fornecido
            data['data_hora'] = timezone.now()

        # Adicionar o médico autenticado
        data['id_profissional'] = medico.id

        # Validar e salvar os dados
        serializer = ConsultaSerializer(data=data)
        if serializer.is_valid():
            consulta = serializer.save()
            
            # Verificar se a descrição corresponde a um medicamento
            descricao = consulta.descricao.strip().lower()
            
            
            if ',' in descricao:
                try:
                    medicamento_nome, quantidade = map(str.strip, descricao.split(',', 1))
                    quantidade = int(quantidade)  # Converter para inteiro
                except ValueError:
                    medicamento_nome, quantidade = descricao.strip(), 1  # Default para 1 se falhar
            else:
                medicamento_nome, quantidade = descricao, 1


            medicamento = Medicamento.objects.filter(descricao__iexact=medicamento_nome).first()
            if medicamento:
                # Criar uma receita automaticamente
                Receita.objects.create(
                    consulta=consulta,
                    medicamento=medicamento,
                    quantidade=quantidade,  # Quantidade fornecida na descrição
                )
                message = "Consulta criada com sucesso e receita emitida!"
            else:
                message = "Consulta criada com sucesso! Nenhum medicamento correspondente encontrado na descrição."
            
            messages.success(request, message)
            return redirect('medico_dashboard')
                
        else:
            return render(request, 'medico_dashboard.html', {
                'errors': serializer.errors,
                'utentes': Utente.objects.all(),
            })
        
class CriarAtosEnfermagemView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        enfermeiro = request.user.enfermeiro  # Obter o enfermeiro autenticado
        data = request.POST.copy()

        # Converter a data_hora para um objeto datetime
        try:
            data_hora = datetime.fromisoformat(data['data_hora'])
            data['data_hora'] = make_aware(data_hora)  # Garantir que a data seja offset-aware
        except ValueError:
            return Response(
                {"error": "Formato de data e hora inválido."},
                status=status.HTTP_400_BAD_REQUEST,
            )

        # Associar o enfermeiro autenticado ao ato de enfermagem
        data['id_profissional'] = enfermeiro.id

        # Validar e salvar os dados
        serializer = EnfermagemSerializer(data=data)
        if serializer.is_valid():
            serializer.save()
            return HttpResponseRedirect('/enfermeiro_dashboard/')
        else:
            # Renderizar novamente a página com erros e dados adicionais
            return render(request, 'enfermeiro_dashboard.html', {
                'errors': serializer.errors,
                'utentes': Utente.objects.all(),
            })

            
# Estatisticas - Dashboard do superuser (admin)
# # Verifica se o usuário é admin
def admin_required(user):
    return user.is_superuser

@user_passes_test(admin_required)
def estatisticas_admin(request):
    # Filtros de pesquisa
    enfermeiro_id = request.GET.get('enfermeiro_id')
    medico_id = request.GET.get('medico_id')
    farmaceutico_id = request.GET.get('farmaceutico_id')
    
    # Total de user por tipo:
    total_medicos = Medico.objects.count()
    total_enfermeiros = Enfermeiro.objects.count()
    total_utentes = Utente.objects.count()
    total_farmaceuticos = Farmaceutico.objects.count()
    
    # Consultas
    consultas_agendadas = Consulta.objects.filter(data_hora__gte=timezone.now()).count()
    consultas_realizadas = Consulta.objects.filter(data_hora__lt=timezone.now()).count()
    
    # # Medicamentos mais prescritos
    # medicamentos_populares = Medicamento.objects.annotate(
    #     total_prescricoes=Count('receita')
    # ).order_by('-total_prescricoes')[:5]

    # Atos de enfermagem
    atos_totais = Atos_Enfermagem.objects.count()

    # Filtros aplicados
    atos_filtrados = Atos_Enfermagem.objects.filter(id_profissional=enfermeiro_id) if enfermeiro_id else []
    consultas_filtradas = Consulta.objects.filter(id_profissional=medico_id) if medico_id else []
    dispensas_filtradas = Dispensa.objects.filter(farmaceutico=farmaceutico_id) if farmaceutico_id else []

    context = {
        'total_medicos': total_medicos,
        'total_enfermeiros': total_enfermeiros,
        'total_utentes': total_utentes,
        'consultas_agendadas': consultas_agendadas,
        'consultas_realizadas': consultas_realizadas,
        # 'medicamentos_populares': medicamentos_populares,
        'atos_totais': atos_totais,
        'atos_filtrados': atos_filtrados,
        'consultas_filtradas': consultas_filtradas,
        'dispensas_filtradas': dispensas_filtradas,
        'enfermeiros': Enfermeiro.objects.all(),
        'medicos': Medico.objects.all(),
        'farmaceuticos': Farmaceutico.objects.all(),
        'total_farmaceuticos': total_farmaceuticos
    }

    return render(request, 'admin_estatisticas.html', context)


# utilizar Django REST Framework para criar endpoints que permitam a comunicação entre os dois sistemas
# este é para fazer a ponte entre gpc e glm 

class DispensaCreateView(APIView):
    def post(self, request):
        serializer = DispensaSerializer(data=request.data)
        if serializer.is_valid():
            dispensa = serializer.save()
            # Atualizar o stock do medicamento no GLM
            medicamento = dispensa.get_medicamento()
            stock = StockMedicamento.objects.get(medicamento=medicamento)
            stock.stock_atual -= dispensa.get_quantidade()
            stock.save()
            return Response(serializer.data, status=status.HTTP_201_CREATED)
        return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)



class UtenteViewSet(viewsets.ModelViewSet):
    queryset = Utente.objects.all()
    serializer_class = UtenteSerializer
    permission_classes = [permissions.IsAuthenticated]

class MedicoViewSet(viewsets.ModelViewSet):
    queryset = Medico.objects.all()
    serializer_class = MedicoSerializer
    permission_classes = [permissions.IsAuthenticated]

class EnfermeiroViewSet(viewsets.ModelViewSet):
    queryset = Enfermeiro.objects.all()
    serializer_class = EnfermeiroSerializer
    permission_classes = [permissions.IsAuthenticated]

class FarmaceuticoViewSet(viewsets.ModelViewSet):
    queryset = Farmaceutico.objects.all()
    serializer_class = FarmeceuticoSerializer
    permission_classes = [permissions.IsAuthenticated]


class ReceitaViewSet(viewsets.ModelViewSet):
    queryset = Receita.objects.all()
    serializer_class = ReceitaSerializer
    permission_classes = [permissions.IsAuthenticated]
    



