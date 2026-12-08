# Lab 2 — static

This lab comes after Lab 1 (Design Two Classes + Shop). It practises **Lesson 3: The `static` keyword**.

`src/Product.java` is the finished Lab 1 version. It already has fields, constructors and methods. You only add the `static` parts.

## The golden rule of this lab

> **Ask: does it depend on which object?**
> **Yes → instance. No → it may be static.**
> **Never add `static` just to make an error go away.**

## How to work

1. Do the tasks **one at a time, in order**.
2. After each change, run the checklist:

   ```bash
   ./scripts/run-all.sh
   ```

   It shows every check (`[x]` and `[ ]`) of every task.

3. Commit and push often:

   ```bash
   git add src
   git commit -m "Add product counter"
   git push
   ```

4. On GitHub, open the **Actions** tab to see the same checklist. The number in GitHub Classroom (for example `4/6`) is **how many tasks are DONE**, not a score.

**Do not edit `tests/`, `scripts/` or `.github/`.** Write code only in `src/`.

Do not use `package`, `import`, `extends`, `interface`, `abstract`, `ArrayList` or `Scanner`. Do not use `private` on fields or methods. The only `private` in this lab is the constructor of `PriceUtil` (Task 4).

### Compile and run by hand

`src/StoreReport.java` does **not** compile at the start (that is Task 5). So compile the other files by name:

```bash
javac -d out src/Product.java src/PriceUtil.java src/Main.java
java -cp out Main
```

For Task 5:

```bash
javac -d out src/StoreReport.java
java -cp out StoreReport
```

`out/` and `.class` files are in `.gitignore`. Do not commit them.

### Run one check

```bash
./scripts/run-test.sh CounterTest Product.java Product
./scripts/run-test.sh StaticMethodTest Product.java Product
./scripts/run-test.sh ConstantsTest Product.java Product
./scripts/run-test.sh PriceUtilTest PriceUtil.java Product PriceUtil
./scripts/run-test.sh StoreReportTest StoreReport.java StoreReport
./scripts/check-main.sh
```

On Windows, use **Git Bash**. If you see `Permission denied`, put `bash` in front, for example `bash scripts/run-all.sh`.

### Read the result

Each check prints one line. `[x]` means it passes. `[ ]` means it fails, and the reason comes after it:

```
[x] totalProducts is a static int
[ ] cheaper(a, b) is static - it is an instance method
```

The last line is the task status:

| Status | Meaning |
| --- | --- |
| `DONE` | All checks pass. |
| `INCOMPLETE (3/5 checks)` | You started, but some checks fail or the code does not compile. Read the `[ ]` lines. |
| `NOT STARTED` | The file is still the same as the starter, or it has nothing for this task yet. |

`run-all.sh` prints a checklist like this:

```
Lab 2 - static : task checklist
-------------------------------------------
Task 1  Counter ........ DONE
Task 2  Static methods . INCOMPLETE (1/3 checks)
        [ ] cheaper(a, b) is static - it is an instance method
Task 3  Constants ...... INCOMPLETE (3/5 checks)
        [ ] no magic numbers left - found 500 on line 41 - use the constant
Task 4  PriceUtil ...... DONE
Task 5  StoreReport .... NOT STARTED
Task 6  Main ........... NOT STARTED
-------------------------------------------
Done 2 of 6 tasks
```

## Task list

Tick a box when the task is `DONE`.

- [ ] Task 1 — Counter
- [ ] Task 2 — Static methods
- [ ] Task 3 — Constants
- [ ] Task 4 — PriceUtil
- [ ] Task 5 — StoreReport
- [ ] Task 6 — Main

---

### Task 1 — Count every Product (`src/Product.java`)

We want to know how many `Product` objects were made, and give each product its own number.

- Add a **static** field `static int totalProducts = 0;` — one copy for the whole class.
- Add an **instance** field `int id;` — one copy in every object.
- In the **full** constructor, add:

  ```java
  totalProducts++;
  this.id = totalProducts;
  ```

- The short constructor calls `this(...)`, so it already runs the full constructor. Do **not** add `totalProducts++` there too, or a product is counted twice.

```
              Product class
         totalProducts = 3      ← one shared copy

  Notebook      Pen          Bag
  id = 1        id = 2       id = 3     ← each object has its own id
```

**DONE when** all 5 checks pass:

1. `totalProducts` is a `static int`
2. `id` is an `int` and **not** static
3. Making 3 products adds 3 to `totalProducts`
4. The ids go 1, 2, 3 … (each product has its own id)
5. The short constructor adds exactly 1

### Task 2 — Static methods (`src/Product.java`)

