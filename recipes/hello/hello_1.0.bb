SUMMARY = "Première recette de démonstration"
PN = "hello"
PV = "1.0"

# hello fournit son code par Git, avec une révision fixée pour rendre le fetch reproductible.
SRC_URI = "git://github.com/dorusrdt/bb-practice.git;protocol=https;branch=main;tag=v1.0"
SRCREV = "c9fbf8c7ecc10b88cbe4d3c7afab604437d07dfa"

# Cette recette est un provider de hello (nom identique ici) et des tâches de préparation,
# sans rapport avec le provider virtual-demo utilisé comme dépendance d'apprentissage.
PROVIDES += "hello"

# Tâche fetch définie par l'exercice, utilisant l'API Fetch de BitBake sur toutes les URI.
python do_fetch() {
    urls = (d.getVar("SRC_URI") or "").split()
    fetcher = bb.fetch.Fetch(urls, d)
    fetcher.download()
}

# UNPACKDIR contient le checkout matérialisé à partir du dépôt bare dans DL_DIR.
UNPACKDIR = "${WORKDIR}/unpacked"
# S pointe sur le sous-dossier Git utilisé par do_prepare.
S = "${UNPACKDIR}/git"

# do_unpack consomme le cache local; il ne retélécharge pas le dépôt si le fetch est satisfait.
python do_unpack() {
    urls = (d.getVar("SRC_URI") or "").split()
    fetcher = bb.fetch.Fetch(urls, d)
#-------------------------------------------------------------#
    #unpackdir = d.getVar("UNPACKDIR") 
    #Lit la valeur de UNPACKDIR dans les métadonnées. Dans notre recette, on l’a définie ainsi :
    #bb.utils.mkdirhier(unpackdir)
#-------------------------------------------------------------#
#    fetcher.unpack("UNPACKDIR")
    fetcher.unpack(d.getVar("UNPACKDIR"))
}

# Varflag BitBake [dirs]: créer ce répertoire et exécuter la tâche depuis celui-ci.
do_unpack[dirs] = "${UNPACKDIR}"

addtask unpack after do_fetch before do_prepare

# Autorise le réseau pour cette tâche personnalisée. Dans OE, les classes de base
# configurent ce varflag pour do_fetch; ici, on doit le déclarer dans la recette.
do_fetch[network] = "1"

addtask fetch before do_prepare

# Tâches de démonstration; do_prepare lit le fichier depuis S.
python do_build() {
    bb.plain("Hello depuis la tâche do_build")
}

python do_prepare() {
    import os
    source = os.path.join(d.getVar("S"), "hello.txt")
    with open(source, "r", encoding="utf-8") as f:
        bb.plain("Contenu source : " + f.read().strip())
}


inherit need-helper
# La classe base générique met do_build[nostamp] à 1; unset permet ici à BitBake
# de poser un stamp et de réutiliser cette tâche quand ses entrées n'ont pas changé.
unset do_build[nostamp]
addtask prepare before do_build
