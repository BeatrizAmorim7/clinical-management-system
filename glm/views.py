from django.db.models import F
from django.shortcuts import render, redirect
from rest_framework import viewsets
from rest_framework.response import Response
from rest_framework.views import APIView

from .models import Fornecedor, Medicamento, StockMedicamento
from .serializers import FornecedorSerializer, MedicamentoSerializer, StockMedicamentoSerializer


# API REST do GLM

class FornecedorViewSet(viewsets.ModelViewSet):
    queryset = Fornecedor.objects.all()
    serializer_class = FornecedorSerializer
    #permission_classes = [permissions.IsAuthenticated]

class MedicamentoViewSet(viewsets.ModelViewSet):
    queryset = Medicamento.objects.all()
    serializer_class = MedicamentoSerializer
    #permission_classes = [permissions.IsAuthenticated]

class StockMedicamentoViewSet(viewsets.ModelViewSet):
    queryset = StockMedicamento.objects.all()
    serializer_class = StockMedicamentoSerializer
    #permission_classes = [permissions.IsAuthenticated]


# endpoints para consultar e atualizar o stock
class AlertasStockView(APIView):
    def get(self, request):
        medicamentos = StockMedicamento.objects.filter(stock_atual__lte=F('stock_minimo'))
        data = [{"medicamento": m.medicamento.descricao, "stock_atual": m.stock_atual} for m in medicamentos]
        return Response(data)


class RegisterGLMViewSet(viewsets.ViewSet):
    def create_fornecedor(self, request):
        if request.method == "POST":
            serializer = FornecedorSerializer(data=request.data)
            if serializer.is_valid():
                # Verifica se já existe um fornecedor com as mesmas informações
                nome = request.data.get('nome')
                contacto = request.data.get('contacto')
                tipo = request.data.get('tipo')
                localidade = request.data.get('localidade')

                fornecedor_existente = Fornecedor.objects.filter(
                    nome=nome, contacto=contacto, tipo=tipo, localidade=localidade).first()

                if fornecedor_existente:
                    # Se o fornecedor já existe, armazena o ID e redireciona para o registo de medicamentos
                    request.session['fornecedor_id'] = fornecedor_existente.id
                    return redirect('/register_glm/medicamento/')
                else:
                    # Se não existir, cria o novo fornecedor
                    fornecedor = serializer.save()
                    request.session['fornecedor_id'] = fornecedor.id
                    return redirect('/register_glm/medicamento/')
            
            return render(request, 'register_fornecedor.html', {'errors': serializer.errors})

        return render(request, 'register_fornecedor.html')

    def create_medicamento(self, request):
        if request.method == "POST":
            fornecedor_id = request.session.get('fornecedor_id')  # Recupera o ID do fornecedor da sessão
            if not fornecedor_id:
                return redirect('/register_glm/fornecedor/')  # Redireciona se não houver fornecedor registrado
            
            data = request.data.copy()
            data['fornecedor'] = fornecedor_id  # Associa o medicamento ao fornecedor

            # Verifica se o medicamento já é fornecido pelo fornecedor
            codigo = data.get('codigo')
            descricao = data.get('descricao')

            fornecedor = Fornecedor.objects.get(id=fornecedor_id)
            medicamento_existente = Medicamento.objects.filter(codigo=codigo, fornecedor=fornecedor, descricao=descricao).first()

            if medicamento_existente:
                # Se o medicamento já for fornecido, exibe um aviso
                return render(request, 'register_medicamento.html', {'warning': 'Este fornecedor já registou o medicamento indicado.', 'errors': data})
            else:
                # Se não existir, cria o novo medicamento
                serializer = MedicamentoSerializer(data=data)
                if serializer.is_valid():
                    serializer.save()
                    # Limpa apenas o fornecedor_id da sessão
                    del request.session['fornecedor_id']
                    return render(request, 'success.html', {'message': 'Fornecedor e Medicamento adicionados com sucesso!'})
                return render(request, 'register_medicamento.html', {'errors': serializer.errors})

        return render(request, 'register_medicamento.html')


