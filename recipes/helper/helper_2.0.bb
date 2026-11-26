SUMMARY = "Version 2 du fournisseur helper"
PN = "helper"
PV = "2.0"

PROVIDES += "virtual-demo"
DEFAULT_PREFERENCE = "-1"

python do_build() {
    bb.plain("Construction de helper version 2.0")
}
