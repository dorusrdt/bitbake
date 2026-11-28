SUMMARY = "Première recette de démonstration"
PN = "hello"
PV = "1.0"

SRC_URI = "git://github.com/dorusrdt/bb-practice.git;protocol=https;branch=main;tag=v1.0"
SRCREV = "c9fbf8c7ecc10b88cbe4d3c7afab604437d07dfa"

PROVIDES += "hello"

python do_fetch() {
    urls = (d.getVar("SRC_URI") or "").split()
    fetcher = bb.fetch.Fetch(urls, d)
    fetcher.download()
}

# S indique aux futures tâches où se trouve le code source prêt à utiliser.

UNPACKDIR = "${WORKDIR}/unpacked"

#S indique aux tâches suivantes quel dossier contient les sources.
S = "${UNPACKDIR}/git"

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

do_unpack[dirs] = "${UNPACKDIR}"

addtask unpack after do_fetch before do_prepare

#Dans la configuration Yocto/OpenEmbedded, cette autorisation est ajoutée explicitement 
#dans base.bbclass avec do_fetch[network] = "1". Ton exercice utilise le BitBake générique
# et son base.bbclass ne fournit pas cette déclaration. Le manuel décrit le marqueur [network]
# dans la documentation des tâches.
do_fetch[network] = "1"

addtask fetch before do_prepare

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
#overide a base.bbclass pour que bb ajoute les stamp respective au do_build
unset do_build[nostamp]
addtask prepare before do_build
