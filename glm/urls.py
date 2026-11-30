from django.urls import path, include
from rest_framework import routers

from .views import (
    FornecedorViewSet, MedicamentoViewSet, StockMedicamentoViewSet,
    AlertasStockView, RegisterGLMViewSet,
)

# API REST do GLM
router = routers.DefaultRouter()
router.register(r'Fornecedor', FornecedorViewSet)
router.register(r'Medicamento', MedicamentoViewSet)
router.register(r'StockMedicamento', StockMedicamentoViewSet)


urlpatterns = [
    path('', include(router.urls)),
    path('api-auth/', include('rest_framework.urls', namespace='rest_framework')),
    path('alertas-stock/', AlertasStockView.as_view(), name='alertas-stock'),
    path('register_glm/fornecedor/', RegisterGLMViewSet.as_view({'get': 'create_fornecedor', 'post': 'create_fornecedor'}), name='create_fornecedor'),
    path('register_glm/medicamento/', RegisterGLMViewSet.as_view({'get': 'create_medicamento', 'post': 'create_medicamento'}), name='create_medicamento'),
    path('register_glm/success/', RegisterGLMViewSet.as_view({'get': 'success'}), name='success'),
]



