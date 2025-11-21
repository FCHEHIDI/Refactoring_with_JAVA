# Analyse du Code Legacy - OrderReportLegacy.java

**Date:** 21 novembre 2025  
**Fichier analysé:** `OrderReportLegacy.java` (350+ lignes)  
**Verdict:** Code nécessitant refactoring majeur avant production

---

## 📊 Vue d'Ensemble

### Métriques de Complexité

| Métrique | Valeur Actuelle | Seuil Critique | Statut |
|----------|----------------|----------------|--------|
| Lignes méthode `run()` | ~350 | 50 | 🔴 **Critique** |
| Complexité cyclomatique | ~40 | 10 | 🔴 **Critique** |
| Niveaux d'imbrication | 5-6 | 3 | 🔴 **Problématique** |
| Nombre de responsabilités | 8+ | 1 | 🔴 **Violation SRP** |
| Taux de duplication | ~30% | 5% | 🔴 **Critique** |
| Constantes non nommées | 20+ | 0 | 🔴 **Magic Numbers** |

---

## 🔴 Problèmes Critiques (P1)

### 1. God Method - Méthode Monolithique

**Problème:** La méthode `run()` fait absolument tout en 350+ lignes.

**Responsabilités mélangées:**
- Lecture et parsing de 5 fichiers CSV différents
- Validation de données
- Calculs de remises (volume, fidélité, promo)
- Calculs de taxes
- Calculs de frais de port
- Formatage de sortie texte
- Export JSON
- Gestion d'erreurs
- Side effects (print, file write)

**Impact:**
- ❌ Impossible à tester unitairement
- ❌ Impossible à comprendre en un coup d'œil
- ❌ Modifications risquées (effets de bord imprévisibles)
- ❌ Réutilisation impossible

**Exemple:**
```java
public static String run() throws IOException {
    // 350 lignes qui font TOUT...
}
```

---

### 2. Duplication de Code Massive

#### 2.1 Parsing CSV - 5 Variations Différentes

**Customers** (BufferedReader):
```java
BufferedReader custReader = new BufferedReader(new FileReader(custPath));
String line = custReader.readLine();
while ((line = custReader.readLine()) != null) {
    String[] parts = line.split(",");
    // ...
}
```

**Products** (Files.readAllLines):
```java
List<String> prodLines = Files.readAllLines(Paths.get(prodPath));
for (int i = 1; i < prodLines.size(); i++) {
    String[] parts = prodLines.get(i).split(",");
    // ...
}
```

**Shipping** (Scanner):
```java
Scanner shipScanner = new Scanner(new File(shipPath));
while (shipScanner.hasNextLine()) {
    String ln = shipScanner.nextLine();
    String[] p = ln.split(",");
    // ...
}
```

**Impact:**
- 🔁 Code dupliqué 5 fois avec variations
- ❌ Aucune réutilisation
- ❌ Gestion d'erreurs incohérente

#### 2.2 Calculs de Remises Écrasés

**Remises volume** (lignes 155-169):
```java
double disc = 0.0;
if (sub > 50) {
    disc = sub * 0.05;  // 5%
}
if (sub > 100) {
    disc = sub * 0.10;  // 10% - ÉCRASE la précédente !
}
if (sub > 500) {
    disc = sub * 0.15;  // 15% - ÉCRASE encore !
}
```

**Remises fidélité** (lignes 200-207):
```java
if (pts > 100) {
    loyaltyDiscount = Math.min(pts * 0.1, 50.0);
}
if (pts > 500) {
    loyaltyDiscount = Math.min(pts * 0.15, 100.0);  // ÉCRASE la précédente
}
```

