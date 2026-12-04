# Parcelis — Courier Service Type Selector

A premium, semi-dark courier service selection website built with **Java 17**, semantic **HTML** and
hand-written **CSS**. Users browse three courier services, compare speeds and pricing, then price a
parcel by entering its weight and destination zone. Every validation step, calculation and quote is
produced by Java on the server — there is **no JavaScript anywhere** in the project.

The interface is designed to look like a real courier-technology startup: sticky glass navigation,
gradient accents, soft shadows, animated CSS route visuals and a fully responsive layout.

---

## 1. Project overview

| Item | Value |
|---|---|
| Language / runtime | Java 17 (standard JDK, no build tool) |
| HTTP server | `com.sun.net.httpserver.HttpServer` (JDK built-in) |
| Front end | HTML5 + CSS3 only |
| JavaScript | None — no scripts, no inline handlers, no frameworks |
| Storage / APIs | None — fixed prototype rates held in Java source |
| Default URL | <http://localhost:8081> |

All quote logic lives in Java:

```
Total = base charge + (parcel weight × per-kg rate) + zone fee
```

Currency is handled with `BigDecimal` and always displayed with two decimal places and the ₹ symbol.

---

## 2. Features

- **Five working pages / tabs** — Home, Services, Get a Quote, How It Works, About. Navigation uses
  ordinary links and Java-served routes; the active tab is marked with `aria-current="page"`.
- **Quote calculator** — courier service dropdown, parcel weight input and destination zone select,
  all generated from Java objects and enums.
- **Full server-side validation** — missing service, unknown service, missing weight, non-numeric
  weight, zero weight, negative weight, missing zone and unknown zone are all rejected with clear
  Java-generated messages. Invalid input never produces a quote.
- **Detailed quote panel** — service, weight, zone, base charge, weight charge, zone fee, total and
  delivery estimate, with the total as the visual highlight.
- **Form state preservation** — after a validation error the entered weight and selections are kept.
- **Service cards** — Standard, Express and Same-Day with base charge, per-kg rate, zone fees and
  delivery estimate. Express is visually recommended without changing its pricing.
- **Premium UI** — sticky blurred header, gradient accents, animated CSS parcel visual, hover
  elevation on cards, responsive grids and a mobile navigation that scrolls horizontally.
- **Accessibility** — skip link, semantic landmarks, real `<label>` elements, visible focus rings,
  native form constraints, `role="alert"` error summary, text (not colour) based error wording, and
  `prefers-reduced-motion` support.
- **CSS-only motion** — fade-in reveals, floating parcel, drifting glows, scanning line, hover lifts;
  no scroll observers or animation libraries.

---

## 3. Requirements

- **JDK 17** (or newer) installed and on the `PATH` — check with `java -version`.
- No Maven, Gradle, database, external library or internet access is required.
- The code is compiled with `--release 17` compatible syntax.

---

## 4. Folder structure

```
Courier Service Type Selector/
├── src/
│   └── main/
│       └── java/
│           └── courier/
│               ├── Main.java               entry point + port handling
│               ├── CourierServer.java      HttpServer, routing, GET/POST handling
│               ├── Shipment.java           abstract base class
│               ├── StandardShipment.java   subclass
│               ├── ExpressShipment.java    subclass
│               ├── SameDayShipment.java    subclass
│               ├── Zone.java               enum A / B / C
│               ├── Quote.java              immutable quote result
│               ├── QuoteRequest.java       server-side validation
│               ├── ServiceCatalog.java     ArrayList<Shipment> of services
│               ├── PageRenderer.java       Java-generated result/error markup
│               └── ResourceFiles.java      reads resources from disk
├── resources/
│   ├── index.html
│   ├── services.html
│   ├── quote.html
│   ├── how-it-works.html
│   ├── about.html
│   └── style.css
├── out/                                    compiled classes (created by javac)
└── README.md
```

---

## 5. Compilation (Windows — Command Prompt or PowerShell)

Open a terminal in the project folder (the folder that contains `resources/`):

```bat
cd "C:\Users\GOUTHAM\Desktop\Goutham\Courier Service Type Selector"
mkdir out
javac -encoding UTF-8 -d out src\main\java\courier\*.java
```

If you have a JDK newer than 17 and want to guarantee Java 17 language level:

```bat
javac --release 17 -encoding UTF-8 -d out src\main\java\courier\*.java
```

Git Bash equivalent:

```bash
cd "/c/Users/GOUTHAM/Desktop/Goutham/Courier Service Type Selector"
mkdir -p out
javac -encoding UTF-8 -d out src/main/java/courier/*.java
```

There is nothing else to install.

