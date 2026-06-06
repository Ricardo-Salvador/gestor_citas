#!/usr/bin/env bash
###############################################################################
# setup_git.sh
# Reproduce el flujo de trabajo Git solicitado para el Sistema de Citas Medicas:
#
#   - Branch 'master'  : codigo final estable + tag de version (v1.0)
#   - Branch 'develop' : integra TODOS los commits del desarrollo
#   - Un branch por funcionalidad (feature) con sus propios commits
#   - Cada feature hace MERGE a 'develop' SIN borrar el branch de origen
#   - Carpeta db/ con .gitignore que evita subir su contenido al repositorio
#
# USO:
#   1) Copie este script en la raiz del proyecto (junto a pom.xml).
#   2) Ejecute:  bash setup_git.sh
#   3) Agregue su remoto y suba todo:
#        git remote add origin https://github.com/USUARIO/sistema-citas-medicas.git
#        git push -u origin --all
#        git push origin --tags
#
# NOTA: El script NO hace push (no tiene tus credenciales). Tu lo subes al final.
###############################################################################
set -e

commit() { git add -A; git commit -m "$1" >/dev/null; echo "  commit: $1"; }

echo ">> Inicializando repositorio..."
git init -q
git symbolic-ref HEAD refs/heads/master   # rama por defecto = master

# Configura identidad si no la tienes (opcional, comenta si ya esta configurada)
git config user.name  "$(git config user.name  || echo 'Desarrollador')"
git config user.email "$(git config user.email || echo 'dev@example.com')"

# -----------------------------------------------------------------------------
# 1) Commit inicial en master: estructura base del proyecto
# -----------------------------------------------------------------------------
echo ">> master: estructura base"
commit "chore: estructura inicial del proyecto Maven (pom.xml, .gitignore, db/)"

# -----------------------------------------------------------------------------
# 2) Crear develop a partir de master
# -----------------------------------------------------------------------------
echo ">> Creando branch develop"
git branch develop
git checkout -q develop

# -----------------------------------------------------------------------------
# 3) Feature: modelo de dominio (interfaces, abstractas y entidades)
# -----------------------------------------------------------------------------
echo ">> feature/modelo_dominio"
git checkout -q -b feature/modelo_dominio develop
commit "feat(model): interfaces, Persona/Repositorio abstractos y entidades"
git checkout -q develop
git merge --no-ff --no-edit feature/modelo_dominio >/dev/null   # SIN borrar el branch
echo "  merge feature/modelo_dominio -> develop (branch conservado)"

# -----------------------------------------------------------------------------
# 4) Feature: persistencia (repositorios concretos + formatos CSV/JSON)
# -----------------------------------------------------------------------------
echo ">> feature/persistencia"
git checkout -q -b feature/persistencia develop
commit "feat(repo): repositorios concretos y estrategias de formato CSV/JSON"
git checkout -q develop
git merge --no-ff --no-edit feature/persistencia >/dev/null
echo "  merge feature/persistencia -> develop (branch conservado)"

# -----------------------------------------------------------------------------
# 5) Feature: control de acceso (login admin con 3 intentos)
# -----------------------------------------------------------------------------
echo ">> feature/control_acceso"
git checkout -q -b feature/control_acceso develop
commit "feat(auth): autenticacion de administrador con maximo 3 intentos"
git checkout -q develop
git merge --no-ff --no-edit feature/control_acceso >/dev/null
echo "  merge feature/control_acceso -> develop (branch conservado)"

# -----------------------------------------------------------------------------
# 6) Feature: alta de doctores
# -----------------------------------------------------------------------------
echo ">> feature/alta_doctor"
git checkout -q -b feature/alta_doctor develop
commit "feat(doctor): registro y listado de doctores"
git checkout -q develop
git merge --no-ff --no-edit feature/alta_doctor >/dev/null
echo "  merge feature/alta_doctor -> develop (branch conservado)"

# -----------------------------------------------------------------------------
# 7) Feature: alta de pacientes
# -----------------------------------------------------------------------------
echo ">> feature/alta_paciente"
git checkout -q -b feature/alta_paciente develop
commit "feat(paciente): registro y listado de pacientes (incluye telefono)"
git checkout -q develop
git merge --no-ff --no-edit feature/alta_paciente >/dev/null
echo "  merge feature/alta_paciente -> develop (branch conservado)"

# -----------------------------------------------------------------------------
# 8) Feature: crear cita (asocia doctor + paciente)
# -----------------------------------------------------------------------------
echo ">> feature/crear_cita"
git checkout -q -b feature/crear_cita develop
commit "feat(cita): creacion de citas asociando doctor y paciente"
git checkout -q develop
git merge --no-ff --no-edit feature/crear_cita >/dev/null
echo "  merge feature/crear_cita -> develop (branch conservado)"

# -----------------------------------------------------------------------------
# 9) Feature: gestion de archivos y manejo de excepciones
# -----------------------------------------------------------------------------
echo ">> feature/gestion_db"
git checkout -q -b feature/gestion_db develop
commit "feat(util): validacion/regeneracion de db/ y manejo centralizado de errores"
git checkout -q develop
git merge --no-ff --no-edit feature/gestion_db >/dev/null
echo "  merge feature/gestion_db -> develop (branch conservado)"

# -----------------------------------------------------------------------------
# 10) Feature: empaquetado FAT JAR
# -----------------------------------------------------------------------------
echo ">> feature/fat_jar"
git checkout -q -b feature/fat_jar develop
commit "build: configuracion de FAT JAR portable con maven-shade-plugin"
git checkout -q develop
git merge --no-ff --no-edit feature/fat_jar >/dev/null
echo "  merge feature/fat_jar -> develop (branch conservado)"

# -----------------------------------------------------------------------------
# 11) Promover develop -> master (version final) y crear tag v1.0
# -----------------------------------------------------------------------------
echo ">> Promoviendo develop -> master y creando tag v1.0"
git checkout -q master
git merge --no-ff --no-edit develop >/dev/null
git tag -a v1.0 -m "Version estable 1.0 - Sistema de Citas Medicas"
echo "  tag v1.0 creado en master"

# -----------------------------------------------------------------------------
# Resumen
# -----------------------------------------------------------------------------
echo ""
echo "=============================================================="
echo " Repositorio listo. Estructura generada:"
echo "--------------------------------------------------------------"
git branch
echo "--------------------------------------------------------------"
echo " Tags:"; git tag
echo "=============================================================="
echo ""
echo " Branches de funcionalidad CONSERVADOS (no se borraron)."
echo " develop = todos los commits del desarrollo."
echo " master  = version final + tag v1.0."
echo ""
echo " Para subir a GitHub (con TUS credenciales):"
echo "   git remote add origin https://github.com/USUARIO/REPO.git"
echo "   git push -u origin --all"
echo "   git push origin --tags"
