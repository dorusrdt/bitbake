SUMMARY = "Recette requise par hello"
PN = "helper"
PV = "1.0"

PROVIDES += "virtual-demo"

#DEFAULT_PREFERENCE = "-1"
python do_build() {
    bb.plain("Construction de helper")
}

#overide a base.bbclass pour que bb ajoute les stamp respective aux do_build
unset do_build[nostamp]
