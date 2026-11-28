SUMMARY = "Recipes for telemetry-report application"
#PN = "telemetry-report"
#PV = "1.0"
PN = "${@bb.parse.vars_from_file(d.getVar('FILE', False),d)[0] or 'defaultpkgname'}"
PV = "${@bb.parse.vars_from_file(d.getVar('FILE', False),d)[1] or '1.0'}"
PROVIDES = "virtual/tel"

SRC_URI = " \
          git://github.com/dorusrdt/telemetry-report.git;protocol=https;branch=main;tag=v1.0 \
          http://127.0.0.1:8000/measurements.csv;name=dataset;downloadfilename=measurements.csv;subdir=data \
          file://0001-feat-Adding-new-data.patch;subdir=patches \
          file://0001-feat-Licensing-src-main.c-file.patch;subdir=patches \
          "
	
SRCREV = "4f431987f32a8ccc85d08be06fb6d383e45ee631"
SRC_URI[dataset.sha256sum] = "1d37ed5e11239735789f42ea928ec5caeaef87de7e9e52e47e7669efaa9d178b"

python do_fetch() {
    urls = (d.getVar("SRC_URI") or "").split()
    fetcher = bb.fetch.Fetch(urls, d)
    fetcher.download()
}
do_fetch[network] = "1"

UNPACKDIR = "${WORKDIR}/unpacked"
python do_unpack() {
    bb.plain("unpack task init ...")
    urls = (d.getVar("SRC_URI") or "").split()
    fetcher = bb.fetch.Fetch(urls, d)
    fetcher.unpack(d.getVar("UNPACKDIR"))
}
do_unpack[dirs] = "${UNPACKDIR}"

S = "${UNPACKDIR}/git"

do_patch() {
    patch -p1 -d "${UNPACKDIR}/data" \
        < "${UNPACKDIR}/patches/0001-feat-Adding-new-data.patch"
    git -C "${S}" apply "${UNPACKDIR}/patches/0001-feat-Licensing-src-main.c-file.patch"
}

do_configure() {
    #install -d "${D}"
    install -d "${D}${bindir}" "${D}${libdir}" "${D}${shareddir}"
    install -d "${B}"
}

do_compile() {
    echo "compile"
    ${CC} ${CFLAGS} -I"${S}/include" -fPIC \
    -c "${S}/src/telemetry.c" -o "${B}/telemetry.o"
    ${CC} -shared -o "${B}/libtelemetry.so" "${B}/telemetry.o"
    ${CC} ${CFLAGS} -I"${S}/include" "${S}/src/main.c" "-L${B}" \
    -ltelemetry -o "${B}/telemetry-report"
}

do_install() {
    cp "${B}/telemetry-report" "${D}${bindir}"
    cp "${B}/libtelemetry.so" "${D}${libdir}"
    cp "${UNPACKDIR}/data/measurements.csv" "${D}${shareddir}"

}

do_archive() {
    tar -C "${D}" -cJf "${WORKDIR}/${PN}-${PV}.tar.xz" .
}


python do_build() {
    bb.plain("telemetry-report build")
}
unset do_build[nostamp]
inherit need-helper need-hello

addtask fetch before do_build
addtask unpack after do_fetch before do_build
addtask patch after do_unpack before do_build
addtask configure after do_patch before do_build
addtask compile after do_configure before do_build
addtask install after do_compile before do_build
addtask archive after do_install before do_build