---

## 6. Run

```bat
java -cp out courier.Main
```

The server starts on port **8081** and prints:

```
  Parcelis - Courier Service Type Selector
  Server running at http://localhost:8081
  Press Ctrl + C to stop.
```

Open **<http://localhost:8081>** in a browser.

If port 8081 is already in use, pass a different port:

```bat
java -cp out courier.Main 9090
```

Then open <http://localhost:9090>. Run the command from the project root — the server reads the
`resources` folder relative to the working directory.

> Note: port 8080 is commonly occupied by other local tools, which is why this project defaults to
> 8081.

---

## 7. Routes

| Method | Path | Page |
|---|---|---|
| GET | `/` or `/index.html` | Home |
| GET | `/services` | Services |
| GET | `/quote` | Quote calculator (optionally `?service=express`) |
| POST | `/quote` | Validate + calculate quote |
| GET | `/how-it-works` | How It Works |
| GET | `/about` | About |
| GET | `/style.css` | Stylesheet |
| any | unknown path | Java-generated 404 page |

All navigation is ordinary `<a href="...">` markup and all forms are normal HTML `GET`/`POST`
submissions that reload the page.

---

## 8. Pricing model

Illustrative fixed prototype rates (not live carrier tariffs):

| Service | Base charge | Per kg | Zone A | Zone B | Zone C | Delivery |
|---|---:|---:|---:|---:|---:|---|
| Standard | ₹40 | ₹20 | ₹0 | ₹20 | ₹40 | 3–5 days |
| Express | ₹80 | ₹35 | ₹20 | ₹40 | ₹70 | 1–2 days |
| Same-Day | ₹140 | ₹50 | ₹40 | ₹70 | ₹100 | Same day |

Destination zones: **Zone A — Nearby**, **Zone B — Regional**, **Zone C — Remote**.

---

## 9. Example successful quote

**Input:** Express, 1.5 kg, Zone B.

**Result panel:**

| Line | Amount |
|---|---:|
| Base charge | ₹80.00 |
| Weight charge (1.5 kg × ₹35.00) | ₹52.50 |
| Zone fee | ₹40.00 |
| **Total** | **₹172.50** |
| Estimated delivery | 1–2 days |

Other reference quotes:

- Standard, 2 kg, Zone A → ₹40.00 + ₹40.00 + ₹0.00 = **₹80.00** (3–5 days)
- Same-Day, 1 kg, Zone C → ₹140.00 + ₹50.00 + ₹100.00 = **₹290.00** (Same day)

---

## 10. Example invalid input

Submitting **Express, weight `0`, Zone B** returns the page with HTTP 400 and the Java-generated
message:

> **We could not calculate that quote**
> - Parcel weight must be greater than zero.

No quote panel is produced. Similarly:

| Submitted value | Message shown |
|---|---|
| weight `-2` | Parcel weight cannot be negative. |
| weight `abc` | Parcel weight must be a number, for example 1.5. |
| weight empty | Please enter the parcel weight in kilograms. |
| service empty | Please choose a courier service. |
| service `drone` | That courier service is not available. Choose Standard, Express or Same-Day. |
| zone empty | Please choose a destination zone. |
| zone `Z` | That destination zone is not available. Choose Zone A, Zone B or Zone C. |

Multiple problems are reported together, and the submitted weight stays in the input field.

### Test cases (verified against the running server)

| # | Input | Expected | Actual |
|---|---|---|---|
| 1 | Express, 1.5 kg, Zone B | ₹172.50, 1–2 days | ₹172.50, 1–2 days |
| 2 | Standard, 2 kg, Zone A | ₹80.00 | ₹80.00 |
| 3 | Same-Day, 1 kg, Zone C | ₹290.00 | ₹290.00 |
| 4 | Weight `0` | Validation error | "Parcel weight must be greater than zero." |
| 5 | Weight `-2` | Validation error | "Parcel weight cannot be negative." |
| 6 | Weight `abc` | Validation error | "Parcel weight must be a number, for example 1.5." |
| 7 | No service value | Validation error | "Please choose a courier service." |
| 8 | Zone `Z` | Validation error | "That destination zone is not available…" |

You can repeat them with curl while the server runs:

```bash
curl -X POST -d "service=express&weight=1.5&zone=B" http://localhost:8081/quote
curl -X POST -d "service=express&weight=0&zone=B"   http://localhost:8081/quote
```

---

## 11. Java object-oriented design

- **Abstraction** — `Shipment` is abstract and declares what every service must provide
  (`getBaseCharge`, `getPerKgRate`, `getZoneFee`, `calculatePrice`, `getDeliveryEstimate`).
