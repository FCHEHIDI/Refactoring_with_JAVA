# Livrable attendu

## 🎯 Objectif du Test

Vous disposez de **8 heures** pour refactorer un code legacy tout en garantissant sa non-régression fonctionnelle. Ce document décrit précisément ce que vous devez livrer à la fin de votre journée de travail.


---

## 📦 Livrables Obligatoires

### 1. Dépôt Git Complet

Vous devez fournir un dépôt Git (GitHub, GitLab, ou archive .zip avec historique `.git`) contenant :

* ✅ Le code legacy **inchangé** (pour référence)
* ✅ Votre code refactoré **fonctionnel**
* ✅ Les tests de régression qui **passent**
* ✅ La documentation **complète**
* ✅ Un historique Git **propre et lisible**


---

## 📁 Structure du Dépôt Attendue

```
votre-depot/
│
├── README.md                       ⭐ OBLIGATOIRE
├── .gitignore                      ⭐ OBLIGATOIRE
├── <fichier(s) de configuration>   ⭐ OBLIGATOIRE (package.json, pom.xml, composer.json, requirements.txt, etc.)
│
├── legacy/                         ⭐ NE PAS MODIFIER
│   ├── <script_legacy>             (fourni, ne pas toucher)
│   ├── data/                       (fourni, ne pas toucher)
│   └── expected/
│       └── report.txt              (à générer lors du 1er test)
│
├── src/                            ⭐ À CRÉER - Votre code refactoré
│   └── ...                         (organisez comme vous le souhaitez)
│
└── tests/                          ⭐ À CRÉER - Vos tests
    └── ...                         (organisez comme vous le souhaitez)
```

### Règles de Structure

| Élément | Statut | Contrainte |
|----|----|----|
| `legacy/` | **Fourni** | ❌ Ne pas modifier, ne pas supprimer |
| `legacy/data/` | **Fourni** | ❌ Ne pas modifier les CSV |
| `src/` | **À créer** | ✅ Organisez librement selon vos choix |
| `tests/` | **À créer** | ✅ Organisez librement selon vos choix |
| `README.md` | **À créer** | ⭐ Obligatoire, voir template ci-dessous |


---

## 1️⃣ Code Refactoré

### Critères d'Évaluation

Votre code sera évalué sur :

#### **Lisibilité et Maintenabilité**

- [ ] Nommage clair et explicite (variables, fonctions, classes)
- [ ] Fonctions/méthodes courtes et ciblées (pas de fonctions > 50 lignes)
- [ ] Pas de duplications de code
- [ ] Commentaires pertinents uniquement (le code doit se comprendre seul)

#### **Architecture et Organisation**

- [ ] Séparation claire des responsabilités (parsing, calculs, formatage, I/O)
- [ ] Modules/classes cohérents
- [ ] Dépendances claires et minimales
- [ ] Structure de fichiers logique

#### **Qualité Technique**

- [ ] Typage fort (types, interfaces, classes selon le langage)
- [ ] Gestion d'erreurs explicite (pas de try/catch vides)
- [ ] Élimination des "magic numbers" (constantes nommées)
- [ ] Isolation des effets de bord (I/O séparés de la logique)

#### **Testabilité**

- [ ] Fonctions pures facilement testables
- [ ] Pas de dépendances globales cachées
- [ ] Injection de dépendances claire (si applicable)

### Contraintes Techniques

| ✅ Autorisé | ❌ Interdit |
|----|----|
| Extraire des fonctions/méthodes | Changer le comportement observable |
| Créer des classes/modules | Modifier les fichiers CSV |
| Ajouter des constantes nommées | Changer le format du rapport |
| Ajouter des types/interfaces | Ajouter de nouvelles fonctionnalités |
| Réorganiser la structure | Supprimer des cas limites gérés |
| Améliorer la gestion d'erreurs | Modifier `legacy/` |
| Utiliser des bibliothèques standards | Utiliser des frameworks lourds (ORM, etc.) |


---

## 2️⃣ Tests de Régression

### Tests Obligatoires

#### **Test Golden Master** ⭐ CRITIQUE

Vous **devez** avoir un test qui :


1. Exécute le script **legacy** (fourni)
2. Capture sa sortie complète
3. La sauvegarde comme référence (`legacy/expected/report.txt`)
4. Exécute **votre** code refactoré avec les mêmes données
5. Compare les deux sorties **caractère par caractère**
6. **Passe** si les sorties sont strictement identiques

**Exemple de validation :**

```
Sortie Legacy  : "Customer: Alice (C001)\nSubtotal: 35.00\n..."
Sortie Refactoré : "Customer: Alice (C001)\nSubtotal: 35.00\n..."
                   ✅ IDENTIQUES → Test PASSE
```

#### **Tests Unitaires** (recommandé)

Testez individuellement vos fonctions pures :

* Calculs de remises
* Calculs de taxes
* Calculs de frais de port
* Formatage de montants
* Parsing de données

#### **Tests d'Intégration** (optionnel mais valorisé)

