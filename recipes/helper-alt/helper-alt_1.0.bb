SUMMARY = "Autre fournisseur de virtual-demo"
PN = "helper-alt"
PV = "1.0"

# Fournisseur alternatif du même nom virtuel. PREFERRED_PROVIDER_virtual-demo
# peut sélectionner helper ou helper-alt.
PROVIDES += "virtual-demo"

# Tâche simplifiée pour rendre visible le fournisseur finalement construit.
python do_build() {
    bb.plain("Construction de helper-alt")
}
