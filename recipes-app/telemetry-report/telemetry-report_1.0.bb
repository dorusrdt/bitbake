SUMMARY = "Recipes for telemetry-report application"
#PN = "telemetry-report"
#PV = "1.0"
# PN et PV sont extraits du nom de fichier par l'API Python de BitBake.
# C'est une démonstration explicite; normalement BitBake les déduit déjà du nom
# telemetry-report_1.0.bb.
PN = "${@bb.parse.vars_from_file(d.getVar('FILE', False),d)[0] or 'defaultpkgname'}"
PV = "${@bb.parse.vars_from_file(d.getVar('FILE', False),d)[1] or '1.0'}"
# Nom virtuel exporté par cette recette. Il n'est pas utilisé par la dépendance
# virtual-demo; les deux noms virtuels sont indépendants.
PROVIDES = "virtual/tel"

# SRC_URI rassemble les entrées que le fetcher traite individuellement:
# git:// = dépôt source; https:// = CSV distant; file:// = patchs locaux trouvés via FILESPATH.
# Les paramètres après ; contrôlent le fetch/unpack; subdir indique le sous-dossier d'UNPACKDIR.
SRC_URI = " \
          git://github.com/dorusrdt/telemetry-report.git;protocol=https;branch=main;tag=v1.0 \
          https://source.invalid/measurements.csv;name=dataset;downloadfilename=measurements.csv;subdir=data \
          file://0001-feat-Adding-new-data.patch;subdir=patches \
          file://0001-feat-Licensing-src-main.c-file.patch;subdir=patches \
          "
	
# Commit immuable demandé au fetcher Git; le tag/branch situe et valide la révision.
SRCREV = "4f431987f32a8ccc85d08be06fb6d383e45ee631"
# Checksum de la source HTTP nommée dataset. Il valide le contenu récupéré,
# que celui-ci vienne du cache, d'un prémirror, de l'amont ou de MIRRORS.
SRC_URI[dataset.sha256sum] = "1d37ed5e11239735789f42ea928ec5caeaef87de7e9e52e47e7669efaa9d178b"

# Tâche personnalisée: BitBake générique fournit le moteur Fetch, mais cette recette
# doit déclarer elle-même la tâche qui appelle Fetch.download() sur toutes les URI.
python do_fetch() {
    urls = (d.getVar("SRC_URI") or "").split()
    fetcher = bb.fetch.Fetch(urls, d)
    fetcher.download()
}
# Varflag BitBake autorisant cette tâche à accéder au réseau dans ce build.
do_fetch[network] = "1"

# Destination commune de do_unpack. Le fetcher place chaque source selon son URI:
# checkout Git, data/measurements.csv, patches/*.patch.
UNPACKDIR = "${WORKDIR}/unpacked"
# Tâche personnalisée d'unpack: appelle le fetcher pour toutes les sources.
python do_unpack() {
    bb.plain("unpack task init ...")
    urls = (d.getVar("SRC_URI") or "").split()
    fetcher = bb.fetch.Fetch(urls, d)
    fetcher.unpack(d.getVar("UNPACKDIR"))
}
# Varflag BitBake [dirs]: créer ce répertoire et exécuter la tâche depuis celui-ci.
do_unpack[dirs] = "${UNPACKDIR}"

# S désigne ici le checkout Git, cible du patch C et des commandes de compilation.
# Le CSV est séparé et se trouve sous ${UNPACKDIR}/data.
S = "${UNPACKDIR}/git"

# Patch de données appliqué à data/measurements.csv avec l'outil patch.
# Patch de source appliqué au dépôt dans S avec git apply.
do_patch() {
    patch -p1 -d "${UNPACKDIR}/data" \
        < "${UNPACKDIR}/patches/0001-feat-Adding-new-data.patch"
    git -C "${S}" apply "${UNPACKDIR}/patches/0001-feat-Licensing-src-main.c-file.patch"
}

# Prépare les répertoires de build B et staging D. Pas de système configure
# (CMake/Autotools) dans ce projet; c'est une préparation minimale écrite ici.
do_configure() {
    #install -d "${D}"
    install -d "${D}${bindir}" "${D}${libdir}" "${D}${shareddir}"
    install -d "${B}"
}

# Compilation manuelle pour l'exercice. -I ajoute les headers, -fPIC permet
# de créer la bibliothèque partagée, puis l'exécutable est lié à libtelemetry.so.
do_compile() {
    echo "compile"
    ${CC} ${CFLAGS} -I"${S}/include" -fPIC \
    -c "${S}/src/telemetry.c" -o "${B}/telemetry.o"
    ${CC} -shared -o "${B}/libtelemetry.so" "${B}/telemetry.o"
    ${CC} ${CFLAGS} -I"${S}/include" "${S}/src/main.c" "-L${B}" \
    -ltelemetry -o "${B}/telemetry-report"
}

# Copie les livrables dans D, une racine de staging simulée; rien n'est installé
# dans /usr sur l'hôte. Le contenu de D sert ensuite de racine à l'archive.
do_install() {
    cp "${B}/telemetry-report" "${D}${bindir}"
    cp "${B}/libtelemetry.so" "${D}${libdir}"
    cp "${UNPACKDIR}/data/measurements.csv" "${D}${shareddir}"
    printf '%s\n' "${HASH_EQUIV_DEMO}" > "${D}${shareddir}/hash-equiv-demo.txt"

}
python report_install_unihash() {
    bb.parse.siggen.report_unihash(d.getVar("D"), "install", d)
}

HASH_EQUIV_DEMO = "second"
do_install[vardeps] += "HASH_EQUIV_DEMO"

do_install[postfuncs] += " report_install_unihash"

# Tâche pédagogique, pas le packaging OE: archive le contenu de D en tar.xz
# dans WORKDIR, hors de D pour éviter que l'archive s'inclue elle-même.
do_archive() {
    tar -C "${D}" -cJf "${WORKDIR}/${PN}-${PV}.tar.xz" .
}


# do_build est la cible par défaut. Cette implémentation est locale à l'exercice.
python do_build() {
    bb.plain("telemetry-report build")
}
# La classe base générique marque do_build nostamp; on retire ce flag pour
# observer la réutilisation via stamps dans cet exercice.
unset do_build[nostamp]
# Ces classes ajoutent DEPENDS et la relation deptask à do_build.
inherit need-helper need-hello

# Graphe local: chaque étape est après la précédente, et avant la cible do_build.
# Les noms ressemblent à OE, mais les implémentations ci-dessus sont celles de l'exercice.
addtask fetch before do_build
addtask unpack after do_fetch before do_build
addtask patch after do_unpack before do_build
addtask configure after do_patch before do_build
addtask compile after do_configure before do_build
addtask install after do_compile before do_build
addtask archive after do_install before do_build
