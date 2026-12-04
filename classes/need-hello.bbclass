# Dépendance de construction pédagogique sur la recette hello.
DEPENDS += "hello"
# Demande au scheduler que hello.do_build précède le do_build du consommateur.
do_build[deptask] = "do_build"
