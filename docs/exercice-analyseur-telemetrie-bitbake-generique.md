# Exercice : construire un analyseur de mesures avec BitBake generique

## Contexte

Tu connais maintenant les mecanismes principaux de BitBake et tu as deja pratique
les recettes, les providers, les dependances, les sources Git et HTTP, les taches,
les stamps et les caches. Cet exercice rassemble ces notions autour d'un petit
programme C, avec une organisation inspiree d'OpenEmbedded.

Le projet reste volontairement base sur le BitBake generique de
`~/bitbake/bbdev`. Il ne s'agit pas de construire une image Yocto ni de reproduire
OpenEmbedded-Core.

## Enonce

Construire `telemetry-report`, un outil C qui lit un fichier CSV contenant des
mesures de capteurs (horodatage, temperature, humidite) et affiche, pour chaque
grandeur, le nombre de mesures ainsi que les valeurs minimale, maximale et
moyenne.

Le programme doit utiliser une petite bibliotheque partagee C,
`libtelemetry.so`, pour lire et analyser les mesures. Le resultat de la
construction doit etre installe dans une arborescence de staging, puis rassemble
dans une archive `.tar.xz` que l'on peut extraire et tester.

Le graphe de taches visera une sequence inspiree d'OpenEmbedded :

`do_fetch -> do_unpack -> do_patch -> do_configure -> do_compile -> do_install -> do_archive -> do_build`

Le build doit aussi avoir une dependance BitBake sur le provider `virtual-demo`
deja explore dans le projet, afin de revisiter le choix du provider et l'ordre
d'execution entre recettes.

## Organisation visee

Organise les nouvelles metadonnees selon une convention proche d'une couche OE.
Les noms exacts restent adaptables a la configuration actuelle de `BBFILES`.

```text
bb-practice/
|-- conf/
|-- classes/
|-- recipes-apps/
|   `-- telemetry-report/
|       |-- telemetry-report_1.0.bb
|       `-- files/
|           `-- 0001-report-format.patch
|-- downloads/
|-- tmp/
`-- docs/
```

Les sources C en amont comprennent le programme, l'implementation de
`libtelemetry.so` et son en-tete. Elles sont versionnees dans Git. Le fichier CSV
de demonstration est une source distante distincte, telechargee avec un
checksum. Le patch local modifie un detail visible du rapport.

## Exigences fonctionnelles

- L'outil accepte un chemin de fichier CSV et signale clairement les lignes
  invalides ou les erreurs de lecture.
- La bibliotheque expose une interface C simple pour lire les mesures et
  calculer les statistiques.
- L'executable est lie dynamiquement a `libtelemetry.so`.
- `do_install` installe l'executable, la bibliotheque et les donnees de
  demonstration sous une arborescence de staging, sans ecrire dans `/usr` sur
  l'hote.
- `do_archive` cree une archive nommee a partir de cette arborescence.
- Apres extraction de l'archive, l'executable et sa bibliotheque doivent pouvoir
  etre testes ensemble. Le mecanisme de recherche de la bibliotheque doit etre
  explique; ne suppose pas que l'hote l'a deja installee.

## Exigences BitBake

1. **Environnement et metadata**
   - Garder une configuration de build separee des sources C.
   - Organiser la recette et ses fichiers de support comme une petite couche
     inspiree d'OE.
   - Adapter les motifs de recherche de recettes si la nouvelle organisation
     n'est pas couverte par `BBFILES`.
   - Verifier que BitBake indexe et parse la recette sans erreur avant de lancer
     la construction.

2. **Dependances et providers**
   - Declarer la dependance de construction sur `virtual-demo`.
   - Utiliser le provider prefere deja configure et verifier lequel BitBake a
     selectionne.
   - Montrer dans le graphe que la tache du provider requise se termine avant
     la tache du programme qui en depend.

