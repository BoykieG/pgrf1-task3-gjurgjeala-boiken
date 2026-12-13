# Úloha 3: Transformace a zobrazení drátového modelu 3D tělesa

**Cvičení:** c02 | **Autor:** Gjurgjeala Boiken | **Předmět:** PGRF1

## Spuštění

Projekt je určen pro JDK 17+ (`switch` se šipkovou syntaxí). Spusťte třídu `Main` (`src/Main.java`).
Otevře se okno 800×600. Splněné požadavky jsou popsány v `doc/PozadavkyPGRF1_Task3_2026.docx`.

## Scéna

| Objekt | Skupina / typ | Klávesa výběru |
|---|---|---|
| Jehlan | 1. skupina těles | 1 |
| Kužel | 2. skupina těles | 2 |
| Torus | 3. skupina těles | 3 |
| Fergusonova kubika | kubika | 4 |
| Bézierova kubika | kubika | 5 |
| Coonsova kubika | kubika | 6 |
| Vivianiho křivka | parametrická křivka | 7 |

Osy scény: X červená, Y zelená, Z modrá (bez modelovací transformace).

## Ovládání

| Akce | Funkce |
|---|---|
| **W / S / A / D** | pohyb kamery vpřed / vzad / vlevo / vpravo |
| **Q / E** | otočení kamery doleva / doprava |
| **Shift / Ctrl** | pohyb kamery nahoru / dolů |
| **tažení myší** (levé tl.) | rozhlížení |
| **kliknutí myší** na těleso nebo klávesy **1–7** | výběr aktivního objektu (žlutě), kliknutí do prázdna výběr zruší |
| **šipky**, **PgUp / PgDn** | posun aktivního objektu (X, Y / Z) |
| **I / K**, **J / L**, **U / O** | rotace kolem osy X, Y, Z |
| **R / F** | zvětšení / zmenšení |
| **M** | globální / lokální transformace (osy scény / osy objektu) |
| **P** | pravoúhlá / perspektivní projekce |
| **K** | přísné / přesné ořezání |
| **Mezerník** | animace aktivního objektu |
| **,** / **.** | méně / více segmentů křivek |
| **C** | reset scény a kamery |
| **H** | nápověda |

## Struktura projektu

```
src/
├── Main.java
├── transforms/  Vec3D, Point3D, Mat4, Camera, Cubic
├── model/       Solid, Pyramid, Cone, Torus, Curve3D, SceneObject
├── render/      Renderer (mvp, ořezání, dehomogenizace, transformace do okna)
├── raster/      Raster, RasterBufferedImage
├── rasterizer/  LineRasterizer, LineRasterizerTrivial, LineRasterizerGraphics
├── view/        Window, Panel
└── controller/  Controller3D
doc/             PozadavkyPGRF1_Task3_2026.docx
```

## Poznámky k řešení

- Matice jsou pro **řádkové vektory** (`p' = p · M`, složení „nejdřív A, pak B“ je `A.mul(B)`), osa Z míří nahoru.
- Zobrazovací řetězec: `model · view · projection` → ořezání v homogenních souřadnicích
  (−w ≤ x, y ≤ w, 0 ≤ z ≤ w) → dehomogenizace → transformace do okna.
- Přísné ořezání zahazuje hrany, které zčásti leží mimo zobrazovací objem; přesné ořezání (Liang–Barsky) je dořízne.
- Kubiky jsou definovány maticí báze: `p(t) = [t³ t² t 1] · M · G`.
  Ferguson: G = P1, P4, tečné vektory; Bézier a Coons: G = čtyři řídicí body.
