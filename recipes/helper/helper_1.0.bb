SUMMARY = "Recette requise par hello"
PN = "helper"
PV = "1.0"

PROVIDES += "virtual-demo"

DEFAULT_PREFERENCE = "-1"
python do_build() {
    bb.plain("Construction de helper")
}

