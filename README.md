# A2-lhuanman — Theme Park Attraction and Visitor Management System

**PROG2004 Object Oriented Programming — Assessment 2**
Liu Huanman (刘欢漫) — Student ID 25259078

A Java project that models the backbone of a theme park: the people, the
attractions, the waiting lines and visit histories, the park-wide reporting, a
backup file, and attractions running at the same time. There is no user interface,
which matches the brief: `main` is a scripted simulation that prints its results.

---

## How to run

The project uses the default package, with `AssignmentTwo` holding `main` in the
`src` directory, as the brief describes.

```bash
cd A2-lhuanman
javac -d out src/*.java
java -cp out AssignmentTwo
```

On Windows:

```bat
javac -d out src\*.java
java -cp out AssignmentTwo
```

The program writes two files next to the project when it runs —
`A2-park-backup.txt` (the saved park) and `A2-park-corrupt.txt` (a deliberately
damaged file used to demonstrate error handling). Both are regenerated on every
run.

`console-output.txt` in the project root is the output of one complete run, kept as
evidence of the demonstration.

---

## Classes

| Class | Role | Part |
| --- | --- | --- |
| `AssignmentTwo` | Entry point; eight commented demonstration sections | all |
| `Person` | **Abstract** base: ID (digits only), name, age, equality by ID | 1 |
| `Staff` | A member of staff: role, years of service, `performInspection()` | 1, 2 |
| `Visitor` | A visitor: ticket type, `Comparable` by age, second constructor | 1 |
| `VisitorNameOrder` | `Comparator` ordering visitors by name, then age | 4 |
| `Inspectable` | **Interface**: start/record/finish an inspection, closed state, status | 2 |
| `InspectionRecord` | Composition helper holding the closed flag and last result | 2 |
| `Attraction` | **Abstract**: ID, name, queue, history, operator, batch size, cycles, `runCycle()` | 2, 3, 4, 5 |
| `Ride` | Attraction that runs only when someone is waiting; also `Inspectable` | 2, 5 |
| `Show` | Attraction that runs to an empty house; **not** inspectable | 2, 5 |
| `Toilet` | A facility that is inspectable but is **not** an attraction | 2 |
| `ParkTally` | `AtomicInteger` park-wide total of visitors served | 8 |
| `Park` | `HashMap` of attractions, lookup by ID, distinct visitors via `HashSet` | 6 |
| `ParkStorage` | Saves and loads the park as a text file, forgiving bad records | 7 |
| `AttractionRunner` | `Runnable` task running N cycles on one attraction | 8 |

The two shapes that matter:

```
Person (abstract)
  +-- Staff          (role, years of service)   + performInspection(Inspectable)
  +-- Visitor        (ticket type)  Comparable<Visitor>

Attraction (abstract: queue, history, operator, batch size, cycles)
  +-- Ride   implements Inspectable   -> runs only if someone is waiting
  +-- Show                            -> runs even to an empty house

Toilet implements Inspectable         -> not an attraction at all
```

---

## Where each part of the brief lives

Use this to find the evidence for each rubric row quickly.

| Part | What the brief asks for | Where it is | What the console shows |
| --- | --- | --- | --- |
| 1 | Staff and visitor classes, ordering by age, equality | `Person`, `Staff`, `Visitor`, `VisitorNameOrder` | "Visitors ordered by age", `jack.equals(jackAgain)` = true, HashSet size 1 |
| 2 | Attraction family, Toilet, inspectable contract | `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable`, `InspectionRecord` | operator assigned and removed; "item closed during inspection: true"; Show is not inspectable |
| 3 | Waiting line, FIFO, feedback | `Attraction.joinLine/serveNext/displayLine` | "Joined the line … (position 1)", "Next to be served … (2 still waiting)" |
| 4 | Visit history, two orderings | `Attraction.recordVisit/hasVisited/displayHistory*` | history in service order, by age, and by name then age |
| 5 | Running a cycle, refusing with a reason | `Attraction.runCycle`, `Ride.canRun`, `Show.canRun` | four refusals, and a show "ran to an empty house" |
| 6 | Park lookup, seats, distinct visitors | `Park` (`HashMap`, `HashSet`) | "Found by ID …", seats per attraction, distinct visitors |
| 7 | Backup and restore, coping with bad files | `ParkStorage` | 4 attractions all `MATCH`; missing file and damaged file warnings |
| 8 | Concurrent cycles, park-wide total | `AttractionRunner`, `ParkTally` | `[pool-1-thread-2] …`, "tally 12 / sum 12" |