Testez des flux complets avec des jeux de données variés.

### Critères d'Évaluation

- [ ] Le test golden master existe et passe
- [ ] Les tests sont exécutables facilement (commande documentée)
- [ ] Les tests sont clairs et bien nommés
- [ ] Couverture des cas limites identifiés
- [ ] Pas de tests fragiles (dépendants de l'ordre, du hasard, etc.)

### Instructions d'Exécution Attendues

Votre README doit permettre de lancer les tests avec **une seule commande** :

```bash
# Exemples selon le langage

npm test           # TypeScript/JavaScript

pytest             # Python

mvn test           # Java

composer test      # PHP
```


---

## 3️⃣ Documentation

### [README.md](http://README.md) ⭐ OBLIGATOIRE

Votre `README.md` doit contenir **au minimum** :

#### **1. Installation**

```markdown
## Installation

### Prérequis
- [Langage] version X.X
- [Gestionnaire] version Y.Y

### Commandes
```bash
# Commandes pour installer les dépendances
```

```

#### **2. Exécution**
```markdown
## Exécution

### Exécuter le code refactoré
```bash
# Commande pour lancer votre code
```

### Exécuter les tests

```bash
# Commande pour lancer tous les tests
```

### Comparer avec le legacy (validation)

```bash
# Commande pour comparer les sorties
```

```

#### **3. Choix de Refactoring**

Expliquez vos **décisions principales** :

```markdown
## Choix de Refactoring

### Problèmes Identifiés dans le Legacy

1. **[Nom du smell]** : [Description concise]
   - Impact : [pourquoi c'était problématique]

2. **[Autre smell]** : [Description]
   - Impact : [...]

### Solutions Apportées

1. **[Amélioration 1]** : [Ce que vous avez fait]
   - Justification : [pourquoi ce choix]

2. **[Amélioration 2]** : [Ce que vous avez fait]
   - Justification : [...]

### Architecture Choisie

[Décrivez brièvement comment vous avez organisé votre code]
- Modules/packages créés
- Rôle de chaque module
- Flux de données

### Exemples Concrets

**Exemple 1 : [Nom du refactoring]**
- Problème : [code smell spécifique]
- Solution : [approche retenue]

**Exemple 2 : [Autre refactoring]**
- ...
```

#### **4. Limites et Améliorations Possibles**

```markdown
## Limites et Améliorations Futures

### Ce qui n'a pas été fait (par manque de temps)
- [ ] [Amélioration souhaitée]
- [ ] [Autre amélioration]

### Compromis Assumés
- [Compromis 1] : [justification]
- [Compromis 2] : [justification]

### Pistes d'Amélioration Future
- [Idée 1]
- [Idée 2]
```

### Critères de Qualité

| Critère | ✅ Bon | ❌ Insuffisant |
|----|----|----|
| **Clarté** | Instructions précises, testables | Instructions vagues, ambiguës |
| **Complétude** | Toutes les sections présentes | Sections manquantes |
| **Justifications** | Choix expliqués et argumentés | Liste de changements sans contexte |
| **Honnêteté** | Limites reconnues | Prétend avoir tout fait parfaitement |
| **Professionnalisme** | Structuré, relisé, sans fautes | Brouillon, non structuré |


---

## 4️⃣ Historique Git

### Commits Attendus

Votre historique Git doit être **propre et lisible**. Attendu **minimum** :

```
commit 6: docs: complete README with refactoring choices

commit 5: refactor: isolate I/O operations from business logic

commit 4: refactor: extract calculator functions for discounts

commit 3: refactor: create typed models for entities

commit 2: refactor: extract CSV parsing into dedicated module

commit 1: test: add golden master regression test

commit 0: chore: initial setup with legacy code
```

### Bonnes Pratiques

#### ✅ Commits Atomiques

* Chaque commit = **une seule idée/changement**
* Si vous devez utiliser "et" dans le message, c'est qu'il faut séparer

#### ✅ Messages Clairs

Format recommandé :

```
<type>: <description courte>

[Corps optionnel avec détails]
```

Types suggérés :

* `test:` - Ajout/modification de tests
* `refactor:` - Refactoring sans changement de comportement
* `docs:` - Documentation
* `core:` - Configuration, outillage

#### ❌ À Éviter

* Commits massifs : "refactor everything"
* Messages vagues : "fix", "update", "wip"
* Commits de debug : "test", "ça marche pas", "essai 3"
* Historique sale avec 50 micro-commits

### Validation

Un bon historique doit permettre de :

* Comprendre l'évolution du refactoring
* Identifier facilement chaque amélioration
* Revenir en arrière si nécessaire (bisect)


---

## 5️⃣ Hygiène de Code

### Outils de Qualité

Selon votre langage, utilisez les outils standards :

| Langage | Formatter | Linter | Type Checker |
|----|----|----|----|
| **TypeScript** | Prettier | ESLint | TypeScript Compiler |
| **Python** | Black | Flake8/Pylint | Mypy |
| **PHP** | PHP-CS-Fixer | PHPStan/Psalm | - |
| **Java** | Google Java Format | Checkstyle | Compiler |

### Attendu

- [ ] Code formaté de manière cohérente
- [ ] Pas de warnings du linter (ou justifiés)
- [ ] Configuration des outils fournie (`.eslintrc`, `pyproject.toml`, etc.)
- [ ] Pas de code commenté en masse
- [ ] Pas de console.log/print de debug oubliés


---


## ⏱️ Gestion du Temps Suggérée

| Temps | Activité | Livrable |
|----|----|----|
| **H0-H1** | Lecture, compréhension du legacy, setup environnement | Environnement fonctionnel |
| **H1-H2** | Écriture test golden master | Test qui capture le comportement |
| **H2-H5** | Refactoring itératif (petites étapes + tests verts) | Code refactoré progressivement |
| **H5-H6** | Tests unitaires supplémentaires | Suite de tests robuste |
| **H6-H7** | Documentation (README, justifications) | Documentation complète |
| **H7-H8** | Relecture, nettoyage, validation finale | Dépôt prêt à livrer |


---

## ✅ Checklist Finale (avant de livrer)

### Code

- [ ] Le code legacy est intact dans `legacy/`
- [ ] Mon code refactoré est dans `src/`
- [ ] Le code compile/s'exécute sans erreur
- [ ] Aucun fichier temporaire ou généré n'est commité

### Tests

- [ ] Le test golden master existe et **passe**
- [ ] Les tests s'exécutent avec une commande simple
- [ ] Tous les tests passent (pas de skip ou pending)
- [ ] Les tests sont documentés dans le README

### Documentation

- [ ] `README.md` existe et est complet
- [ ] Les commandes d'installation sont testées
- [ ] Les choix de refactoring sont expliqués
- [ ] Les limites sont reconnues honnêtement

### Git

- [ ] L'historique est propre (pas de "wip", "test", etc.)
- [ ] Les messages de commit sont clairs
- [ ] Au moins 3-5 commits significatifs
- [ ] Le `.gitignore` est configuré

### Qualité

- [ ] Le code est formaté (prettier/black/etc.)
- [ ] Pas de warnings du linter (ou justifiés)
- [ ] Pas de console.log/print de debug
- [ ] Les variables ont des noms explicites


---

## 📤 Format de Livraison

### Option 1 : Dépôt Git Distant (Recommandé)

* GitHub / GitLab public ou privé (avec accès pour le correcteur)
* URL à fournir : `https://github.com/votre-username/order-report-refactoring`

### Option 2 : Archive

* Créer une archive `.zip` **incluant le dossier** `**.git**`
* Nommer : `prenom-nom-refactoring-legacy.zip`
* S'assurer que l'historique Git est présent

### Contenu Minimal Requis

```
✅ README.md (complet)
✅ Code refactoré dans src/
✅ Tests fonctionnels dans tests/
✅ Fichiers de configuration (package.json, pom.xml, etc.)
✅ .gitignore
✅ Historique Git propre (.git/)
✅ legacy/ intact
```


---

## ❓ Questions Fréquentes

**Q: Puis-je utiliser des bibliothèques externes ?**\nR: Oui, tant qu'elles sont standards et pertinentes (ex: bibliothèque de tests, CSV parser). Évitez les frameworks lourds non nécessaires.

**Q: Dois-je tout refactorer ?**\nR: Priorisez les smells critiques. Mieux vaut un refactoring partiel mais propre qu'un refactoring complet bâclé.

**Q: Que faire si je trouve un bug dans le legacy ?**\nR: Documentez-le dans le README, mais **ne le corrigez pas**. Le test de régression doit préserver le comportement existant, bugs inclus.

**Q: Puis-je changer l'ordre des lignes du rapport ?**\nR: Non, la sortie doit être identique caractère par caractère.

**Q: Combien de fichiers/modules créer ?**\nR: C'est votre choix d'architecture. Justifiez-le dans le README.

**Q: Les tests unitaires sont-ils obligatoires ?**\nR: Le test golden master est obligatoire. Les tests unitaires sont fortement recommandés (comptent dans les 20% "qualité des tests").


---

## 🎯 Résumé : Ce qui Compte le Plus


1. **Le test golden master doit passer** ✅
2. **Le comportement observable est préservé** ✅
3. **Le code est significativement plus lisible** ✅
4. **Les choix sont documentés et justifiés** ✅
5. **L'historique Git raconte une histoire** ✅

**Bonne chance ! 🚀**



---


# Dépôt legacy 


[java.zip 8994](attachments/2aef01fe-ac25-4728-b6bd-212db94929ae.zip)


[php.zip 6923](attachments/fccdb87f-94f4-4a78-b532-57c9a13ae20a.zip)


[python.zip 7088](attachments/2ad0d572-47df-42b3-8bdf-fe750bd61197.zip)


[js_ts.zip 11634](attachments/fb217d22-12cb-409b-aa3c-aafd536102c1.zip)