- **Encapsulation** — `Shipment` keeps `weightKg` and `zone` private; only getters expose them.
  `Quote` is immutable (built once from a shipment).
- **Inheritance** — `StandardShipment`, `ExpressShipment` and `SameDayShipment` extend `Shipment`
  and reuse its constructor and weight-charge calculation.
- **Method overriding** — each subclass supplies its own base charge, per-kg rate, zone fee table,
  price calculation and delivery estimate.
- **Polymorphism** — `ServiceCatalog` stores an `ArrayList<Shipment>` of prototypes, and
  `PageRenderer` builds the dropdown, quote panel and error list from `Shipment` / `Quote`
  references without knowing the concrete class. Adding a fourth service means adding one subclass
  and one catalog entry.
- **Enums** — `Zone` holds the three zones, their display labels and safe lookup (`fromCode`).
- **Validation object** — `QuoteRequest` collects all input problems and only creates a `Shipment`
  when the input is completely valid.
- **Money handling** — `BigDecimal` with `RoundingMode.HALF_UP` and scale 2 avoids floating-point
  rounding errors in prices.

---

## 12. How the CSS animations work without JavaScript

Everything is declarative CSS:

- **Page-load reveals** — `.reveal` runs a `fadeUp` keyframe animation on load, with `.d1`–`.d4`
  classes adding staggered `animation-delay` values.
- **Courier visual** — `@keyframes parcelFloat` gently bobs the parcel, `@keyframes drift` moves the
  blurred glow orbs, `@keyframes sparkPulse` pulses the route marker and `@keyframes scan` sweeps a
  light line across the hero panel.
- **Hover effects** — CSS `transition` on `transform`, `box-shadow` and `border-color` lifts cards
  and buttons and animates the arrow inside link labels.
- **Smooth scrolling** — `html { scroll-behavior: smooth; }` with `scroll-padding-top` so anchored
  sections clear the sticky header.
- **Active navigation** — the current page is highlighted through `[aria-current="page"]` styling
  chosen by the server-rendered HTML, not JavaScript.
- **Reduced motion** — a `@media (prefers-reduced-motion: reduce)` block disables smooth scrolling
  and shrinks every animation/transition to effectively zero, while making sure revealed content
  stays visible.

There are no scroll listeners, IntersectionObservers or animation libraries, so animations never
depend on scroll position or scripting.

---

## 13. Accessibility & responsiveness

- Semantic landmarks (`header`, `nav`, `main`, `section`, `article`, `footer`) and one `<h1>` per page.
- Every form control has a visible `<label>` plus hint text linked with `aria-describedby`.
- Native HTML validation attributes (`required`, `type="number"`, `step`, `min`) on top of Java
  validation.
- Keyboard-friendly navigation with a visible `:focus-visible` ring and a "Skip to content" link.
- Errors use an icon and explicit text, not colour alone; the error block is announced via
  `role="alert"`.
- Responsive breakpoints at 1080 / 980 / 900 / 760 / 620 / 420 px; below 900 px the navigation
  becomes a horizontally scrollable row and all grids collapse to a single column.
- Table regions scroll horizontally on small screens instead of overflowing the page.

---

## 14. Notes & disclaimer

This is an academic hackathon prototype. Rates are illustrative fixed values, no parcel is booked,
no payment is taken and no data is stored. The project intentionally avoids JavaScript, frameworks,
databases and external services to demonstrate server-rendered Java OOP.

---

## 15. Hosting on a free Java host (Render / Railway / Koyeb)

This app needs a real JVM, so it cannot run on static-only or edge/Worker hosting. The project ships
a `Dockerfile` that builds with `eclipse-temurin:17-jdk` and runs on `eclipse-temurin:17-jre`.

`Main` resolves its port in this order:

1. command-line argument — `java -cp out courier.Main 9090` (binds `127.0.0.1`)
2. the `PORT` environment variable — used by cloud hosts (binds `0.0.0.0`)
3. the default `8081` (binds `127.0.0.1`)

So a local run behaves exactly as before, and a hosted run automatically listens on the public
interface and the port the platform assigns. HTTPS is terminated by the host in front of the app.

Deploy on Render (free plan):

1. Push this folder to a GitHub repository.
2. Render Dashboard → **New → Web Service** → connect the repository.
3. Language **Docker** (detected from the `Dockerfile`), Instance Type **Free** → **Create Web Service**.
4. Render builds the image, injects `PORT`, serves it at `https://<name>.onrender.com` with a free
   TLS certificate. The free instance sleeps after 15 idle minutes and wakes on the next request
   (about a minute), so the first visit after a pause is slow.
