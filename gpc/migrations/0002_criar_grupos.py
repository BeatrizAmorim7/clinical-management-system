from django.db import migrations

GRUPOS = ['Utente', 'Medico', 'Enfermeiro', 'Farmaceutico']


def criar_grupos(apps, schema_editor):
    Group = apps.get_model('auth', 'Group')
    for nome in GRUPOS:
        Group.objects.get_or_create(name=nome)


def apagar_grupos(apps, schema_editor):
    Group = apps.get_model('auth', 'Group')
    Group.objects.filter(name__in=GRUPOS).delete()


class Migration(migrations.Migration):

    dependencies = [
        ('gpc', '0001_initial'),
    ]

    operations = [
        migrations.RunPython(criar_grupos, apagar_grupos),
    ]