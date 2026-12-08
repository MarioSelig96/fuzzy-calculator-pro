# Calculations and Strategy

**English** · [Deutsch](RECHENWEGE.md)

This document explains every calculation in the app: where the formulas come from, how they are inverted, and which strategy the optimisers (change build-up, optimal setting, Splice Bot, different diameters, combination width calculator) use to find their suggestions. Function names refer to `index.html`.

The source code uses the German terms. The table in the [README](../README.md#terms) maps them to English: *Tambour* = reel, *Schwarte* = build-up, *Stange* = set, *Eisen* = spool, *Hülse* = core, *Ausschuss* = waste, *Klebestelle* = splice.

**Symbols**

| Symbol | Meaning |
|---|---|
| `H` | Core Ø (inner, set) |
| `K` | Spool Ø (reel spool) |
| `F` | Correction factor |
| `d` | Roll diameter of a set |
| `n` | Number of sets in a row |
| `D` | Target Ø |
| `s` | Build-up (radial) |
| `Tmax` | Max. reel Ø |

All lengths are given in the same unit.

---

## 1. Basic principle: conservation of area

A wound paper web with thickness *t* and length *ℓ* has the cross-sectional area *t · ℓ*. Wound up, it forms a ring. A ring with outer Ø *a* and inner Ø *i* has the area

```
π/4 · (a² − i²)
```

When the paper is rewound from the reel onto sets, web length and thickness stay the same, so the area does too:

```
π/4 · ((K + 2s)² − K²)  =  Σ π/4 · n · (d² − H²)
```

The factor π/4 appears on both sides and cancels out. That is why the app works everywhere with the **paper area** in "diameter²":

```
A = Σ n · (d² − H²)
```

## 2. Main calculator: sets → build-up (`schwarte`, `update`)

From `(K + 2s)² − K² = A` it follows that:

```
s₀ = (√(A + K²) − K) / 2 · F
```

**Correction factor F:** Paper usually sits on the reel with a slightly different winding hardness than on the finished set. Pure geometry then does not match practice exactly. F is an empirical factor that you calibrate once on your own machine:

```
F = measured build-up / calculated build-up
```

It acts directly on the net build-up.

**Single / cumulative:** Each set row shows two values. *Single* is the build-up of this row alone. *Cumulative* is the build-up of all rows up to this one. The cumulative value tells you at which build-up on the reel that row is finished.

### Waste and splices as rings

Waste and splices are entered as *from–to* ranges, measured from the spool, just as you would measure on the reel. Each range is a ring on the reel:

```
ring = (K + 2·to)² − (K + 2·from)²
```

The rings are paper that must additionally be on the reel. Their areas are added to the net area:

```
d₀    = K + 2·s₀                     (reel Ø for the sets only)
L     = Σ ring                       (every row counts, e.g. 2 reels with 0–3 each = 2 rings)
s     = (√(d₀² + L) − K) / 2         (required build-up)
Ø     = K + 2·s
```

**Why the rings use their real radii:** The rings sit at a fixed place on the reel. Near the spool, one centimetre of build-up is less paper than further out. The ring area therefore gives exactly the amount of paper that is lost there. This amount is added on top of the net reel.

**Utilisation:** The app shows `Ø / Tmax` as a percentage bar. Above 100 % it shows "too large!".

### Inverse: build-up → paper area (`paperFor`)

The optimisers need the reverse direction. Given a build-up *s* including all rings *L*, how much set paper does it contain?

```
dT   = K + 2s
dN²  = dT² − L                          (remove the rings)
s₀   = (√dN² − K) / 2                   (real net build-up)
x    = 2·s₀ / F + K                     (remove the factor)
A    = x² − K²
```

If `dN² ≤ K²`, the build-up consists of waste only, so `A = 0`.

The function `schwForPaper(c, P, L)` is its counterpart. It converts paper area *P* on a reel with loss ring *L* into build-up:

```
dN = K + F · (√(P + K²) − K)
s  = (√(dN² + L) − K) / 2
```

---

## 3. Change build-up (`scCalc`, `distribute`, `editRow`)

**Task:** A new reel build-up is given, for example because the reel turns out larger or smaller. We want new set diameters that use exactly this paper.

1. Target paper `A = paperFor(T)`.
2. Limits relative to the target D. The fixed values scale with the unit:

   | Limit | Value | Meaning |
   |---|---|---|
   | `lo` | D − 5 cm | Lower limit |
   | `hi` | D + 3 mm | Stage 1: normal oversize |
   | `hiAbs` | D + 5 mm | Stage 2: absolute limit |

   If A lies outside `[Σ n(lo²−H²), Σ n(hiAbs²−H²)]`, the task has no solution. The app then reports the smallest or largest build-up that can be reached.

**"Proportional" mode:** All free rows are scaled by the same factor *f* and clamped to `[lo, hi]`:

```
d'(f) = clamp(d · f, lo, hi)
```

`Σ n · (d'(f)² − H²)` increases monotonically with *f*, so the app finds the right *f* by **bisection** (100 steps). The clamping has this effect: rows that hit a limit stay there, and the others take up the rest.

**"Balance" mode:** All free rows get the same diameter:

```
d_eq = √(A_rest / N_free + H²)
```

**Stage 2:** If even "all at +3 mm" is not enough, all free rows are raised *together* and evenly above +3 mm, up to at most +5 mm. That way no single set sticks out above the normal size while others still have room.

**Fixing values:** If you change a value in the preview, that row is fixed and the remaining free rows compensate. To keep this always solvable, `editRow` first calculates the allowed range for that row:

```
v_min = √((A − A_fixed − Σ_free n(hiAbs² − H²)) / n + H²)
v_max = √((A − A_fixed − Σ_free n(lo² − H²))   / n + H²)
```

Inputs outside this range are clamped and the app shows a note. At least one row always stays free; if necessary, the oldest other fixed row is released.

---

## 4. Optimal setting (`optCalc`)

**Task:** The number of sets stays the same. The *last* set should come as close as possible to the target D, but not above it. The other sets are adjusted evenly and are never smaller than `D − tolerance` (5 cm).

1. Target paper `A = paperFor(T)`. If the displayed build-up was taken over unchanged, the app uses the exact, unrounded value. Otherwise the display rounding would create "phantom paper" that would then be distributed across the sets.
2. The last set needs `lastA = D² − H²`.
3. All earlier sets get **the same change δ**, but at least `D − tolerance`. δ is found by bisection until:

   ```
   Σ n · (max(d + δ, minD)² − H²) = A − lastA
   ```

   The same change instead of the same factor means that all rows keep their spacing to each other, just as you would set it on the machine.
4. **Rounding to the grid** (e.g. 0.1 or 1). Each earlier row can be rounded down or up. With up to 12 rows, the app tries **all 2ᴿ combinations** and keeps the one where the last set is `≤ D` and closest to D:

   ```
   last = √(A − Σ n(dᵢ² − H²) + H²)
   ```

5. If the paper is not enough for all sets with at least `D − tolerance`, the app distributes evenly across all sets (`√(A/N + H²)`) and shows a warning.

---

## 5. Splice Bot (`abCalc`)

### 5.1 Task

There are up to 12 **partial reels** with remaining build-up, some with waste at the bottom next to the spool. They should be turned into sets on target. Reels can be spliced into **chains**: when one is empty, the next one continues. Every splice costs time and is a quality risk, and every remainder is waste. We look for the grouping of the reels into chains with **as little waste as possible and as few splices as possible**.

### 5.2 Rules

| Rule | Default | Meaning |
|---|---|---|
| Splice limit without waste | 10 cm | Remaining build-up from which the remainder must be spliced on. Below it, it is waste. |
| Splice limit with waste | 12.3 cm | The same for reels with waste at the bottom. |
| Max. oversize | 5 mm | Sets may be this much larger than target, never more than 5 mm. |
| Max. undersize | 5 cm | Sets may be this much smaller, but only if the paper is just short of one more set on target. |
| Splice worth it from | 2 % | An extra splice is only suggested if it saves at least this much waste, measured as a percentage of one target set. |
| Max. splices per set | 2 | The maximum number of splices allowed inside one finished set. |
| Winders | 2 | Number of winders across which the PM reels are distributed. |
| Waste at bottom of PM reel | 0 | Loss ring on the new reel from the PM. |

The bot is **self-contained**. From the main calculator it only takes the parameters core, spool, factor, max. reel Ø and unit. Sets, waste and splices from the main screen are not included.

### 5.3 Preparation per reel

For each partial reel with build-up *s* and waste at the bottom *a*, the bot calculates:

```
L  = (K + 2a)² − K²             own loss ring
p  = paperFor(s, L)             usable paper
Lp = paperFor(limit, L)         paper equivalent to the splice limit
```

With `P = D² − H²` (paper of one target set) and `Pmin = (D − undersize)² − H²`, all amounts are comparable in "fractions of a set".

### 5.4 Evaluating a chain (every subset)

For **every** one of the `2^m − 1` subsets of reels (4,095 with 12 reels), the bot evaluates what happens if exactly these reels are spliced together:

1. Paper `X = Σ p`. Number of sets `k = ⌊X / Pmin⌋`.
2. **Diameter:**
   - *Tight* case, i.e. `X ≤ k · P`: the paper is enough for k sets, but not for k on target. The k sets are made evenly smaller, rounded down to the grid and clamped to `[D − undersize, D]`.
   - Otherwise: k sets exactly on target.

   The remainder is then `r = X − k · (d² − H²)`.
3. **Where does the remainder stay?** The remainder sits in the *last* reel of the chain. The bot chooses as the last reel the one on which the remainder is most likely to fall **below the splice limit**: among the reels that can hold the remainder, it takes the one with the largest limit value `Lp`.
4. **Splice or waste?** If the remainder is at least the splice limit, it must be spliced to the next PM reel. That is one more splice, but no waste. Below the limit it is waste.
5. **Oversize instead of a splice:** If a splice would be needed, the bot checks whether the k sets, up to +5 mm larger, use enough paper for the remainder to fall below the splice limit. If so, the splice is dropped.
6. **Oversize instead of waste:** If a remainder is left as waste, the sets are made larger up to the oversize limit (`d = min(D + oversize, √(X/k + H²))`). That way as much paper as possible ends up in the sets instead of the waste. This does not apply to a remainder that goes to the PM anyway.
7. **Checking the order:** Splices sit where a reel ends, i.e. at cumulative paper amounts. If such a point falls inside a set, the splice is *in* that set. The bot looks for an order of the reels in which no set contains more than "max. splices per set". With up to 6 reels it tries all permutations; above that it uses heuristics (descending, ascending, alternating large/small). The remainder reel always comes last. If there is no valid order, the chain is invalid.
7a. **Stubs without a set of their own:** If the paper of a chain of several reels is not enough for a single set (k = 0), the chain is only valid if the stubs *together* reach at least the splice limit (`X ≥ max Lp`). They are then spliced to each other and together to the next PM reel: n splices (n − 1 between them, 1 to the PM), all in the first PM set, so n ≤ "max. splices per set". A stub below the splice limit therefore only becomes waste if it can be spliced neither into a chain with sets nor together with other stubs to the PM.
8. **Key figures of the chain:**

   | Figure | Value |
   |---|---|
   | Waste | Remainder if it is not spliced, otherwise 0 |
   | Splices | (reels in the chain − 1) + 1 if spliced to the PM |
   | Deviation | k · \|d − D\| |
   | Splice remainder | Paper that goes to the PM |

### 5.5 Exact optimisation: dynamic programming over subsets

We look for the best **partition** of all reels into chains. The objective is

```
f[set of reels][splices] = the K best partitions (least total waste first)
```

Ties are broken by the smaller deviation from target, then by the smaller splice remainder.

Recursion: for every set of reels *M* and every subset *S ⊆ M* that contains the lowest element of *M*:

```
f[M][a + b] = min( chain(S) + f[M \ S][b] ),   a = splices of S
```

The condition "S contains the lowest element" makes sure each partition is counted only once. The running time is `O(3^m · S)`. With 12 reels that is about 530,000 subset pairs, which runs in about one second in the browser. With the usual 2–6 stubs there is no noticeable wait. The result is **provably optimal** under the rules of 5.4, not just a heuristic.

### 5.6 Which suggestions are shown

`f[all][0 … 2m]` gives a "splices ↔ waste" curve. Only the **Pareto points** are shown: an option with more splices only appears if it lowers the waste by more than 0.5 % of a set.

**Preselection:** The bot starts from the option with the fewest splices. It switches to an option with more splices only if that option saves at least "splice worth it from" % of a set in waste *per extra splice*. Any other option can be selected with a tap.

Waste is shown as the remaining build-up on the reel in question. The app rounds down here so that, for example, 12.29 is not shown as 12.3 and mistaken for the limit. Next to it is the fraction of a target set.

### 5.7 Next-best groupings

The mathematically best plan is not always the smartest one in practice. If, for example, a stub first has to be moved for a few minutes from one winder to the other, a slightly worse grouping is often the better choice. That is why, for the selected number of splices, the bot shows the **next-best groupings** next to the optimum. How many is set by the “Groupings shown” field under “Advanced rules”: `K` = optimum plus alternatives, default 3, at most 10.

For this, the dynamic programming stores not just the best solution per state `(set of reels, splices)`, but the **`K` best** ("k-best DP"). This list is sorted in the same order as for the optimum: waste, then deviation from target, then splice remainder. When combining `chain(S) + f[M \ S][b]`, each of the `K` solutions of the rest is considered. Because the lists are sorted, the loop stops as soon as a combination is worse than the current `K`-th best entry. Each solution remembers which of the `K` solutions of the rest it uses, so each plan can be traced back completely.

Because every partition is produced by exactly one path (lowest element in S, see 5.5), the plans are always **different groupings**. They are also truly the `K` best, not just any good ones. If fewer groupings exist for the selected number of splices, the bot shows fewer.

Each button shows:

- **the chains**, e.g. `T2 · T1+T4 · T3+T5`, so you see at a glance which stubs go together.
- **what the alternative costs**:

  | Label | Meaning |
  |---|---|
  | `+x sets waste` | more waste, as a fraction of a target set (shown from 0.5 % of a set) |
  | `same waste · further from target` | the same waste, but the sets deviate more from target |
  | `equivalent` | no difference in the key figures |

A tap shows the complete plan of the alternative, including the PM change sizes.

### 5.7a Constraints ("What if")

The situation at the machine can be entered as constraints (“Constraints” section in the bot: choose a rule, pick the reel(s) or winder, add). The bot then calculates exactly:

| Constraint | Effect on the calculation |
|---|---|
| A not with B | Every chain containing A and B is invalid. |
| Splice A with B | Every chain containing only one of the two is invalid. |
| A alone | Every chain with A and other reels is invalid. A remainder of A may still go to the PM. |
| A runs first | A comes first in its chain and is never the remainder reel at the end. At most one such reel per chain. |
| A on winder r + do not move | Reels on different winders may not be in the same chain. Reels without a location are free. A stub gets its PM reel on its own winder. |
| Max. n splices | Solutions with more splices are not offered. |

Invalid chains get the value ∞ in the DP. If there is no valid grouping, the bot says so.

### 5.8 Next reel at the PM: change size

Remainders above the splice limit ("stubs") are spliced to a fresh reel from the paper machine. The question is at what build-up the PM reel must be changed so that *stub + new paper* give exactly full sets on target.

For a stub with paper *g* and k sets:

```
new paper    N = k · P − g
change build-up = schwForPaper(N, L_PM)      (L_PM = waste at bottom of PM reel)
```

The app lists the values for k = 1, 2, … up to the max. reel Ø. There is also the row "Splice remainder only": the build-up the stub alone would give on the new reel.

**Several stubs:** The default is **"One PM reel per stub"**. Each stub gets its own PM reel and therefore its own PM splice. The PM reels are distributed across the winders in turn: stub 1 → winder 1, stub 2 → winder 2, stub 3 → winder 1 (next-but-one PM reel), and so on. This way, stubs that do not fit together are never forced into one reel.

As a fallback you can choose **"All on one PM reel"**. The stubs are then spliced one after another to one PM reel, while the "max. splices per set" rule is checked. Whatever no longer fits goes to the next-but-one PM reel.

---

## 5b. Running metres calculator (`lmCalc`, `lmErrCalc`)

### Running metres ↔ diameter

For the same paper, length is proportional to paper area. From a known value (n₀ sets at Ø d₀ have M₀ running metres in total) follows the factor metres per area unit and set:

```
p = M₀ / (n₀ · (d₀² − H²))
running metres(n, d) = p · n · (d² − H²)
```

`H` comes from the parameters. Rule of thumb: at 125 cm and H = 10.6, 1 cm of Ø is about 1.6 % of the set length.

### Defect → change size

The defect is entered in running metres **from the start of the reel (at the spool)**, as counted at the PM: `X`. If the reel is changed at `T` running metres, the defect is `T − X` metres from the start when unwinding (from the outside). That is the only reason the change size moves the defect.

All sets before the defect run at target `D` and each needs `S = p · (D² − H²)`. The defect should be in set j+1 while it is between `Dmin = D − 5 cm` and `Dmax = D + 5 mm`, ideally in the middle `Dm = (Dmin + Dmax) / 2`:

```
T_ideal(j) = X + j · S + p · (Dm² − H²)
T_from(j)  = X + j · S + p · (Dmin² − H²)
T_to(j)    = X + j · S + p · (Dmax² − H²)
```

The running metres are converted to a reel build-up (paper area `T / p`, then as in `schwForPaper` with `K` and `F`). The first 6 options j = 0, 1, 2 … below the max. reel Ø are shown. The set with the defect is ended at the defect instead of splicing it out.

## 5c. Different diameters – least waste (`dmCalc`)

### Task

From one reel with the available build-up `S`, sets with several target diameters `D₁ … Dₘ` (up to 6) are to be wound. We look for the counts `n₁ … nₘ` that leave the least paper over. The 3 best options are shown.

### Paper and allowed ranges

The available paper comes from `paperFor` as everywhere else. An optional waste at the bottom of the reel `a` is subtracted as a loss ring `L = (K + 2a)² − K²`:

```
A = paperFor({K, F, L}, S)
```

Each target Ø gets the same tolerance as in the Splice Bot: `loᵢ = Dᵢ − undersize`, `hiᵢ = Dᵢ + oversize` (default 5 cm and 5 mm, oversize at most 5 mm). A combination `n` needs

```
minU = Σ nᵢ · (loᵢ² − H²)      maxU = Σ nᵢ · (hiᵢ² − H²)      targetU = Σ nᵢ · (Dᵢ² − H²)
```

It is possible if `minU ≤ A`. The rest is `max(0, A − maxU)`. If the rest is 0, the paper can be used up exactly.

### Choosing the diameters

All sets with the same target Ø get the same Ø. So that the paper is used up exactly, the Ø² are shifted linearly between target and limit, by the same fraction `f` for all types:

```
A ≥ targetU:  dᵢ² = Dᵢ² + f · (hiᵢ² − Dᵢ²),   f = (A − targetU) / (maxU − targetU)
A < targetU:  dᵢ² = Dᵢ² − f · (Dᵢ² − loᵢ²),   f = (targetU − A) / (targetU − minU)
```

This keeps every Ø inside its allowed range. If there is still rest, all are at `hiᵢ`.

### Search and ranking

The app tries all count combinations (depth-first search, cut off as soon as `minU > A`). A fixed count per row is used as given. With "Each Ø at least 1×" every count is at least 1. For the last Ø the search counts down from the largest possible number and stops as soon as rest appears, because fewer sets can then only leave more rest. Options are ranked by

1. the least rest,
2. the smallest largest deviation from target (relative to its tolerance),
3. more sets.

With very many combinations (over 1 million steps) the search is limited and a note is shown. The rest is given as build-up (`schwForPaper` without loss ring) and as a share of the paper. "Use in the calculator" writes the sets (Ø rounded to 0.01) and the bottom waste into the main calculator, which then gives the available build-up again.

## 5d. Combination width calculator (`kbCalc`)

### Purpose

On the winder, the paper web of the reel is cut into several rolls side by side. This layout is called a **combination**, its total width the **combination width**. The combination width has two limits:

- **Maximum combination width** `Wmax`: if the combination is wider, no edge trim is left on the winder and the edges of the web are not cut cleanly.
- **Narrowest combination** `Wmin`: if the combination is narrower, the edge trim strip gets too wide and clogs the chute to the pulper.

On top of that comes the number of knives: every winder can only cut a certain number of rolls side by side. This **max. rolls per combination** `R` always applies; otherwise the calculator would suggest combinations that cannot be run at all.

Everything between the combination and the maximum width is waste. The calculator is mainly meant for a **grade or basis weight change** on the paper machine: reject rolls that have to be re-run should fit into a combination that loses as little paper as possible.

### Inputs

| Field | Meaning |
|---|---|
| Narrowest combination (cm) | `Wmin`, lower limit of the combination width (empty = none) |
| Maximum combination width (cm) | `Wmax`, upper limit, required |
| Max. rolls per combination | `R`, the most rolls the winder can cut with its knives, required |
| Combinations shown | how many combinations are listed (empty = 3, at most 20) |
| Roll width (cm) | width `bᵢ` of a roll, up to 8 rows, “+ Add row” |
| Count | `rᵢ` rolls of this width that must be in the combination (empty = any) |
| Each width at least 1× / Width may be dropped | whether every width entered has to appear at least once |

The **count** is not an upper limit: if more rolls of the same width fit and leave less waste, the calculator adds them. Rows with the same width are merged and their counts added.

### Calculation

A combination is a set of counts `n₁ … nₘ`. Its width and waste are

```
W = Σ nᵢ · bᵢ
waste = Wmax − W
allowed if Wmin ≤ W ≤ Wmax and Σ nᵢ ≤ R
waste in % = (Wmax − W) / Wmax · 100
missing rolls = Σ max(0, rᵢ − nᵢ)
```

The app works in 1/100 cm as integers, so that e.g. 3 × 70.5 cm adds up to exactly 211.5 cm and no rounding errors occur at the limits. It sorts the widths in descending order and tries all counts with a depth-first search. Each width gets at most as many rolls as there is room for up to `Wmax` and as there are knives left up to `R`. For the last width only as many of the largest possible counts are checked as combinations are shown: more rolls there make the combination wider without meeting any count worse, so smaller counts can never be better. After more than 2 million steps the search is limited and a note is shown.

### Ranking of the combinations

1. **Fewest missing rolls**: combinations that contain all given rolls always come first, even if another combination would have less waste.
2. **Least waste**, i.e. the widest combination.
3. **Fewer rolls** for the same width.

If there are fewer combinations with all rolls than are to be shown, combinations with missing rolls fill up the list. They are marked “1 roll missing” or “x rolls missing”. If no combination meets all counts, a note is shown above.

### Display

Each combination shows the combination width, the waste in cm and per cent, a bar with the layout (hatched = waste), the rolls per width, the number of rolls (“5 of max. 5”) and the distance to the narrowest combination. Each width with a count is marked “count 2 ✓”, “count 1 + 2 extra” or “count 2 – 1 missing”.

### Example

Rolls 120 cm (count 2), 85 cm (count 1) and 70.5 cm (any), combination 480 to 510 cm, max. 5 rolls per combination, “Width may be dropped”:

| Rank | Combination | Width | Waste | Count |
|---|---|---|---|---|
| 1 | 2 × 120 + 3 × 85 | 495 cm | 15 cm (2.9 %) | met, 85 cm 2× extra |
| 2 | 2 × 120 + 2 × 85 + 1 × 70.5 | 480.5 cm | 29.5 cm (5.8 %) | met |
| 3 | 3 × 120 + 2 × 70.5 | 501 cm | 9 cm (1.8 %) | 1 roll missing (85 cm) |

Rank 3 has the least waste, but it is missing the 85 cm roll. Only the first two combinations contain all given rolls. The combination 1 × 120 + 2 × 85 + 3 × 70.5 = 501.5 cm would have even less waste, but needs 6 rolls and is therefore left out. With max. 4 rolls only 4 × 120 = 480 cm remains (1 roll missing).

If the counts cannot be fitted at all, e.g. 150 cm (count 2) and 100 cm (count 2) at 380 to 400 cm (500 cm together), the calculator shows the combinations with the fewest missing rolls: 2 × 150 + 1 × 100 = 400 cm with no waste, 1 roll missing.

### If no combination fits

If no combination at all lies between `Wmin` and `Wmax`, the app searches up to `Wmax + largest width` for the closest combinations that contain all given rolls and have at most `R` rolls:

- **Too narrow**: the widest combination below `Wmin`, shown as “x cm below the narrowest combination”,
- **Too wide**: the narrowest combination above `Wmax`, shown as “x cm above the maximum width”.

Example: 200 cm (count 3) at 300 to 320 cm gives “Too wide · 600 cm, 280 cm above the maximum width” and a note that the given rolls are already 600 cm wide together. The only options then are to reduce the count, spread the rolls over several combinations or add other widths. If more rolls are given than `R` (e.g. count 3 with max. 2 rolls), the calculator says so directly.

### Limits

The calculator plans a single combination. It does not spread an order quantity over several combinations. It does not take knife spacing, minimum widths per roll or the core width allowance into account: to include them, enter the roll widths with the allowance. Results are saved in the history (filter “Combination width”).

## 5e. Patterns in tonnes (`kfCalc`, tab 2 of the combination width calculator)

### Purpose
An order in tonnes per roll width (e.g. 100 t of 126 cm, 120 t of 95 cm, 80 t of 84 cm, 31 cm “rest as it comes”) is split over several cutting patterns – as in the paper technologist exam.

### Inputs
Untrimmed working width `W`, edge trim per side `R` (default 2 cm), optional max. rolls per combination, roll widths with the requirement in t. Empty requirement = “rest as it comes” (only fills up).

### Calculation
- Usable width = `W − 2·R`, edge trim of a pattern = `W − used width`.
- Each pattern finishes exactly one ordered width (main width):
  `weight per cm = open tonnes of the main width ÷ (count × width)`.
- Every other width gets `count × width × weight per cm`, the edge trim `edge trim × weight per cm`. These tonnes are subtracted (rounded to kg, as on paper) from the order; more than ordered is not allowed.
- All orders and all patterns into which no further roll fits are searched.

### Ranking (textbook rule)
In each pattern the main width has the most rolls, and among the possible patterns the one with the smallest edge trim is used. Sorted by total edge waste (equal to the kg → more main-width rolls first). The best split by pure calculation without this rule is shown additionally (collapsible) if it has less edge waste.

### Example (exercise no. 26)
605 cm, 2 cm edge trim: 4 × 126 + 95 (trim 6 cm, 0.198413 t/cm) → 6 × 84 + 95 (trim 6 cm, 0.158730 t/cm) → 6 × 95 + 31 (trim 4 cm, 86.072 t ÷ 570 = 0.151004 t/cm). Edge waste 1.190 + 0.952 + 0.604 = **2.747 t**. Without the textbook rule 2.641 t would be possible.

## 5f. Set timer (`stProfile`, `stNow`)

### Purpose
Wind a set virtually alongside a winder without flying change: progress, current Ø, time left and the clock time it will be done.

### Calculation
- Running metres `L`: entered, or from the reference set of the running metres calculator: `L = M_ref ÷ (n_ref · (D_ref² − H²)) · (D² − H²)`.
- Linear ramps: ramp-up `t_u` (0 → v), ramp-down `t_d` (v → 0). Metres in the ramps `v · (t_u + t_d) / 2`.
- If `L` is shorter than that, the peak speed is `v_p = √(2·L·v / (t_u + t_d))` (same acceleration, triangular profile).
- Wound metres `m(t)` from the trapezoid/triangle profile, Ø now `d = √(H² + (D² − H²) · m / L)`.
- The start is stored as a timestamp, so the timer keeps running with the app closed. “Already wound” moves the start to the matching point of the profile.
- “Already running at Ø `d₀`” (set already at full speed): already wound `m₀ = L · (d₀² − H²) / (D² − H²)`, start at full speed; if `m₀` would still be in the ramp-up, the rest is calculated without ramp-up, if it is already in the ramp-down, the timer continues there.

### Example
2,500 m/min, ramps 115 s each, 29,003 m: 4,792 m in the ramps, 9:41 min at full speed, 13:31 min in total.

## 6. Rounding and tolerances

- All results are shown with one decimal place. Internally the app keeps calculating with unrounded values so that rounding errors do not add up.
- Set diameters in the Splice Bot lie on a 1 mm grid (0.1 cm). When paper is consumed, the app rounds down so that it never plans more paper than is available.
- The fixed limits are stored in cm and converted via the unit:

  | Unit | Factor |
  |---|---|
  | `mm` | × 10 |
  | `cm` | × 1 |
  | `m` | × 0.01 |

## 7. Limits of the model

- The model assumes uniform paper thickness and winding density. The correction factor F absorbs deviations globally, not per layer.
- Sets with different cores in one calculation are not supported.
- The Splice Bot handles up to 12 partial reels at once. Beyond that, the exact optimisation would be too slow.
