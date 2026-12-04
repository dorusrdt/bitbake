SUMMARY = "Recette requise par hello"
PN = "helper"
PV = "1.0"

# Ce provider réel annonce qu'il peut satisfaire le nom virtuel virtual-demo.
PROVIDES += "virtual-demo"

# DEFAULT_PREFERENCE peut départager les versions/providers; commenté ici,
# il n'ajoute aucune préférence négative à cette recette.
#DEFAULT_PREFERENCE = "-1"
# Tâche simplifiée: elle représente le travail d'une recette, pas une bibliothèque.
python do_build() {
    bb.plain("Construction de helper")
}

# Retire le nostamp hérité de la base générique afin d'observer les stamps.
unset do_build[nostamp]
