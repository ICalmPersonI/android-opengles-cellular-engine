# Cellular Automata DSL Specification

A domain-specific language (DSL) designed for defining 8-bit cellular automata state machines, evaluation logic, neighbor interaction rules, and bit-packed color schemes.

---

## 1. Type System & Memory Model

The language operates exclusively on a unified 32-bit unsigned integer model (`Uint`).

* **Primary Type**: Every expression, function, and logical operation evaluates as a 32-bit `Uint`.
* **Literals**: Only non-negative integer literals are permitted. Negative literals (e.g., `-1`) are syntactically prohibited and will fail at parse time.
* **Boolean Logic**: Logical operators (`&&`, `||`, `!`) implicitly evaluate to integer flags:
    * `false` -> `0`
    * `true` -> `1`
* **Bitwise Operators**: Full support for bitwise operations on `Uint` values:
    * Bitwise AND (`&`), OR (`|`), XOR (`^`), NOT (`~`), Left Shift (`<<`), Right Shift (`>>`).
* **Arithmetic & Underflow**: Arithmetic operations are supported. Subtraction that yields a negative result (e.g., `0 - 1`) causes a standard unsigned integer underflow (wrapping to `4294967295`) without throwing a runtime exception.
* **Field Truncation (Masking)**: When a 32-bit `Uint` value is assigned to a bit-packed struct field, a bitwise mask matching the field's declared bit size is applied automatically.
    * *Example*: Assigning `0 - 1` (`4294967295`) to `age(4)` (range `0..15`) applies the mask, truncating the value down to `15`.

---

## 2. Built-in Constants & Variables

### Topology & Boundary Conditions
The grid topology is **toroidal** (cyclic wrap-around). All coordinate lookups and neighbor accesses out of grid bounds are automatically normalized modulo the field size (`x % field_size`, `y % field_size`).

### Built-ins
* **`self`** (Local): Target cell currently being evaluated.
* **`nw`, `n`, `ne`, `w`, `e`, `sw`, `s`, `se`** (Local): Relative neighbor cells in the Moore neighborhood (8 adjacent cells surrounding `self`), normalized around the toroidal grid boundary.
* **`x`, `y`** (Global): Absolute grid coordinates of the cell within `[0, 0 .. field_size]`.
* **`u_transition`** (Global): Application-level simulation transition counter. Increments every step and resets on application restart. Can be used to implement transition-dependent or periodic logic, such as executing an action every N transitions.

---

## 3. Built-in Functions

* **`random32(seed)`** (1 argument): Returns a deterministic 32-bit pseudo-random `Uint` derived from the provided `seed`.
* **`random8(seed)`** (1 argument): Returns a deterministic 8-bit pseudo-random `Uint` (`0..255`) derived from the provided `seed`.
* **`randomChance(ppm, seed)`** (2 arguments): Returns `1` with a probability of `ppm / 1,000,000` (Parts-Per-Million) derived from the provided `seed`, otherwise `0`.
* **`min(a, b)`** (2 arguments): Returns the minimum of two values.
* **`max(a, b)`** (2 arguments): Returns the maximum of two values.
* **`clamp(val, min, max)`** (3 arguments): Clamps `val` within the inclusive range `[min, max]`.

---

## 4. Conditional Selector (`if-else` / Pattern Matching)

The primary control flow construct is a multi-branch conditional block. It evaluates conditions sequentially from top to bottom and returns the expression corresponding to the first true condition. It must always end with a `default` fallback branch.

### Syntax
```dsl
condition_1 -> result_expression_1;
condition_2 -> result_expression_2;
default -> default_expression;
```

### Example
```dsl
grass = HAS_COW -> max(self.grass - 1, 0);
        EMPTY_GRASS && MATURE_GRASS_COUNT >= GRASS_JUMP -> 1;
        HAS_GRASS && self.grass < GRASS_MAX -> self.grass + 1;
        default -> self.grass;
```

### Applicability
The `if-else` structure (or a standalone single expression) can be used interchangeably in **three** distinct places:
1. **Definitions**: Defining step-wide intermediate variables.
2. **State Fields**: Assigning target values to specific cell fields inside `states`.
3. **Output Section**: Selecting which state the cell should transition into.

---

## 5. Detailed Component Syntax & Structure

### 5.1 Initial State Structure
Declares the default initial state of the grid for the simulation.

* **Format**:
  ```dsl
  initial_state = generator;
  ```
* **Possible Values**:
    * `empty` — empty grid with no initial pattern.
    * `random(seed)` — pseudo-random state based on a seed.
    * `radial_waves(seed)` — radial wave generation based on a seed.
    * `square(seed)` — square pattern generation based on a seed.
* **Example**:
  ```dsl
  initial_state = radial_waves(128);
  ```

### 5.2 Struct Structure
Declares the cell structure fields and the bit allocation among them.

**Bit-width Rules:**
* Each field can have a size from 1 to 8 bits.
* The total sum of bits across all declared fields cannot exceed 8 bits.

* **Format**:
  ```dsl
  struct:
  field_name_1(bits);
  field_name_2(bits);
  ```