**Impact:**
- 🐛 Bug intentionnel (écrasement au lieu d'accumulation)
- 🔁 Logique dupliquée
- ❌ Comportement contre-intuitif

---

### 3. Gestion d'Erreurs Absente/Silencieuse

#### 3.1 Skip Silencieux

**Products parsing** (ligne 67):
```java
try {
    // parse line
} catch (Exception e) {
    continue;  // ❌ Skip silencieux, aucun log
}
```

**Orders parsing** (ligne 140):
```java
try {
    // parse order
} catch (Exception e) {
    continue;  // ❌ Données perdues sans trace
}
```

#### 3.2 Validations Silencieuses

```java
if (qty <= 0 || price < 0) {
    continue;  // ❌ Commande ignorée sans notification
}
```

**Impact:**
- ❌ Données perdues sans traçabilité
- 🐛 Bugs silencieux impossibles à débugger
- ❌ Aucun audit trail

---

### 4. Magic Numbers Partout

**Constantes hardcodées dispersées:**

```java
// Taxes et seuils
0.2          // Taux de taxe (20%)
50           // Seuil livraison gratuite
5.0          // Frais de port de base
1000         // Seuil premium
0.01         // Ratio points fidélité
2.5          // Frais de gestion
200          // Plafond remise max

// Remises volume
0.05, 0.10, 0.15, 0.20

// Bonus temporels
0.03         // Bonus matin (3%)
1.05         // Multiplicateur weekend

// Shipping paliers
10, 5, 0.5, 0.3, 0.25

// Majoration zones
1.2          // Zone éloignée

// Conversion devise
1.1, 0.85    // USD, GBP
```

**Impact:**
- ❌ Impossible de comprendre la signification
- ❌ Impossible de modifier facilement
- ❌ Aucune centralisation

---

### 5. Règles Métier Cachées

#### 5.1 Bonus Matin (lignes 145-151)

```java
String time = (String) o.get("time");
int hour = Integer.parseInt(time.split(":")[0]);
double morningBonus = 0;
if (hour < 10) {
    morningBonus = lineTotal * 0.03;  // 3% bonus caché !
}
```

**❌ Non documenté, difficile à découvrir**

#### 5.2 Bonus Weekend (lignes 215-226)

```java
// Calendar: 1=Sunday, 7=Saturday
if (dayOfWeek == 1 || dayOfWeek == 7) {
    disc = disc * 1.05;  // 5% bonus sur remise si weekend
}
```

**❌ Logique temporelle cachée dans les calculs**

#### 5.3 Palier Shipping Intermédiaire (lignes 284-286)

```java
if (weight > 10) {
    ship = baseShip + (weight - 10) * shipZone.get("per_kg");
} else if (weight > 5) {
    ship = baseShip + (weight - 5) * 0.3;  // Palier secret 5-10kg
} else {
    ship = baseShip;
}
```

#### 5.4 Frais Manutention Conditionnels (lignes 301-307)

```java
if (itemCount > 10) {
    handling = handling_fee;
}
if (itemCount > 20) {
    handling = handling_fee * 2;  // Double pour grosses commandes
}
```

#### 5.5 Plafond Remise avec Ratio (lignes 231-240)

```java
if (totalDiscount > MAX_DISCOUNT) {
    totalDiscount = MAX_DISCOUNT;
    // Ajustement proportionnel complexe
    double ratio = (disc + loyaltyDiscount) > 0 ? 
        MAX_DISCOUNT / (disc + loyaltyDiscount) : 1;
    disc = disc * ratio;
    loyaltyDiscount = loyaltyDiscount * ratio;
}
```

**Impact:**
- 📚 Règles métier non documentées
- 🕵️ Nécessite analyse forensique du code
- ⚠️ Risque d'oubli lors du refactoring

---

## 🟠 Problèmes Majeurs (P2)

### 6. Mélange des Responsabilités

**Parsing + Validation dans la même boucle:**
```java
while ((ordLine = ordReader.readLine()) != null) {
    try {
        String[] parts = ordLine.split(",");
        int qty = Integer.parseInt(parts[3]);  // Parsing
        
        if (qty <= 0 || price < 0) {  // Validation mélangée
            continue;
        }
        // Construction objet
    }
}
```

**Calculs + Formatage mélangés:**
```java
double total = (taxable + tax + ship + handling) * currencyRate;
outputLines.add(String.format("Total: %.2f %s", total, currency));
// Calcul et formatage dans le même bloc
```

**Logique métier + Side effects:**
```java
public static String run() throws IOException {
    // ... calculs ...
    System.out.println(result);  // Side effect: print
    
    FileWriter writer = new FileWriter(outputPath);  // Side effect: file write
    gson.toJson(jsonData, writer);
    
    return result;
}
```

---

### 7. État Global Mutable

```java
private static double handling_fee = 2.5;  // ❌ Non final !
```

**Problème:**
- Variable statique modifiable
- Peut être changée par n'importe qui
- Source de bugs difficiles à tracer

**Devrait être:**
```java
private static final double HANDLING_FEE = 2.5;
```

---

### 8. Typage Faible - Dictionnaires Non Typés

```java
Map<String, Map<String, String>> customers;    // Tout en String
Map<String, Map<String, Object>> products;     // Object cache les types
Map<String, Object> order;                     // Aucune type safety
```

**Impact:**
- ❌ Erreurs de casting à l'exécution
- ❌ Aucune validation à la compilation
- ❌ IDE ne peut pas aider (autocomplétion, refactoring)

**Exemple de risque:**
```java
int qty = (Integer) o.get("qty");  // ClassCastException si type incorrect
```

---

### 9. Conventions Incohérentes

**Mélange de styles de nommage:**
```java
private static final double TAX = 0.2;                    // SCREAMING_SNAKE_CASE ✅
private static final int premium_threshold = 1000;        // snake_case ❌
private static double handling_fee = 2.5;                 // snake_case + non final ❌
public static final double MAX_DISCOUNT = 200;            // SCREAMING_SNAKE_CASE ✅
```

**Nommage de variables incohérent:**
```java
String ln = shipScanner.nextLine();   // Abréviation
String ordLine;                        // Nom complet
String[] p = ln.split(",");           // Une lettre
String[] parts = line.split(",");     // Nom descriptif
```

---

### 10. Logique Bugguée Volontaire

#### Bug 1: Remises qui s'écrasent

```java
if (sub > 50) disc = sub * 0.05;
if (sub > 100) disc = sub * 0.10;  // Écrase au lieu d'accumuler
```

#### Bug 2: Promo FIXED appliquée par ligne

```java
if (promo.get("type").equals("FIXED")) {
    fixedDiscount = Double.parseDouble(promo.get("value"));
}
// ...
double lineTotal = qty * basePrice * (1 - discountRate) - fixedDiscount * qty;
// ❌ Multiplié par qty alors que devrait être global
```

#### Bug 3: Arrondi sélectif

```java
tax = Math.round(taxable * TAX * 100.0) / 100.0;      // Arrondi
double total = (taxable + tax + ship + handling);      // Pas arrondi
total = Math.round(total * currencyRate * 100.0) / 100.0;  // Arrondi final seulement
```

**⚠️ Ces bugs DOIVENT être préservés dans le refactoring !**

---

## 🟡 Problèmes Moyens (P3)

### 11. Fallback Silencieux

```java
Map<String, Object> prod = products.getOrDefault(o.get("product_id"), new HashMap<>());
String name = cust.getOrDefault("name", "Unknown");
```

**Problème:** Cache les données manquantes au lieu de les signaler explicitement.

---

### 12. Couplage Fort aux Chemins

```java
String base = System.getProperty("user.dir") + "/legacy";
String custPath = base + "/data/customers.csv";
```

**Impact:**
- ❌ Hardcodé, non configurable
- ❌ Non testable avec données de test
- ❌ Dépendance au working directory

---

### 13. Side Effects Cachés

```java
public static String run() {
    // Devrait juste retourner String mais...
    System.out.println(result);               // 1. Print console
    
    FileWriter writer = new FileWriter(...);  // 2. Écrit fichier JSON
    gson.toJson(jsonData, writer);
    
    return result;                            // 3. Retourne aussi
}
```

**Impact:** Fonction impure, difficile à tester.

---

### 14. Parsing Date/Time Fragile

```java
int hour = Integer.parseInt(time.split(":")[0]);  // ❌ Crash si format incorrect

SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
Date date = sdf.parse(firstOrderDate);  // ❌ Exception si format invalide
```

**Pas de validation préalable du format.**

---

### 15. Calculs Complexes Non Isolés

#### Calcul de taxe - 2 branches complexes

```java
if (allTaxable) {
    tax = taxable * TAX;
} else {
    // Calcul ligne par ligne
    for (Map<String, Object> item : items) {
        // Logique complexe par item
    }
}
```

#### Shipping - Paliers multiples + majoration

```java
if (sub < SHIPPING_LIMIT) {
    if (weight > 10) {
        ship = baseShip + (weight - 10) * perKg;
    } else if (weight > 5) {
        ship = baseShip + (weight - 5) * 0.3;
    } else {
        ship = baseShip;
    }
    
    if (zone.equals("ZONE3") || zone.equals("ZONE4")) {
        ship = ship * 1.2;
    }
} else {
    if (weight > 20) {
        ship = (weight - 20) * 0.25;
    }
}
```

---

## 🎯 Plan de Refactoring Proposé

### Phase 1: Setup & Tests (H0-H2)

**P1.1 - Structure du projet**
```
src/
├── main/java/
│   ├── models/           # Customer, Order, Product, Promotion, ShippingZone
│   ├── parsers/          # CSVParser<T>, CustomerParser, OrderParser...
│   ├── calculators/      # DiscountCalculator, TaxCalculator, ShippingCalculator
│   ├── formatters/       # ReportFormatter
│   ├── config/           # BusinessRules, Constants
│   ├── services/         # OrderReportService (orchestrateur)
│   └── Main.java
└── test/java/
    ├── integration/      # Golden master test
    └── unit/             # Tests calculateurs
```

**P1.2 - Golden Master Test**
```java
@Test
void testGoldenMaster() {
    String legacyOutput = OrderReportLegacy.run();
    String refactoredOutput = OrderReportService.generate();
    assertEquals(legacyOutput, refactoredOutput);
}
```

---

### Phase 2: Extraction Modèles (H2-H3)

**P2.1 - Créer classes typées**

```java
public class Customer {
    private final String id;
    private final String name;
    private final CustomerLevel level;
    private final String shippingZone;
    private final Currency currency;
}

public class Order {
    private final String id;
    private final String customerId;
    private final String productId;
    private final int quantity;
    private final double unitPrice;
    private final LocalDate date;
    private final LocalTime time;
    private final String promoCode;
}

public class Product {
    private final String id;
    private final String name;
    private final Category category;
    private final double price;
    private final double weight;
    private final boolean taxable;
}
```

**Impact:**
- ✅ Type safety à la compilation
- ✅ Impossible de confondre les types
- ✅ IDE peut aider (autocomplétion, refactoring)

---

### Phase 3: Extraction Parsing (H3-H4)

**P3.1 - Parser générique**

```java
public interface CSVParser<T> {
    List<T> parse(String filePath) throws IOException;
}

public class CustomerParser implements CSVParser<Customer> {
    @Override
    public List<Customer> parse(String filePath) {
        // Parsing unifié avec gestion d'erreurs explicite
    }
}
```

**Impact:**
- ✅ Élimine duplication
- ✅ Gestion erreurs unifiée
- ✅ Testable unitairement

---

### Phase 4: Extraction Calculateurs (H4-H5)

**P4.1 - Isoler logique métier**

```java
public class DiscountCalculator {
    public DiscountResult calculate(
        double subtotal, 
        CustomerLevel level, 
        double loyaltyPoints,
        LocalDate orderDate
    ) {
        double volumeDiscount = calculateVolumeDiscount(subtotal, level);
        double loyaltyDiscount = calculateLoyaltyDiscount(loyaltyPoints);
        double weekendBonus = calculateWeekendBonus(volumeDiscount, orderDate);
        
        return DiscountResult.builder()
            .volumeDiscount(volumeDiscount)
            .loyaltyDiscount(loyaltyDiscount)
            .weekendBonus(weekendBonus)
            .total(capDiscount(volumeDiscount + loyaltyDiscount + weekendBonus))
            .build();
    }
    
    private double calculateVolumeDiscount(double subtotal, CustomerLevel level) {
        // Logique isolée et testable
    }
}

public class TaxCalculator {
    public double calculate(List<OrderItem> items, double afterDiscount) {
        // Logique taxes isolée
    }
}

public class ShippingCalculator {
    public double calculate(
        double subtotal, 
        double weight, 
        String zone,
        int itemCount
    ) {
        // Logique shipping + handling isolée
    }
}
```

**Impact:**
- ✅ Testable unitairement
- ✅ Réutilisable
- ✅ Une responsabilité par classe

---

### Phase 5: Extraction Formatage (H5-H6)

**P5.1 - Formatter dédié**

```java
public class ReportFormatter {
    public String format(List<CustomerReport> reports, Summary summary) {
        StringBuilder sb = new StringBuilder();
        
        for (CustomerReport report : reports) {
            appendCustomerSection(sb, report);
        }
        
        appendSummary(sb, summary);
        return sb.toString();
    }
    
    private void appendCustomerSection(StringBuilder sb, CustomerReport report) {
        // Formatage isolé
    }
}
```

---

### Phase 6: Orchestrateur (H6-H7)

**P6.1 - Service principal**

```java
public class OrderReportService {
    private final CustomerParser customerParser;
    private final OrderParser orderParser;
    private final DiscountCalculator discountCalculator;
    private final TaxCalculator taxCalculator;
    private final ShippingCalculator shippingCalculator;
    private final ReportFormatter formatter;
    
    public String generate(String dataPath) {
        // 1. Parse data
        List<Customer> customers = customerParser.parse(...);
        List<Order> orders = orderParser.parse(...);
        
        // 2. Calculate
        List<CustomerReport> reports = processOrders(customers, orders);
        
        // 3. Format
        return formatter.format(reports);
    }
    
    private List<CustomerReport> processOrders(
        List<Customer> customers, 
        List<Order> orders
    ) {
        // Orchestration claire, déléguant aux calculateurs
    }
}
```

---

### Phase 7: Configuration (H7-H8)

**P7.1 - Externaliser constantes**

```java
public class BusinessRules {
    // Taxes
    public static final double TAX_RATE = 0.20;
    
    // Remises volume
    public static final double DISCOUNT_TIER_1_THRESHOLD = 50.0;
    public static final double DISCOUNT_TIER_1_RATE = 0.05;
    public static final double DISCOUNT_TIER_2_THRESHOLD = 100.0;
    public static final double DISCOUNT_TIER_2_RATE = 0.10;
    public static final double DISCOUNT_TIER_3_THRESHOLD = 500.0;
    public static final double DISCOUNT_TIER_3_RATE = 0.15;
    public static final double DISCOUNT_PREMIUM_THRESHOLD = 1000.0;
    public static final double DISCOUNT_PREMIUM_RATE = 0.20;
    
    // Bonus temporels
    public static final int MORNING_BONUS_HOUR_LIMIT = 10;
    public static final double MORNING_BONUS_RATE = 0.03;
    public static final double WEEKEND_BONUS_MULTIPLIER = 1.05;
    
    // Shipping
    public static final double FREE_SHIPPING_THRESHOLD = 50.0;
    public static final double SHIPPING_WEIGHT_TIER_1 = 5.0;
    public static final double SHIPPING_WEIGHT_TIER_2 = 10.0;
    public static final double SHIPPING_HEAVY_THRESHOLD = 20.0;
    
    // Handling
    public static final int HANDLING_FEE_ITEM_THRESHOLD_1 = 10;
    public static final int HANDLING_FEE_ITEM_THRESHOLD_2 = 20;
    public static final double HANDLING_FEE_BASE = 2.5;
    
    // Limites
    public static final double MAX_DISCOUNT = 200.0;
    public static final double LOYALTY_POINTS_RATE = 0.01;
}
```

---

## ⚠️ Comportements à Préserver Absolument

### 1. Ordre de Tri
```java
Collections.sort(sortedCustomerIds);  // Tri alphabétique customer_id
```

### 2. Bugs Inclus
- ✅ Remises écrasées (if > 100 écrase if > 50)
- ✅ Promo FIXED multipliée par quantité
- ✅ Arrondi sélectif

### 3. Arrondis Spécifiques
```java
tax = Math.round(taxable * TAX * 100.0) / 100.0;        // 2 décimales
total = Math.round(total * currencyRate * 100.0) / 100.0;  // 2 décimales
```

### 4. Format Output Exact
- Espaces, sauts de ligne, ponctuation identiques
- Labels exacts: "Customer:", "Level:", "Subtotal:", etc.

### 5. Toutes les Règles Cachées
- Bonus matin (< 10h → -3%)
- Bonus weekend (samedi/dimanche → +5% sur remise)
- Palier shipping 5-10kg (rate différent)
- Frais manutention >10 items
- Plafond remise 200€ avec ratio proportionnel

### 6. Calcul Loyalty Points
```java
// AVANT application des remises
loyaltyPoints = qty * unitPrice * LOYALTY_RATIO;
```

### 7. Side Effects
- Print console
- Export JSON (`output.json`)

---

## 📈 Bénéfices Attendus du Refactoring

| Aspect | Avant | Après |
|--------|-------|-------|
| **Lisibilité** | 1 méthode 350 lignes | 20+ classes < 50 lignes |
| **Testabilité** | 0% (méthode statique monolithique) | 90%+ (calculateurs unitaires) |
| **Maintenabilité** | ❌ Impossible sans risque | ✅ Modifications isolées |
| **Compréhension** | 2-3h analyse | 15min lecture structure |
| **Duplication** | ~30% | < 5% |
| **Type Safety** | Map<String, Object> | Classes typées |
| **Gestion erreurs** | Silencieuse | Explicite avec logs |
| **Magic Numbers** | 20+ dispersés | 0 (constantes nommées) |

---

## 🔍 Risques Identifiés pour le Refactoring

### Risque 1: Oubli de règle cachée
**Mitigation:** Golden master test + documentation complète

### Risque 2: Changement comportement arrondi
**Mitigation:** Tests unitaires sur calculs exacts

### Risque 3: Ordre de tri différent
**Mitigation:** Test explicite sur ordre output

### Risque 4: Bugs "corrigés" par accident
**Mitigation:** Documentation des bugs à préserver

### Risque 5: Performance dégradée
**Mitigation:** Benchmark avant/après (acceptable ici, pas temps réel)

---

## ✅ Checklist de Validation

### Tests
- [ ] Golden master test passe
- [ ] Tous les tests unitaires passent
- [ ] Coverage > 80% sur calculateurs

### Code
- [ ] Aucun magic number
- [ ] Toutes les classes < 50 lignes
- [ ] Une responsabilité par classe
- [ ] Typage fort partout

### Documentation
- [ ] Règles métier documentées
- [ ] Bugs intentionnels documentés
- [ ] README complet

### Git
- [ ] Historique propre (commits atomiques)
- [ ] Messages clairs et descriptifs

---

## 📚 Références

### Code Smells Identifiés
1. **God Method** (Fowler) - Méthode qui fait tout
2. **Duplicated Code** (Fowler) - Parsing répété 5x
3. **Magic Numbers** (Martin) - 20+ constantes hardcodées
4. **Long Method** (Fowler) - 350 lignes
5. **Feature Envy** (Fowler) - Manipulations data structures externes
6. **Primitive Obsession** (Fowler) - Map<String, Object> au lieu de classes
7. **Silent Failures** (Martin) - Catch vides
8. **Hidden Side Effects** (Martin) - Print/write dans run()

### Principes SOLID Violés
- **S**RP: Méthode a 8+ responsabilités
- **O**CP: Impossible d'étendre sans modifier
- **D**IP: Couplage fort au filesystem

---

**Conclusion:** Code nécessite refactoring complet mais comportement doit être préservé à 100% via golden master test.
