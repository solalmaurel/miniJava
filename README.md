# miniJava

Compilateur pour un sous-ensemble du langage Java, qui produit du bytecode **TAM** (Tree-based Abstract Machine). Le dépôt contient également un compilateur **MiniC**, partageant une partie de l’infrastructure (AST, couche TAM, utilitaires).

---

## Vue d’ensemble

- **Entrée** : programmes miniJava (fichiers `.mjava`) ou MiniC (fichiers `.bloc`).
- **Chaîne** : lexer/parser ANTLR 4 → AST → génération de code TAM.
- **Sortie** : fichiers `.tam` exécutables par la machine virtuelle TAM (`runtam.jar`).

Le langage miniJava reprend la structure objet de Java : classes, héritage, méthodes, constructeurs, attributs, visibilité (`public` / `private` / `protected`), membres `static` et `final`, classes et méthodes `abstract`, etc.

---

## Fonctionnalités du langage miniJava

| Catégorie | Détails |
|-----------|--------|
| **Classes** | Déclaration, héritage (`extends`), classes abstraites |
| **Visibilité** | `public`, `private`, `protected` |
| **Membres** | Attributs d’instance et de classe, méthodes, constructeurs |
| **Modificateurs** | `static`, `final`, `abstract` |
| **Point d’entrée** | Classe principale avec `public static void main(String[] args)` |
| **Types** | `int`, `float`, `boolean`, `char`, `String`, `void`, types classe, tableaux |
| **Contrôle** | `if` / `else`, `while`, `return` |
| **Expressions** | Opérateurs arithmétiques et logiques, `new`, accès attributs/méthodes, `this`, `super` |
| **E/S** | Instruction `print` pour l’affichage |

---


## Prérequis

- **Java** (JDK 8+)
- **Apache Ant**
- Fichiers dans `tools/` : ANTLR, Commons Lang/Text, `runtam.jar` (déjà présents dans le dépôt)

---

## Utilisation

### MiniJava

**Générer le lexer/parser à partir des grammaires :**

```bash
ant -f minijava-build.xml generate
```

**Compiler le compilateur :**

```bash
ant -f minijava-build.xml compile
```

**Compiler un programme miniJava vers TAM :**

```bash
java -cp "bin/cls;tools/commons-lang3-3.12.0.jar;tools/commons-text-1.9.jar;tools/antlr-4.13.1-complete.jar;%CLASSPATH%" fr.n7.stl.minijava.Driver tests-miniJ/test00.mjava
```

Sous Linux/macOS, remplacer `;` par `:` et `%CLASSPATH%` par `$CLASSPATH`.

Un fichier `test00.tam` est produit dans le répertoire courant.

**Exécuter le code TAM :**

```bash
java -jar tools/runtam.jar test00.tam
```

(ou `runtam.jar` à la racine si une copie y figure)

### MiniC

**Générer le lexer/parser :**

```bash
ant generate
```

**Compiler le compilateur :**

```bash
ant compile
```

**Compiler un programme MiniC vers TAM :**

```bash
java -cp "bin/cls;tools/commons-lang3-3.12.0.jar;tools/commons-text-1.9.jar;tools/antlr-4.13.1-complete.jar;%CLASSPATH%" fr.n7.stl.minic.Driver <fichier.bloc>
```

**Exécuter le TAM généré :**

```bash
java -jar tools/runtam.jar <fichier.tam>
```

---

## Licence et contexte

Projet pédagogique (N7). Les outils externes sont soumis à leurs propres licences.
