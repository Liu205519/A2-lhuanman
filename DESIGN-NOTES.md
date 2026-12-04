# A2 design notes and video outline

Supporting notes for `A2-lhuanman`. Nothing here is compiled; it exists so every
design decision can be explained, and so the video can be recorded quickly.

---

## 1. The brief's design considerations, answered

### Part 1 — the park's people

| Question | Answer in this design |
| --- | --- |
| Controlled access to data? | `Person`'s fields are `private final`; the constructor validates ID (digits only), name and age, and there are no setters |
| How does printing show all details? | `Person.toString()` builds a labelled block; `Staff`/`Visitor` call `super.toString()` and append their own lines |
| Is a second constructor worthwhile? | Yes: `Visitor(id, name, age)` supplies the default "Day Pass", because most visitors buy one |
| What makes two visitors the same? | `equals`/`hashCode` in `Person`, keyed on the ID and the class, so a duplicate object is the same person |
| Ordering by age? | `Visitor implements Comparable<Visitor>`, `compareTo` compares age then ID |

### Part 2 — attractions and inspectable things

| Question | Answer |
| --- | --- |
| Where does shared attraction state live? | In `Attraction`: ID, name, queue, history, operator, batch size, cycles |
| How is a "generic attraction" prevented? | `Attraction` is `abstract`; only `Ride` and `Show` can be created |
| What form does the identifier take? | A `String` on the attraction (`"RIDE-01"`), so it reads well in the file and the console, and works as a `HashMap` key |
| Shared machinery, different run rule? | `runCycle()` lives in `Attraction`; `canRun()` and `getRefusalReason()` are abstract |
| How is the operator linked? | A `Staff` field with `assignOperator` / `removeOperator`; `hasOperator()` guards every cycle |
| What Java feature joins unrelated types? | An **interface**: `Inspectable`, implemented by `Ride` and `Toilet`, not by `Show` |
| What belongs in the contract, what does not? | Inspection lifecycle only: start, record, finish, closed?, status. No queue, no cycles — a toilet has neither |

### Part 3 — the waiting line

| Question | Answer |
| --- | --- |
| Which structure models FIFO with no cap? | `Queue<Visitor>`, backed by `LinkedList`: `add` at the tail, `poll` from the head, no size limit |
| How is the line displayed in order? | `displayLine()` iterates the queue, which walks head to tail in arrival order |
| What feedback is given? | Every operation returns a message: joined (with position), served (with how many remain), or a warning when the line is empty |

### Part 4 — the visit history

| Question | Answer |
| --- | --- |
| Which collection, and why? | `ArrayList`: it grows, keeps duplicates (a repeat visit is legitimate), and sorts easily |
| How is the whole history traversed? | A for-each loop in `formatHistory` |
| How is "already visited" detected? | `List.contains`, which uses `Visitor.equals` |
| How is a second ordering added? | `VisitorNameOrder implements Comparator<Visitor>` (name, then age), passed to `Collections.sort` |

### Part 5 — operating an attraction

| Question | Answer |
| --- | --- |
| How does a ride differ from a show? | `Ride.canRun()` needs an operator, a non-empty line and no inspection; `Show.canRun()` needs only an operator |
| Where does the cycle template live? | `Attraction.runCycle()` — the steps are identical, only the guard differs |
| Where does "visitors per cycle" live? | `batchSize`, a `final` field set in the constructor and validated as at least 1 |
| How do the queue and history work together? | A cycle polls from the queue and appends to the history, in that order |
| Are refusal cases demonstrated? | Four: no operator, empty line, closed for inspection, show without operator |

### Part 6 — managing the park

| Question | Answer |
| --- | --- |
| Which structure gives one-step lookup by ID? | `HashMap<String, Attraction>` |
| Which collection counts distinct visitors? | `HashSet<Visitor>` — a repeat visitor collapses to one entry |
| What must be true of `Visitor` for that? | `equals`/`hashCode` must be consistent and keyed on identity (the ID) |
| Ordering, uniqueness, fast lookup — which is which? | `ArrayList` preserves order, `HashSet` enforces uniqueness, `HashMap` gives keyed lookup, `LinkedList`-backed `Queue` gives FIFO |

### Part 7 — backup and restore

| Question | Answer |
| --- | --- |
| How are checked I/O failures handled? | `try-with-resources` plus `catch (IOException)`, reporting a message instead of crashing |
| What if the file is missing or a line is bad? | Missing file → one warning; bad line → the line is skipped and everything else still loads |
| How are resources always closed? | The writer and reader are declared in `try-with-resources`, so they close on every path |
| What messages are shown? | "Saved N attractions…", "Loaded park…", and one line per skipped record |

### Part 8 — running the park concurrently