* **Example**:
  ```dsl
  struct:
  ant(1);
  state(1);
  direction(2);
  ```

### 5.3 Definition Structure
A definition acts as a named variable or conditional block evaluated exactly once per simulation step.

**Scope Rule:** The script is parsed strictly top-to-bottom. Cyclic dependencies are impossible. A definition can only reference constants, built-ins, or other definitions declared *above* it.

* **Format**:
  ```dsl
  NAME:
  ( expression | ifelse );
  ```
* **Examples**:
    * Simple Expression:
      ```dsl
      NEXT_AGE:
      min(15, self.age + 1);
      ```
    * Conditional (`if-else`):
      ```dsl
      ASH_AGE:
      self.age > 0 -> min(15, self.age + 1);
      default -> 0;
      ```

### 5.4 State Structure
A state declares target field transformations. Each struct field is assigned either a direct expression or a conditional block. Assigned values are bit-masked to fit the field's bit size.

* **Format**:
  ```dsl
  STATE_NAME:
  struct_field_1 = ( expression | ifelse );
  struct_field_2 = ( expression | ifelse );
  ```
* **Example**:
  ```dsl
  ACTION:
  tree = self.burning != 0 -> 0;
         default -> 1;
  burning = 0;
  age = self.burning != 0 -> 1;
        default -> 0;
  ```

### 5.5 Output Structure
The output section determines the final active state for the next generation. It can either directly assign a single state or evaluate a conditional block to select between multiple states.

* **Format 1 (Direct State)**:
  ```dsl
  output:
  default -> STATE_NAME;
  ```
* **Format 2 (Conditional)**:
  ```dsl
  output:
  ACTION_PHASE -> ACTION;
  default -> IDLE;
  ```

### 5.6 Color Scheme Structure (`color_scheme`)
The `color_scheme` block maps cell state bit patterns to visual colors.

#### Color Type
The color is encoded in **ARGB** format:

```dsl
#AARRGGBB
```

Where:
- `AA` — Alpha
- `RR` — Red
- `GG` — Green
- `BB` — Blue

Example:

```dsl
#FF130802
```

- Alpha: `FF`
- Red: `13`
- Green: `08`
- Blue: `02`

#### Multi-dimensional Mapping
Fields declared in `struct` automatically form the dimensions of a conceptual multi-dimensional array `colors[...]` in the exact declaration order.
* Given:
  ```dsl
  tree(1);     // 1 bit  -> range 0..1
  burning(1);  // 1 bit  -> range 0..1
  age(4);      // 4 bits -> range 0..15
  ```
  The array accessor behaves as `colors[tree][burning][age]`.

#### Slicing (Sub-views)
Fixing leading dimensions creates a **slice** — a subset view over the remaining dimensions without allocating memory.
* Example: `colors[1][0]` fixes `tree = 1` and `burning = 0`, producing a view over the remaining 16 states of `age` (`0..15`).

#### Modifiers & Assignments
Operations can be called on full dimensions or specific slices:
* **Direct Value Assignment**: `colors[1][1][0] = #FFFF5A1F;` sets a color for an exact field state combination.
* **Linear Gradient**: `colors[1][0].gradient(#COLOR_A, #COLOR_B)` interpolates colors linearly across all states in the slice. The lowest bit dimension changes fastest.
* **Uniform Fill**: `colors[1][0].fill(#COLOR)` sets every combination in the slice to a single color.
* **Random Fill**: `colors[1][0].randomColors(seed)` fills the slice with random colors.

---

## 6. Rule Pipeline Architecture

Every rule file follows a mandatory 5-stage sequential top-to-bottom architecture:

```dsl
initial_state = //default spatial grid state

struct:
// Bit-packed fields definition

definitions:
// Step-wide intermediate variables (evaluated top-to-bottom)

states:
// Potential output states and structural transformations

output:
// Decision tree returning the final state

color_scheme:
// Visual configuration for state combinations
```

* **`initial_state`**: A constant or function that describes how the spatial grid is filled by default.
* **`struct`**: Defines bit-packed fields composing a cell's state. The total sum of bits across all declared fields **must not exceed 8 bits**.
* **`definitions`**: Immutable expressions or conditionals evaluated once per step (`NAME: (expr | ifelse)`).
* **`states`**: Named state configurations where each field is evaluated via `field_name = (expr | ifelse)`.
* **`output`**: Entry decision node selecting the final state.
* **`color_scheme`**: Maps state dimension indices to colors via slices, gradients, fills, or direct assignments.

---

## 7. Complete Example

```dsl
initial_state = random(128);

struct:
alive(1);

definitions:
NEIGHBORS:
nw.alive + n.alive + ne.alive + 
w.alive + e.alive + 
sw.alive + s.alive + se.alive;

WILL_SURVIVE:
NEIGHBORS == 3 || (self.alive != 0 && NEIGHBORS == 2);

states:
ALIVE:
alive = 1;

DEAD:
alive = 0;

output:
WILL_SURVIVE -> ALIVE;
default -> DEAD;

color_scheme:
colors[1] = #FFFFFFFF;
colors[0] = #FF000000;
```