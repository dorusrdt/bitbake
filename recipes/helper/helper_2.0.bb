SUMMARY = "Version 2 du fournisseur helper"
PN = "helper"
PV = "2.0"

# La même capacité virtuelle que helper_1.0; BitBake choisit une version/provider
# selon les préférences et la version disponibles.
PROVIDES += "virtual-demo"
#DEFAULT_PREFERENCE = "-1"

# Tâche de démonstration associée à cette version de la recette.
python do_build() {
    bb.plain("Construction de helper version 2.0")
}

# Retire le nostamp hérité de la base générique afin d'observer les stamps.
unset do_build[nostamp]
