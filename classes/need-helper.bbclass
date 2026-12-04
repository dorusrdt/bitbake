# Dépendance de construction sur le provider choisi pour virtual-demo.
DEPENDS += "virtual-demo"
# Pour do_build de la recette qui hérite cette classe, attendre le do_build
# du provider résolu via DEPENDS. C'est une relation entre tâches/recettes,
# pas une bibliothèque liée à telemetry-report.
do_build[deptask] = "do_build"