A static method belongs to the class. You call it with the class name: `Product.getTotalProducts()`.

- `static int getTotalProducts()` — returns `totalProducts`
- `static Product cheaper(Product a, Product b)` — returns the product with the lower price. If the prices are equal, return `a`.

> Why can `cheaper` be static? It does not use `this`. It only uses its two parameters. It does not depend on which object you call it on.

**DONE when** all 3 checks pass: both methods are `static`; `getTotalProducts()` returns the counter; `cheaper` returns the right object (a cheaper, b cheaper, equal).

### Task 3 — Constants instead of magic numbers (`src/Product.java`)

`1.07`, `5` and `500` are "magic numbers": the reader does not know what they mean. Give them names.

- Add three constants. Constants are `static final` and their names are `UPPER_SNAKE_CASE`:

  ```java
  static final double VAT = 0.07;
  static final int LOW_STOCK = 5;
  static final int MAX_STOCK = 500;
  ```

- Rewrite the 3 methods with the constants:
  - `priceWithVat()` → `price * (1 + VAT)`
  - `isLowStock()` → use `LOW_STOCK`
  - `restock()` → use `MAX_STOCK` (two places)

**DONE when** all 5 checks pass:

1. – 3. `VAT`, `LOW_STOCK`, `MAX_STOCK` are `static` **and** `final`, with the right values
4. The 3 methods still work the same
5. Outside the constant lines, `Product.java` has no `1.07`, `0.07`, `500` or `< 5` (comments are ignored)

### Task 4 — Utility class `PriceUtil` (`src/PriceUtil.java`)

A **utility class** is a box of static helper methods, like `Math`. It has no object data, and nobody should create an object of it.

| Member | What it does | Example |
| --- | --- | --- |
| `private PriceUtil() { }` | Nobody can write `new PriceUtil()` | |
| `static double withVat(double price)` | `price * (1 + Product.VAT)` — re-use the constant from Task 3 | `withVat(100.0)` → `107.0` |
| `static double applyDiscount(double price, int percent)` | `price * (100 - percent) / 100`. If `percent` is below 0 or above 100, return `price` unchanged | `applyDiscount(250.0, 20)` → `200.0`<br>`applyDiscount(100.0, 120)` → `100.0` |
| `static String toBaht(double amount)` | `String.format("%.2f THB", amount)` | `toBaht(16.05)` → `"16.05 THB"` |

**DONE when** all 5 checks pass: exactly one constructor and it is `private`; no instance fields; all 3 methods are `static` and give the right results (also for percent −10 and 120).

### Task 5 — Fix `StoreReport` without abusing static (`src/StoreReport.java`)

`StoreReport.java` does **not** compile. It has 3 errors, and each one breaks a static rule:

- Static code **cannot** use an instance field.
- Static code **cannot** use `this`.
- Static code **cannot** call an instance method without an object.

Fix it so `java StoreReport` prints exactly:

```
=== Campus Store ===
Reports printed: 1
```

The comments in the file are rules. They must still be true after your fix:

- `storeName` must stay an **instance** field. Making it `static` is **not** a fix: two stores would share one name.
- `reportsPrinted` and `getReportsPrinted()` must stay `static`.

> Hint: `printHeader()` prints `storeName`. Does it depend on which store? Then what should it be? And how does `main` call an instance method?

**DONE when** all 4 checks pass: it compiles; the output is exact; the static rules in the comments hold; two different reports print their own names and the counter goes up by 1 each time.

### Task 6 — Main (`src/Main.java`)

- Create 3 products:
  - `new Product("P001", "Notebook", 59.5, 20, "Stationery")`
  - `new Product("P002", "Pen", 15.0)`
  - `new Product("P003", "Bag", 250.0, 3, "Bags")`
- Use the **class name** for static members: `Product.getTotalProducts()`, `Product.cheaper(...)`, `PriceUtil.withVat(...)`, `PriceUtil.applyDiscount(...)`, `PriceUtil.toBaht(...)`.

**DONE when** the output is exactly:

```
Products created: 3
P003 id: 3
Pen with VAT: 16.05 THB
Bag low stock: true
Bag 20% off: 200.00 THB
Cheaper: Pen
```

---

## Common mistakes

- `totalProducts++` in **both** constructors: products made with the short constructor are counted twice.
- `static int id;`: every product gets the same id (the last one).
- `int totalProducts;` without `static`: every product has its own counter, so it is always 1.
- A constant without `final`: it is a static variable, not a constant. Anybody can change it.
- Making `storeName` static to fix Task 5: it compiles, but every store now has the same name.