---

## Collections used, and why

| Collection | Where | Why this one |
| --- | --- | --- |
| `Queue<Visitor>` (`LinkedList`) | `Attraction.waitingLine` | Visitors are served strictly in arrival order; a queue gives `add` at the tail and `poll` from the head in one step, and has no size limit |
| `ArrayList<Visitor>` | `Attraction.servedHistory` | Grows without a fixed size, allows the same visitor more than once, and can be sorted and copied easily |
| `HashMap<String, Attraction>` | `Park.attractions` | Finds an attraction from its identifier in a single step instead of searching a list |
| `HashSet<Visitor>` | `Park.distinctVisitorCount()` | Holds each visitor once, which is exactly the "counted once" rule; relies on `Visitor.equals`/`hashCode` |
| `LinkedHashMap` | `ParkStorage.save()` | Keeps the file in a predictable order while still removing duplicate staff and visitors |
| `List` + `Collections.sort` | History listings | One natural ordering (`Comparable` by age) and one independent ordering (`Comparator` by name then age) |

The deliberate contrast: an attraction's history is a **List** because the same
visitor may be served several times, while the park's distinct total is a **Set**
because a person who visits twice is still one person.

---

## Design decisions in short

* **`Person` is abstract and shared.** The ID, name and age rules are written once;
  `Staff` and `Visitor` add only what is different.
* **Equality is by ID, and by kind of person.** A `Visitor` and a `Staff` member
  with the same number are different people, which is why `equals` compares the
  class as well as the ID.
* **`Attraction` is abstract and holds the whole cycle.** `runCycle()` is the
  template: check `canRun()`, take up to `batchSize` visitors from the front,
  append them to the history, count the cycle. `Ride` and `Show` supply only
  `canRun()` and the refusal reason.
* **`Inspectable` is an interface, not a superclass.** A ride and a toilet share no
  ancestor, so inheritance cannot express "both can be inspected"; an interface can.
  `Show` deliberately does not implement it.
* **`InspectionRecord` is composition.** `Ride` already extends `Attraction` and
  `Toilet` extends nothing, so the shared inspection state is held in a helper
  object that both contain and delegate to.
* **`runCycle()` is `synchronized`.** A cycle changes the queue, the history and the
  cycle count together, so two threads must not interleave inside it.
* **`ParkTally` uses `AtomicInteger`.** Several attractions update the same total at
  the same time in Part 8; an atomic read-add-write cannot lose an update.
* **`AttractionRunner` adapts an attraction into a task.** `Attraction` is not
  `Runnable`: what an attraction is and how a thread runs it are separate concerns.
* **Loading a backup is forgiving.** A missing file, a bad number or an unknown
  record is reported and skipped; the rest of the park still loads.
* **Every operation returns a message.** `main` prints them, so the console shows
  what happened — including every refusal and why.

---

## Submission checklist

| Item | Status |
| --- | --- |
| Java project, all sources | `A2-lhuanman/` |
| Zipped project | `A2-lhuanman.zip` |
| GitHub repository | <https://github.com/Liu205519/A2-lhuanman> (public) |
| WakaTime report | plugin and CLI configured; `.wakatime-project` keeps the project name stable - report exported by the owner |
| 5-minute video (four pillars **and** collections) | script and slide outline in `DESIGN-NOTES.md` section 4 |
| GenAI declaration | worded from the template in the brief, declared in the submission comments |
