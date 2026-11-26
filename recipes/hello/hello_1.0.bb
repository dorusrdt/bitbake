SUMMARY = "Première recette de démonstration"
PN = "hello"
PV = "1.0"

SRC_URI = "http://127.0.0.1:8000/hello-1.0.txt"
SRC_URI[sha256sum] = "412cd144569eefda4d2ff52175886955d22164861fc063a0d9b0fe5c3df18b93" 

python do_fetch() {
    urls = (d.getVar("SRC_URI") or "").split()
    fetcher = bb.fetch.Fetch(urls, d)
    fetcher.download()
}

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
    bb.plain("Préparation avant build")
}


inherit need-helper
addtask prepare before do_build
