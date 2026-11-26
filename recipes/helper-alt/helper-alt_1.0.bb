SUMMARY = "Autre fournisseur de virtual-demo"
PN = "helper-alt"
PV = "1.0"

PROVIDES += "virtual-demo"

python do_build() {
    bb.plain("Construction de helper-alt")
}