| Question | Answer |
| --- | --- |
| How do several attractions run at once? | `AttractionRunner` tasks submitted to a fixed thread pool |
| How does main wait for all of them? | `pool.shutdown()` then `awaitTermination(30, TimeUnit.SECONDS)` |
| What can go wrong with the shared total? | Lost updates from read-modify-write races; solved with `AtomicInteger` |
| Is there a ready-made pool? | Yes: `Executors.newFixedThreadPool(3)` |

---

## 2. Why this collection and not the alternative

The brief asks for the reason, not just the choice, so this is the comparison behind
each one.

| Used | Alternative I rejected | Why |
| --- | --- | --- |
| `Queue<Visitor>` backed by `LinkedList` | `ArrayList` used as a queue | Removing the first element of an `ArrayList` shifts every remaining element; `poll()` on a `Queue` is the operation the waiting line actually needs, and the type says "first in, first out" to anyone reading it |
| `ArrayList<Visitor>` for the history | `LinkedList` | The history is appended to and then sorted for display; `ArrayList` gives fast index access and sorts efficiently. A `LinkedList` would sort slower and gain nothing, because nothing is removed from the middle |
| `ArrayList<Visitor>` for the history | `HashSet` | The same visitor may be served twice in a day, and that is a fact the park wants recorded. A set would silently swallow the second visit — exactly what Part 6 must not do at park level |
| `HashMap<String, Attraction>` | `ArrayList<Attraction>` with a loop | Looking an attraction up by ID is the one thing Part 6 does constantly; a map is one step, a list is a scan. A `TreeMap` would also work but buys sorted keys the design does not need |
| `HashSet<Visitor>` for distinct visitors | `ArrayList` plus a manual `contains` | The set removes duplicates by definition; a list would need a linear `contains` per insertion and relies on the same `equals`/`hashCode` anyway |
| `LinkedHashMap` in `ParkStorage.save` | `HashMap` | Two runs should produce the same file. A `HashMap` iterates in hash order, which changes the file between runs; `LinkedHashMap` keeps the order the objects were met in |

The pair that matters most for the video: an attraction's history is a **List**
because a repeat visit is real data, while the park's total is a **Set** because a
person is a person however many attractions they visited. The same run prints ten
seats but six distinct visitors.

---

## 3. The four pillars, and exactly where they are

**Encapsulation** — `Person` and `Attraction`: `private final` fields, validation in
the constructor, no setters; `getWaitingLine()` and `getServedHistory()` return
copies so callers cannot change the internal collections.

**Abstraction** — `Person` and `Attraction` are abstract with abstract methods
(`getRoleDescription`, `canRun`); `Inspectable` hides the inspection lifecycle
behind five methods.

**Inheritance** — `Staff`/`Visitor` extend `Person`; `Ride`/`Show` extend
`Attraction`; each subclass calls `super(...)` and `super.toString()`, so shared code
is written once.

**Polymorphism** — `Attraction` references call `runCycle()`, and each kind
behaves differently; `Staff.performInspection` takes an `Inspectable`, so the same
method inspects a ride and a toilet.

---

## 4. Video outline (5 minutes, 9 slides)

The A2 video must cover **both** the four pillars and the collections. The recorded script
lives in `A2-视频文稿.md`; this is the structure it follows.

| Time | Slide | Content |
| --- | --- | --- |
| 0:00–0:20 | Title | Who you are, what the system models, that `main` is the demonstration |
| 0:20–0:48 | System map | Two families plus the `Inspectable` contract that crosses them |
| 0:48–1:24 | Encapsulation | Private final fields, constructor validation, `getWaitingLine()` returning a copy |
| 1:24–2:00 | Abstraction | `Attraction` abstract for the family, `Inspectable` interface for the capability |
| 2:00–2:36 | Inheritance | Staff/Visitor extend Person, Ride/Show extend Attraction, Toilet does not |
| 2:36–3:12 | Polymorphism | One `runCycle()`, four different refusals, `performInspection` on two unrelated types |
| 3:12–3:55 | Collections | `Queue`, `ArrayList`, `HashMap`, `HashSet`, `LinkedHashMap` — and ten seats vs six people |
| 3:55–4:35 | The run | Save/load `MATCH`, damaged and missing files, concurrent tally 12 = 12 |
| 4:35–5:00 | Close | The collection you pick decides how the rest of the program behaves |

---

## 5. Still to do before submitting

1. **GitHub (done).** The repository holds the project in meaningful commits, one file or
   group per commit, each message naming the part it belongs to.
2. **WakaTime (configured).** The plugin, the CLI and the API key are set up, and
   `.wakatime-project` makes the project name resolve to `A2-lhuanman`. Still the owner's
   job: export the report as `A2-lhuanman-WakaTime.png` before the deadline.
3. **Video.** Record with the outline above, upload to SCU OneDrive, get a link.
4. **GenAI declaration.** Use the exact wording in the A2 brief (it is spelled out
   there, unlike A1).
5. **Zip.** Compress the project as `A2-lhuanman.zip`.

> Be ready to explain any line of this code. The brief treats a submission you
> cannot explain as an academic misconduct matter.