3. **Sources**
   - Recuperer le code C depuis un depot Git avec une revision immuable.
   - Recuperer les donnees de demonstration via une source HTTP avec un checksum
     SHA-256.
   - Garder les sources telechargees dans `DL_DIR`; verifier le comportement
     lors d'un second build.
   - Explorer une configuration de miroir (`PREMIRRORS` ou un mecanisme adapte
     au fetcher utilise) et expliquer ce qu'elle change.
   - Appliquer le patch local pendant `do_patch`.

4. **Taches et incrementalite**
   - Definir explicitement les taches du graphe ci-dessus et leurs dependances.
   - Faire de `do_build` la cible par defaut qui depend du resultat final.
   - Examiner le graphe genere et les logs des taches.
   - Refaire un build sans changement, puis modifier une entree pertinente et
     observer quelles taches sont relancees.
   - Utiliser les stamps et les signatures disponibles dans BitBake generique
     pour expliquer les reutilisations observees.

## Indications

- Dans BitBake generique, le moteur sait parser des taches et les ordonnancer,
  mais il ne fournit pas a lui seul les implementations OE de `do_compile`,
  `do_install` ou `do_package`. Les corps de taches de cet exercice sont a
  ecrire pour l'exercice.
- Pour rester honnete sur l'analogie, l'archive est creee par une tache
  pedagogique `do_archive`. Ce n'est pas un paquet OE : il n'y a ni metadonnees
  de paquet, ni resolution de dependances runtime, ni construction de rootfs.
- La sequence de noms et l'organisation des repertoires s'inspirent d'OE, mais
  le contenu exact des taches n'est pas celui des classes OE.
- La liaison dynamique entre l'executable et la bibliotheque est reelle au
  niveau C/Linux. En revanche, BitBake generique ne va pas en deduire un
  `RDEPENDS` comme le ferait le systeme de packaging OpenEmbedded.
- La dependance `virtual-demo` sert ici a revisiter le graphe de construction
  et le choix d'un provider. Ne la presente pas comme une dependance runtime de
  l'application.
- Le handler de signatures deja utilise dans le projet permet d'etudier les
  stamps et les signatures de base. Le Hash Equivalence d'OpenEmbedded, avec son
  integration SSTATE et son service, n'est pas implemente par cet exercice.
- Ne supprime pas `downloads/` ou `tmp/` pour tester une hypothese sans avoir
  d'abord observe leur contenu et identifie l'effet attendu.

## Jalons de travail

Avance par petites validations. A chaque jalon, consigne la commande executee,
le resultat observe et ce que tu en deduis.

1. La recette est trouvee et parse sans erreur.
2. La selection du provider et le graphe de dependances sont compris.
3. Les sources Git et HTTP sont recuperees et verifiees.
4. Le patch est applique et les taches de preparation sont visibles.
5. La bibliotheque et l'executable sont compiles.
6. Les fichiers sont installes dans la zone de staging, puis archives.
7. L'archive extraite est testee, puis un second build permet d'observer les
   stamps et les reutilisations.
8. Le role du miroir, de `DL_DIR` et les limites concernant SSTATE et Hash
   Equivalence sont expliques avec tes propres observations.

## Ce qui sera considere comme reussi

- Le rapport calcule les statistiques attendues pour le CSV de demonstration.
- L'executable utilise bien la bibliotheque partagee construite par l'exercice.
- L'archive contient uniquement les fichiers installes par le projet et peut
  etre testee apres extraction.
- Le graphe, les dependances, le provider, le fetch, le checksum, le cache des
  telechargements et le comportement incremental sont expliques a partir des
  sorties BitBake.
- Les differences entre BitBake generique et OpenEmbedded sont clairement
  distinguees; aucune equivalence de packaging ou de Hash Equivalence n'est
  revendiquee.

## Correction

La correction n'est volontairement pas incluse ici. Elle sera donnee apres tes
essais, jalon par jalon, en partant de tes fichiers et des sorties que tu
partageras. Si tu bloques, demande d'abord un indice sur le jalon concerne.
