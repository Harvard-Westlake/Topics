# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

This is the public student-facing curriculum repository for a Harvard-Westlake computer science course (the course name and GitHub repo are set in `_admin/_configuration/course.json`). Student-facing content is Markdown-only, rendered on GitHub. Course-planning tooling (course hub, planner UI, verifier) lives in underscore-prefixed folders and is never student-facing. Teachers collaborate here via branches and change requests reviewed in meetings; students have read access.

No credentials are ever stored in this repo — each teacher keeps their own Canvas token in a gitignored root `.env` (copy `.env.example`). Final exam content lives only in the private sibling `../Admin` repo (along with instructor solutions); the hub reads it cross-repo and only ever pushes date/points placeholders to Canvas.

## Structure

```
Topics/
  view.html             — the live lesson viewer Canvas links to (served by GitHub Pages;
                          see "Live lesson view")
  <topic-name>/
    README.md           — overview and lesson index for the topic
    <subtopic>/
      README.md         — individual lesson
  _modules/             — curated module JSONs (reusable unit plans) imported by the course hub
  _admin/               — course administration namespace (tooling, config, docs)
    _hub/               — THE course hub: tabbed web app (Courses / Year Schedule /
                          Module Planner / Module Editor / Syllabus),
                          python3 _admin/_hub/server.py → port 5050
    _schedules/         — per-teacher year-plan JSONs edited by the hub's Year Schedule tab;
                          calendars/ holds compressed .ics imports (real class meeting
                          dates/times per block, used instead of the weekday grid when bound)
    _instructions/      — authoring guides for maintaining lessons
    _coursePlannerUI/   — standalone stdlib-only planner (superseded by _hub's Module
                          Planner tab; kept as a credential-free fallback)
    _configuration/     — module.schema.json defining the curated module format
    _lessonplans/       — GENERATED readable summaries of _modules — never edit by hand
    _verification/      — verify.py link/reference checker (also runs in CI on push)
```

Current topics: `ComputerSetup/` (InitialInstall), `Terminal/` (Basics), `GitUsage/` (RepositoriesAndCommits, BranchingAndMerging, ForksAndCollaboration, FileHashing), `GitProject/` (ProjectSetup, InitAndBlobs, PeerCodeVerification, Trees, PeerTreeVerification, Commits, Branches, CodingStandards), `MiniGPT/` (Tokenizer, MarkovBaseline, FixedAttention, TrainableBigram, ObjectNetwork, ScalarAutograd, SingleHeadAttention, DenseEngine, TransformerBlock, TrainingAndGeneration, Capstone), `WebProgramming/` (WebsiteHosting, DOMEventsAndStorage, JavaScriptAndCursor, DebuggingJavaScript, PersistenceAndIntermediateWeb, InterfacingWithAI, DatabasesAndCollections, UserFlowAndLogging, SSHKeysAndCORS, NetworkStack, Playtesting), `LearningWidget/` (LearningWidget, WidgetIteration, PeerReview, WidgetPresentations), `AppDesign/` (LearningToDesign, CommunicatingDesign, DesignChallenge, DesignReview, IterativeDesign, TeamDesignAndPitch, GroupDesignReview, DesignRefinement, MergeDesigns, UXAndArtDirection, AmbiguityAndArchitecture, TechnicalSpecification, CombineTechSpecs, MVPPlanning, ScrumAndStandup), `GroupProgramming/` (DeliverablesAndIssueTracking, SprintWork, MVPAndMergeDiscipline, CodeReviewAndPresentation, IssuesAsWorkRequests, RefactorAndReadme, HelpAClassmate, FinalWrapUp), `HashingCryptoP2P/` (HexadecimalAndHashing, DigitalSignatures, PeerToPeerNetworks), `Blockchains/` (TransactionsAndLedgers, BitcoinAndWallets, MempoolAndWalletProgramming, KeysAndLayerTwo, SmartChainsAndWrappedBitcoin, TokensInJava, ProofOfStake, WritingCodeOnEthereum, VyperCustomBehavior, ERC20Deployment, CryptoResearchProject), `AdvancedEVM/` (WrappedTokensAndLayerTwo, DecentralizedFinance, IPFSAndNFTs, Web2Web3App), `DNDReview/` (DNDReview)

## Root README

`README.md` at the repo root must always reflect the current structure. Whenever a topic or subtopic is added, renamed, or removed:

1. Update the top-level `README.md` — one bold linked entry per topic (with a one-sentence summary), and a bulleted list of its subtopics beneath it.
2. Keep the order in `README.md` consistent with the folder order.

Format:

```markdown
**[Topic Name](TopicFolder/)**  
One-sentence description of the topic.

- [Subtopic](TopicFolder/Subtopic/) — one-line summary
```

## Lesson writing rules (cross-check on every edit)

Whenever a lesson README, ASSIGNMENT.md, doc, milestone, activity, or review file is created or modified, check the **whole file** against every rule below and the rest of this file, not just the lines you touched. Most lessons written before 2026-10 break some of these; `GitProject/Commits` is the reference lesson, and the rest are brought in line once it is approved. Until then, fix whatever file you touch.

1. **No long dashes (—) in student-facing text**, including titles, tables, and nav lines. Use a colon, a period, or a comma; where a separator is needed use ` - ` in titles and ` | ` in nav lines. (Day ranges such as `2–4` keep their en dash.)
2. **Titles:** `# Assignment - [Lesson Name]`, `# Activity - [Title]`, `# Review - [Concept Name]`, `# Git-X.N: Milestone Title`.
3. **The title block's italic line is a one-sentence plain definition** of what the thing is (e.g. "Commits save a snapshot of the repository and link them into a history."; a doc may start "A commit is yet another Git object, but this one captures…"). No lesson type label (see Lesson classifications).
4. **Explain like I'm five first**, technical detail after; minimal text; about three consolidated sections per lesson.
5. **Duration and Due never contradict.** `**Due:**` is almost always before the class where the next assignment starts: "Before the start of next class" for a one-day lesson, "Before the start of the next lesson's class" when there is a `**Duration:**`. Never "End of this block" next to a Duration.
6. **Back links name their destination, not the shared name.** A lesson's README, docs, and assignment are often all called the same thing ("Commits"), so write `← Back to [lesson](../README.md)` or `[Back to assignment](../ASSIGNMENT.md)`.
7. **At most three checks and exactly one stretch goal** (next section).
8. **Success criteria read `- [ ] **Item:** one sentence.`**
9. **The README teaches the concept; the ASSIGNMENT holds the logistics.** A lesson README covers only the behavior and functionality of the thing as it is taught in class (what a commit holds, how the chain works, the steps in order). Whose code students work in (a classmate's fork), milestones, the shared interface, grading, and submission belong in ASSIGNMENT.md and its milestones, never in the README or its Check for Understanding.
10. **Assignments and milestones say WHAT to build, not how.** State the behavior and the observable result (what files exist, what they contain, what HEAD holds, what counts as an error) plus a way to verify it. Do not require class names, method names, signatures, `static`, provided code templates, or step-by-step algorithms: the lesson README teaches how it works. (Later units will hand students interfaces to extend; until then, describe operations, not code.) **One exception:** the Git Project's shared `GitWrapper` class (`GitProject/Commits/milestones/Git-4-2.md`) is provided verbatim as a Java code block, and students must keep its class name and signatures, since it is the one standard way the whole class runs and grades every project.
11. **Assignments open with `**Lesson:** [Name](README.md)`** on its own line above `**Duration:**`/`**Due:**`, the same bold-label format, never an italic `*Lesson: …*` line and never a dropdown. A day that revisits an earlier concept adds `**Review:** [Concept Name](../../Topic/Lesson/review/file.md)` on the very next line, linking the review fragment; the fragment is never pasted into the page (see "review/ folder").
12. **Links are the standard blue everywhere** (the viewer styles every link the same: lesson, milestone, page-to-page, and nav). Never color a link with `<font>` or inline styles.
13. **Commits are purple in diagrams** (`#a371f7` outline): a commit and the parent it points to use the same color. Trees are orange, blobs green; in branch diagrams a commit circle may take its branch's color.
14. **Callouts are one short sentence.** A `> **Warning:**`, `> **Note:**`, or `> **Tip:**` is a single sentence of about 20 words at most, so it reads as one line on the page. It keeps only the headline: reasons, lists of cases, and what to do next go in the body text or a list beside it. At most one callout per section.
15. **No term before its frame of reference.** A word the lesson has not yet motivated (softmax, mask, blend, gradient, embedding, any role or stage name) never appears in an earlier overview, summary sentence, table, roadmap, or parenthetical list. Show the thing first (a picture or a tiny worked example with labelled values), say it in plain words, then attach the name. A grid or matrix is never described by its indices alone ("row $i$ holds…"): draw it with labelled rows, columns, and values, and point at one row. If an overview has to mention something taught later, describe what it does in plain words and leave the name for the section that teaches it. Sweep for this in every lesson you write or touch, especially in MiniGPT (teacher note, 2026-12-11).

## Check for Understanding and Stretch Goals

**Current standard (use for every new or edited lesson).** Every README (both topic indexes and individual lesson pages) must end with a Check for Understanding section placed just above the bottom navigation link, followed by a single Stretch Goal. Keep both short: **at most three checks and exactly one stretch goal**, in a condensed form.

```markdown
## <font color="#388bfd">☑️ Check for Understanding</font>

- [ ] Plain statement of the first thing the student can now do.
- [ ] ...
- [ ] ...

## <font color="#388bfd">🚀 Stretch Goals</font>

- [ ] One challenge just past the lesson.
```

- **Check for Understanding**: never more than three `- [ ]` items. Boil the lesson down to its essence: the three steps a student must be able to do. Each item is a plain imperative statement ("Create a branch and switch to it."). Never "Can you...?" questions and never an "I can ..." prefix. The header is always `☑️ Check for Understanding`; the old `Skill Building` header is retired and must never come back.
- **No difficulty tiers.** The old Introductory / Intermediate / Advanced `###` subheaders are retired. Lessons that still have them (most of the repo, as of 2026-10) should be cut down to three checks and one stretch goal whenever they are next edited.
- **Stretch Goals**: exactly one item, a single concrete challenge just past the lesson (e.g. "Create the most complex tree case you can think of and verify that it works on their code."). Not required, not tested.
- Both use plain `- [ ]` checkboxes like every other checklist in this repo (see the `- [ ]` / `- [x]` note under Content Conventions).
- A few recently authored lessons (e.g. `ComputerSetup/InitialInstall`, `GitUsage/RepositoriesAndCommits`) intentionally use a flat, untiered "I can ..." list instead. Leave those as they are unless asked.

## Topic README (parent folder)

Each topic's `README.md` must end with a numbered lessons table so students know the intended order:

```markdown
## Lessons

| # | Lesson | What you'll learn |
|---|---|---|
| 1 | [First](First/) | One-line description |
| 2 | [Second](Second/) | One-line description |
```

Numbers reflect the recommended consumption order. Update the table whenever subtopics are added or reordered.

## _ prefix convention

Folders whose names begin with `_` (e.g. `_admin/`, `_modules/`) are **ignored by the module importer** and excluded from all student-facing behaviors: do not add them to the root `README.md` TOC, do not add them to any `LESSONS.md`, do not apply lesson type labels or standard title formatting inside them. They exist for admin, documentation, or tooling only. Non-lesson admin content belongs under `_admin/` (e.g. authoring guides live at `_admin/_instructions/`); the only other top-level underscore folder is `_modules/`, kept at the top level so curated modules are easy to find and update.

## Curated modules and course planning

`_modules/<slug>.json` files are saved unit plans: an ordered selection of lessons (possibly spanning topics) with optional review fragments attached, plus unit number, base points, and scale factor. Format: `_admin/_configuration/module.schema.json`. Review fragments are stored as **references** (`{module, path, file}`), never inline content — the repo's markdown stays the single source of truth and the hub resolves content at import time. An assignment's `review` field holds one reference (legacy saves) **or a list of references** — several reviews can stack on a single day, each rendered as its own purple block in order; every consumer goes through `_review_refs` in `_admin/_hub/server.py` so both shapes work. In the Planner, attached reviews render as chips with a per-chip ✕; the three pickers are purely an "add another" tool and always reset after a pick. Attaching a review this way is legacy since 2026-10-21: new days link their review from the ASSIGNMENT.md header instead (see "review/ folder").

- **The hub has two themes.** Dark is the default; the **Light theme** button at the top right switches to the HW look (learn.hw.com tokens: white surfaces over a khaki wash, black Source Sans type, brand-red primary buttons that turn gold, secondary-blue info accents). It is `<html data-theme="light">`, remembered in localStorage (`hubTheme`) and forceable with `?theme=light|dark`; every rule lives in `_admin/_hub/static/app.css` under `html[data-theme="light"]`. New hub CSS must use the `--bg/--surface/--border/--accent/--text/--muted` variables, and any hard-coded dark fill needs a light override in that block.
- **The course hub** (`python3 _admin/_hub/server.py` → <http://127.0.0.1:5050>) is the one UI for everything: the **Module Planner** tab creates/edits `_modules/*.json` (with the same lesson file editor and Canvas-fidelity preview as the standalone planner), the **Year Schedule** tab drags modules/tests/finals onto real class dates (`_admin/_schedules/<teacher>.json`, one file per teacher), and the **Courses** tab talks to Canvas using the teacher's own token from the gitignored root `.env`.
- **Sync is an upsert, and the sync-status dot is its dry run.** `/api/schedules/<name>/sync-block` plans a block with `_plan_module_sync` in `_admin/_hub/server.py`: every expected Canvas item (from `_expected_block_items`) is matched to what the course already holds by a **stable identity** — the `lesson=<Module>/<Lesson>` its live-view link composes (`viewer_lesson_in`), falling back to the un-numbered title — never by the `unit.day:` title alone. Matched items are updated in place (name, points, due/unlock dates, module link, and the live-view description when its link drifted), missing items are created, module order is restored, and items the schedule no longer expects are **unpublished, never deleted**. POST `{..., "dry_run": true}` returns the plan without writing; the Sync dialog shows it under the course picker. The status dot next to each Sync button runs the same planner against the course that schedule last synced to (`syncCourseId_<schedule>` in localStorage): green ✓ = nothing to do, yellow ● = the tooltip lists what a sync would create/update/unpublish, ↑ = no module on Canvas yet. Reads through the normal Canvas caches (`assignments_sync_*`, `module_items_v2_*`) and re-checks after every save and (live) after every sync.
- **A sync can be limited to chosen days.** The Sync dialog lists a unit's class days with checkboxes (`/api/schedules/<name>/sync-items`, repo-only, keyed by the slot index every expected item now carries), with all / none / out-of-date links and a per-row "from here ↓" that selects a day and every day after it. With days ticked the request carries their slot indexes as `slots`, the button reads **Sync individual (N)**, and `_plan_module_sync` still matches every expected item (so module order can be restored) but only the chosen days land in create/update — the rest are reported under `skipped` with what a full sync would have done — and **nothing is retired**, so unticked days are left exactly as they are. The dry run re-plans for the selection and feeds the per-day glyphs in the dialog. The same days can be ticked directly on the board: every syncable row under an expanded unit has a checkbox (shift-click = that day and every day after), the unit's Sync button relabels to **Sync individual (N)**, and the dialog opens pre-selected; dialog changes paint back onto the board. No selection = the whole unit.
- **Points: base per row, multiplier at sync, graded assignments held.** Canvas points = base × `scale_factor`^unit, where unit is the block's unit number in the schedule being synced. The base is a row's own `base_points` (the Module Planner's **Points** column), else the module's `points_per_assignment`: always 10 for a new module and no longer editable in the Planner, but an existing module keeps the value it already saved, and that value is what each row's box shows in grey. A quiz row defaults to the quiz's own points, unscaled. Points are shown as `raw (after bonus)`, e.g. `120 (160)`: under each Planner box (using the module's `unit_number`) and on each day in the Sync dialog (using the schedule's unit). Sync never changes `points_possible` on an assignment Canvas reports as `graded_submissions_exist` (raw scores stay, so every percentage would shift): the change shows as *held* in the preview, and only applies when the Sync dialog's **Also change points on assignments that already have grades** box is ticked (`repoint_graded`; `_points_allowed` in `server.py`). The standalone `_coursePlannerUI` planner does not know `base_points` and drops it on save, like `duration_override`.
- **Half days:** the Planner's day-count dropdown includes **½ Day** — two consecutive ½-day assignments pair onto one class day, numbered with sub-indices `unit.day.0` (first) and `unit.day.1` on the board, in Canvas names, and in generated lesson plans. On disk they carry `"duration": 0.5` and `"sub": 0|1` (see module.schema.json); the Year Schedule gives both the same class date (the second rides as `co_day`), and an unpaired ½ day still consumes its whole slot. Sub-indices are recomputed by the planner's renumbering, never hand-maintained.
- **Planner lesson rows are drag-reorderable and may interleave topics.** Each row has a `⋮⋮` drag handle; the table order IS the module order, so lessons from different selected topics can be intermixed day by day (with placeholders anywhere). The saved `assignments` array order is authoritative: loading a module rebuilds rows in saved order, appends repo lessons missing from the save unchecked, and reports saved-but-deleted lessons as stale. Adding/removing a topic chip preserves the existing row order and only appends/removes that topic's lessons. Tabs also refresh their repo-derived lists every time they're re-shown (`onShow` in `shell.js`), so topics/lessons created in the Module Editor appear in the Planner and Year Schedule palettes without a page reload.
- **The Module Editor tab** edits the topic folders themselves — the content layer upstream of the Planner. Strict one-way flow: content → curated modules (references) → schedules (references); no tab writes upstream. Clicking a lesson opens everything in it (README, ASSIGNMENT, milestones, activities, reviews, demos, `assets/` uploads) in one workspace, with an impact banner showing which curated modules and schedules reference the lesson (`_scan_usage` in `server.py`). Structural ops (create/rename/delete/reorder lessons, new topics) regenerate every index file server-side (LESSONS.md, topic README table, root README bullets, the CLAUDE.md "Current topics" line, prev/next navs) and rewrite `_modules/*.json` references on rename; deleting a lesson or review file that a curated module still references is refused — detach it in the Planner first. Saving an activity file auto-regenerates its embedded `<details>` toggle in the README, or on whichever day page holds it (matched by the standalone-file link), so the two intentional duplicates can't drift; creating one inserts the toggle above Check for Understanding, deleting one removes it. The workspace's file tabs are grouped into labeled rows (Lesson / Milestones / Activities / Reviews / Demos / Materials), and the new-review / new-activity dialogs include a one-click "Copy for AI" prompt: the lesson's full text (README, day pages and other sibling pages, worksheet, assignment, reviews, activities, from `/api/editor/bundle`) with an intention prompt appended, ready to paste into a chat. Uploads land in the lesson's `assets/` (filenames kebab-cased, extension whitelist) and return a ready-to-paste link snippet; asset deletion is refused while any markdown in the topic still links to the file.
- Saving a module also regenerates `_admin/_lessonplans/<slug>.md`.
- The standalone planner (`python3 _admin/_coursePlannerUI/server.py` → <http://127.0.0.1:8901>) still works as a stdlib-only, credential-free fallback; its `mdrender.py` must stay in lockstep with the hub's `md_to_html`.
- Year schedules store module **references** (a `_modules` slug or topic folder name) — day counts and lessons re-resolve from the repo on every request, so content edits automatically re-date every teacher's schedule. A lesson that exists in a topic folder but is not a row in any curated module is on **no** calendar — see "Re-dating" below.
- **Each schedule names the git ref its Canvas course follows** (`"ref"` in `_admin/_schedules/<teacher>.json`, the **Branch** field in the Year Schedule tab, default `main`). Every Canvas item the hub creates for that schedule links to the live lesson view for that ref — see "Live lesson view" below.
- A schedule's `show_day0_syllabus` flag (toggled in the Year Schedule tab) reserves the first class date for a syllabus placeholder — it isn't a `sequence` block, adds no unit number, and has no Canvas sync button; `resolve_schedule` returns its date as `day0_date` and every real block's first day starts on the class meeting after it.
- `_admin/_lessonplans/*.md` are generated — regenerate with `verify.py --fix`, never hand-edit.

### Re-dating: adding or removing content that is already scheduled

The course is fluid by design: new days get inserted mid-unit after teachers have already synced that unit to Canvas. Three layers re-date, each on its own:

1. **Content → module.** Adding a lesson folder does not change any calendar until a curated module lists it. `_admin/_hub/curriculum.py` does that edit and shows the consequences:

   ```bash
   python3 _admin/_hub/curriculum.py where  GitProject/PeerCodeVerification          # which modules/schedules carry it, on what dates
   python3 _admin/_hub/curriculum.py insert git-project GitProject/PeerCodeVerification --after InitAndBlobs [--duration 1]
   python3 _admin/_hub/curriculum.py remove git-project GitProject/PeerCodeVerification
   python3 _admin/_hub/curriculum.py dates  theiss --block git-project               # every day of a block with its date
   ```

   `insert`/`remove` renumber the module's days like the Planner (½-days included), regenerate `_admin/_lessonplans/`, and print a before/after table of every teacher schedule that carries the module — the block itself grows or shrinks and every later block shifts by that many class meetings. They never write schedules or Canvas. (The Module Planner tab does the same edit by hand: add the lesson row, drag it into place, save.)
2. **Module → schedules.** Nothing to do: schedules hold references and re-resolve from the repo on every request (`resolve_schedule`). Commit and merge to the branch each schedule's `ref` follows.
3. **Schedules → Canvas.** In the Year Schedule tab every affected block's dot turns yellow; its tooltip and the Sync dialog's preview list exactly what will change. Click **Sync** — it updates the posted items in place (renumbered titles, new due dates, the new day created in the right position), so students keep their existing assignment links and submissions. Titles alone are not identity: an item is found again through the lesson its live-view link points at, so renumbering `2.5: Trees` to `2.6: Trees` is a rename, not a delete-and-recreate. Days removed from a schedule are unpublished on Canvas, not deleted — delete by hand once you have checked for submissions.

When adding a lesson to a topic that is on the calendar, finish with step 1 (`insert`) and tell the teacher which blocks to re-sync.

### Quizzes (private Exams repo, linked by `quiz_id`)

Quiz questions never enter this public repo. They live in the private sibling **Exams** repo, one folder per quiz at `Exams/<Class>/<Topic>/Quizzes/<slug>/` (Class = `repo_label` in course.json, so `Exams/Topics/GitProject/Quizzes/git-part2-init-and-blobs-quiz/`), encrypted at rest by `Exams/Tools/examcrypt/examcrypt.py` (key = the folder's initial commit, ledger in the git-ignored `Exams/.security.env`). Only three plaintext files are tracked there: `README.md`, `exam-content.tar.enc`, and **`quiz.meta.json`** — an opaque `quiz_id`, title, points, question count, paired lesson. Nothing sensitive.

- **The link is the `quiz_id`.** A curated module row `{"placeholder": true, "kind": "quiz", "quiz_id": "<id>", "title": …}` is all this repo stores. The hub reads `quiz.meta.json` files from the Exams checkout (`EXAMS_DIR`, default `../Exams`; `EXAMS_CLASS`, default the repo label) via `/api/quizzes` and offers them in the Module Planner's placeholder kind select as **Quiz**; `validate_module` and `verify.py` refuse a quiz row without an id and warn when the id is not in the checkout. `curriculum.py quizzes` lists them; `curriculum.py insert-quiz <module> <quiz_id> --after <Lesson>` places one from the command line.
- **Tests use the same link.** A test is a folder at `Exams/<Class>/tests/<slug>/` (so `Exams/Topics/tests/learning-widget-unit-test/`) with the same tracked `quiz.meta.json`: `quiz_id`, `"kind": "test"`, title, points, and optionally `minutes` and `covers` (one plain phrase students may see). `/api/quizzes` lists it with `is_test: true`, the Planner offers it only on test rows, and "push quiz questions" never applies to it. A test row with no id is still valid: it just reserves the day.
- **Sync** treats a quiz day like a test day with identity: an assignment whose description carries `Quiz ID: <id>`, matched on re-sync by that id (`quiz_id_in`), renamed and re-dated in place like everything else. Ticking **push quiz questions** in the Sync dialog instead creates a Canvas **New Quiz** from the quiz's unlocked `quiz.json` through the New Quizzes API (`_push_new_quiz`: essay and choice items, one attempt, results hidden); on API failure it falls back to the placeholder and reports why. Questions are only ever read from an **unlocked** folder on the teacher's machine.
- **Quiz versions — Sync always pushes the latest questions.** `Exams/Tools/qti/build_qti.py` is the one rebuild step, and it refreshes the folder's `quiz.meta.json` too (points, question count, `content_hash` = first 12 hex of sha256 over the canonical `quiz.json`). The hub computes the same fingerprint (`_quiz_content_hash` in `server.py` — keep it in lockstep with `content_hash` in `build_qti.py`) from the unlocked `quiz.json`, falling back to the meta's hash while the folder is locked, and stamps it as `Quiz version: <hash>` beside the Quiz ID on every New Quiz it pushes (`_with_quiz_version`). On re-sync a pushed quiz (`is_quiz_lti_assignment`) whose stamp differs, or has none because it was pushed before versioning, shows *quiz questions → version …* on the status dot and in the Sync preview, and **Sync** replaces its items in place (`_refresh_new_quiz_items`: list, delete, re-create in order, re-stamp) — refused, with the dot left yellow, while the folder is locked or once any student has submitted. Ticking **push quiz questions** on a re-sync upgrades a day that only has a placeholder assignment: the New Quiz is created and linked in its place and the placeholder (submission type `none`, nothing a student could have handed in) is deleted. Changed a quiz? Rebuild → `lock` → commit the archive **and** `quiz.meta.json` → Sync.
- **New quiz:** in Exams, create `<Class>/<Topic>/Quizzes/<slug>/` with a non-sensitive `README.md`, a `quiz.meta.json` (`quiz_id` = first 16 hex of sha256 of the folder path, or any unique hex), and a `quiz.json` (source of truth; `python3 Tools/qti/build_qti.py <folder>/quiz.json` also builds a QTI package for manual import). Then `examcrypt.py shell <folder>`, `examcrypt.py lock <folder>`, commit. The quiz appears in the Planner as soon as the meta file exists. **Canvas imports a QTI package in reverse** (last question first, every time so far), so `build_qti.py` lists the items last-to-first inside the package by default and the imported quiz reads in `quiz.json` order; `"canvas_reverses_order": false` turns that off. Always open the imported quiz and confirm Part 1 is at the top before publishing. The hub's New Quizzes API push sets an explicit position per item and is a separate path.
- **Quiz export (a teacher's own student responses).** The tool lives in the private Exams repo at `../Exams/Tools/quiz-export/export_quiz.py` (never in this public repo) and is run from a Topics checkout like other Exams tooling, with the teacher's own `HUB_TOKEN` against the teacher's own course. It writes a quiz's per-student responses to one wide table (one row per student, one column per question) for grading and honesty review; output lands in a gitignored `exports/` folder because student responses are personal data. **Classic quizzes** export end to end via Canvas's documented Student Analysis report (`POST /courses/:id/quizzes/:quiz_id/reports`). **New Quizzes** do not return answer text through a Canvas token, and the tool does **not** replay the instructor LTI launch to mint the quiz tool's bearer — that mint is blocked locally as credential exploration. For an existing New Quiz, read attempts in the Moderate page or SpeedGrader; to automate going forward, import quizzes as Classic (the QTI package we build is Classic-flavored, so only the import choice changes).

### Live lesson view (`view.html`)

**Canvas never holds rendered lesson content.** The hub used to bake each day's README, reviews, and ASSIGNMENT.md into the Canvas assignment description as HTML, which went stale the moment the repo changed. Now every assignment/page the hub creates is a short stub, just a borderless full-width frame (no button or header above it; the frame's own bar has "Open full page"), pointing at `view.html`, a single self-contained page at the repo root served by GitHub Pages:

```
https://harvard-westlake.github.io/Topics/view.html?ref=<git ref>&lesson=<Module>/<Lesson>[&review=<Module>/<Lesson>/review/<file>.md ...][&hw=0]
https://harvard-westlake.github.io/Topics/view.html?ref=<git ref>&path=<Module>/<Lesson>/README.md
```

The page fetches the markdown from `raw.githubusercontent.com` for that ref and renders it in the browser (marked, inlined — no build step, no server, no CDN except MathJax, loaded only when a page contains math). `lesson=` composes a class day: each `review=` fragment first as a purple block labeled **Review (Before New Content)**, then ASSIGNMENT.md when there is one (unless `hw=0`), or the README when there is not. The lesson is **not** embedded on a homework day: the assignment's `**Lesson:** [Name](README.md)` line links to it, and that link opens the lesson in the viewer on the same ref. All links in the viewer (lesson, milestone, nav, and bar links) are the standard blue (`#0969da` light, `#4493f8` dark). `path=` shows one file; relative links to `.md` files and folders stay inside the viewer on the same ref, images load from raw GitHub, other files link to github.com. The repo is derived from the Pages host, so the file works unmodified in a fork.

- **Content edits reach Canvas the moment they're pushed** — no re-sync is needed for prose changes. Re-sync when titles, points, dates, or the set of days change (the sync-status dot tracks those); Sync updates posted items in place, so re-syncing is always safe.
- **Per-teacher branches:** a schedule's `ref` is the branch or tag its students see. Two teachers can run different branches of this one repo; a teacher takes main's changes by merging main into their branch (or by moving a tag). Only the ref named in the URL is ever shown — `main` is never silently substituted.
- **Branch overrides (one unit or one day on another branch):** the Sync dialog's **Branch** picker points the whole unit (no days ticked) or only the ticked days at another branch, for this teacher's schedule only. Stored as a sequence block's `"branch"` and the schedule's `"lesson_refs": {"Module/Lesson": "<branch>"}` (keyed by lesson so renumbering can't break it); most specific wins: day → unit → schedule `ref`. `resolve_schedule` stamps each slot's effective `ref`, which `_expected_block_items` uses for its live-view link, so the status dot, Sync, and the board's student-view links agree, and the board tags overridden days. `/api/branches` reports which branches GitHub has: a branch that was never pushed (or whose newest commits weren't) shows students nothing new, and the picker says so.
- **Building URLs:** always go through `viewer_url` / `live_description` in `_admin/_hub/server.py`; never hand-assemble a viewer link. `_admin/_configuration/course.json`'s `pages_url` is the Pages root (`PAGES_URL` in `mdrender.py`).
- **Previewing the working tree:** the hub serves `/view.html` and `/raw/<path>` (markdown + images only, never dotfiles), and the Module Planner / Module Editor **Student View** button opens `view.html?src=/raw/&…` — the real page, reading saved files from this machine before they're pushed. `src` is honored only when same-origin, so nobody can render foreign HTML on the Pages domain; the viewer also strips scripts and event handlers from whatever it renders. Canvas Preview (server-side python-markdown) remains for editing a single file; the standalone `_admin/_coursePlannerUI` planner still previews the old baked form and is not used for sync.
- **Sync-status** parses the ref out of each assignment's live-view link (`viewer_ref_in`) and reports drift against the schedule's `ref`; a description with no viewer link (a pre-live-view snapshot) is reported the same way.
- **In-class-only days (no lesson).** A lesson folder whose README starts with `<!-- no-lesson … -->` (e.g. `GitProject/CodingStandards`) is a day that is only an in-class assignment. The README stays a short stub so the repo structure and `verify.py` hold, but the live view never shows it: it shows ASSIGNMENT.md alone, even for a `no_assignment` (no homework) day, which normally hides the assignment. Mark the module row `no_assignment` so Canvas gets a page with no points or due date, and write the assignment's Due as "End of class (in-class work, nothing to submit)".
- **The viewer follows the branch too.** Pages only publishes main's `view.html`, so for any `ref` other than main a small script at the top of `<head>` fetches that branch's own `view.html` from raw GitHub and swaps it in (`document.write`), so a branch previews viewer changes as well as content. Skipped for `ref=main`, for `?src=` (the hub's local preview), and as the fallback `?viewer=self` when the branch has no `view.html`. This handoff itself had to reach main once (2026-10-12).
- `view.html` follows the `demos/` rules (one self-contained file, keyboard-usable, light and dark themes) and is never listed in `LESSONS.md`, the root `README.md`, or module JSONs. It is served from `main` — a branch that changes the viewer itself only takes effect once merged.

### Placeholder ("Additional Day") entries

The Module Planner's lesson table has a hover-revealed insert control above/below every row (`Planner.insertPlaceholder` in `planner.js`) for dropping in an "Additional Day" stub — a day slot with no real lesson yet, to be filled in later. On disk it's an ordinary `assignments` entry with `"placeholder": true` and empty `path`/`_module`:

```json
{ "day": 4, "duration": 1, "title": "Additional Day", "path": "", "_module": "", "placeholder": true }
```

A placeholder may also carry an optional `"kind"` flag (a select on the placeholder row in the Module Planner) controlling what Canvas sync does with it:

- **no `kind`** — plain Additional Day: to be filled with a real lesson later; sync creates nothing.
- **`"kind": "page"`** — in-class day with no homework: sync creates an unpublished Canvas **Page** (titled `unit.day: Title`, linked into the module, containing any attached review plus an "In-class day — no assignment due" note) instead of an assignment. Both sync paths handle it via `create_canvas_page` in `_admin/_hub/server.py`.
- **`"kind": "test"`** — a test day. On its own it only reserves the `unit.day` number and sync creates nothing. Tied to a test in the private Exams repo by a `"quiz_id"` (the Planner's test row has a picker, or `curriculum.py insert-quiz`), sync creates an assignment named `unit.day: Title` carrying `Test ID: <id>`, with the test's points (unscaled), that day's date, and what it covers; never its questions. See "Tests" under Quizzes.
- **`"kind": "quiz"`** — an in-class quiz whose content lives **encrypted in the private Exams repo**; the row also carries `"quiz_id"` (see "Quizzes" below). Sync creates an assignment named `unit.day: Title` carrying `Quiz ID: <id>` in its description (points from the quiz's meta, due that class day), or the real Canvas New Quiz when the teacher ticks "push quiz questions" and the quiz folder is unlocked locally.

- Lesson-existence checks (`verify.py`'s `check_modules`, the hub's and standalone planner's `validate_module`) skip a placeholder's `path`/`_module`, but still validate its `review` reference if it has one.
- `generate_lessonplan` renders its Source cell as *placeholder — not yet filled in* instead of a broken link.
- Year Schedule resolution (`expand_module_block`) needs no special case — it already builds a slot from whatever `title`/`day`/`duration` an assignment carries.
- Canvas assignment creation must skip placeholders rather than create an empty assignment for them — both `api_create_module` (guards on `a.get("placeholder")`) and the Year Schedule's `api_schedule_sync_block` (guards on the slot's lesson having an empty `path`/`_module`, since that loop's slots don't carry the flag itself).
- The standalone planner's UI doesn't render placeholders at all; its save handler merges any forward from the prior save so they aren't silently dropped, but editing them (renaming, reordering, deleting) currently only works from the hub's Module Planner.
- Inserting or removing a placeholder renumbers every `day` in that module sequentially from array order — an explicit, opt-in action, not something that happens on a plain load/save.

## Verification

After ANY content, structure, or module change, run:

```bash
python3 _admin/_verification/verify.py        # exit 1 on errors
python3 _admin/_verification/verify.py --fix  # also regenerate _admin/_lessonplans/
```

It checks every relative link in every `.md`, topic/lesson structure (LESSONS.md ↔ folders, Check for Understanding sections, ASSIGNMENT.md links), root README coverage, and `_modules/*.json` referential integrity (lessons, review files, title drift, lesson-plan sync). CI runs it on every push via `.github/workflows/verify.yml` — do not leave the repo in a state where it fails.

## Module and day-lesson structure

Each top-level subfolder (e.g. `Terminal/`, `ComputerSetup/`) is a **module**. Each interior subfolder is a **day lesson** — one or more class periods of content. A lesson folder always contains a `README.md` and optionally an `ASSIGNMENT.md`.

Lesson folders may also contain sibling `.md` files instead of further nested subfolders when content naturally splits by variant (e.g. `InitialInstall/Mac.md` and `InitialInstall/PC.md`). In this pattern, the lesson's `README.md` links to those files rather than to sub-subfolders.

**When adding a new day lesson to a module** (e.g. "add a PipeAndGREP day to Terminal"):

1. Create `Terminal/PipeAndGREP/` with a `README.md`
2. Add a row to `Terminal/LESSONS.md`
3. Add a row to the `## Lessons` table in `Terminal/README.md`
4. Add a subtopic bullet to the `Terminal` entry in the root `README.md`

## LESSONS.md

Every module folder contains a `LESSONS.md` listing day lessons in delivery order. It is used by the module importer to build the course schedule.

Format:

```markdown
# [Module Name] — Lesson Plan

| Day | Lesson | Path |
|---|---|---|
| 1 | Lesson Name | [FolderName/](FolderName/) |
```

Column definitions:

- **Day** — lesson number in delivery order; use `1-2` for multi-day lessons
- **Lesson** — human-readable name matching the lesson folder's `README.md` title
- **Path** — relative link to the lesson subfolder

## Lesson classifications

**Retired for lesson pages (2026-10).** Lesson README title blocks no longer carry a type label: remove it whenever a lesson is edited, and the live view hides any that remain. A day that has review fragments attached gets the label **Review (Before New Content)** on each review block instead, and the live view shows those reviews before the lesson and assignment. The labels below still group topics in the root README's Table of Contents.

There are four labels that map to three colors:

| Label | Color | Hex | Meaning |
| --- | --- | --- | --- |
| Environment Configuration | Green | `#3fb950` | Setup guides — gets machines and tools ready |
| Learning | Purple | `#a371f7` | Introduces new concepts |
| Reinforce | Purple | `#a371f7` | Builds on concepts through practice (same color as Learning) |
| Review | Yellow | `#e3b341` | Revisits and consolidates prior material |

The root README `## Table of Contents` section groups topics by type using a colored `■ Type Name` label on its own line before each group. A `## Lesson Types` legend table appears above the TOC explaining the three colors.

## Color scheme

Apply these colors to non-body, non-H1 text using `<font color="">` tags:

| Element | Color | Usage |
| --- | --- | --- |
| `##` section headers | `#388bfd` | `## <font color="#388bfd">Title</font>` |
| `###` sub-headers | `#79c0ff` | `### <font color="#79c0ff">Title</font>` |
| Italic subtitles | `#8b949e` | `*<font color="#8b949e">subtitle</font>*` |
| Highlighted path in tree diagrams | `#f0883e` | `<strong><font color="#f0883e">item</font></strong>` inside `<pre>` |

When adding new pages, apply the same pattern. To regenerate across all files run the Python script used to create this scheme (regex-based, idempotent — safe to re-run).

## Title format

Every README must open with a centered title block, followed by a rule, then body content:

```markdown
<div align="center">

# Page Title
*One plain sentence saying what this is.*

</div>

---

Body content starts here...
```

## Table of Contents (in-page navigation)

When a README, a variant file (e.g. `Mac.md`/`PC.md`), or an `ASSIGNMENT.md` is long enough to need in-page navigation, add a numbered Table of Contents right after the intro paragraph (or right after the title block for `ASSIGNMENT.md`):

```markdown
## <font color="#388bfd">Table of Contents</font>

1. [Descriptive link text that stands alone](#anchor-slug)
2. [Another descriptive link](#anchor-slug)
```

Rules:

- **Numbered, not bulleted or bold-linked** — the numbering matches the order sections appear in the page.
- **The link text alone must say what the section covers.** Do not add a second line of prose under the link — fold that sentence into the link text itself, e.g. `1. [Install Homebrew, the macOS package manager](#4-homebrew)`, not `**[Homebrew](#4-homebrew)**` followed by a description line on the next line.
- Anchors are GitHub's auto-generated heading slugs: lowercase, spaces become hyphens, punctuation is stripped.

## ASSIGNMENT.md files

Any lesson subfolder may contain an optional `ASSIGNMENT.md` with the class instructions for that session. These will eventually be linked from Canvas assignments on the course hub, which will point directly to these files.

When an `ASSIGNMENT.md` exists in the same folder as a `README.md`, the README must link to it at the very bottom, placed **above** the bottom navigation line:

```markdown
[Assignment](ASSIGNMENT.md)

← [Prev](../Prev/) | Next: [Next](../Next/)
```

Never add a placeholder link if no `ASSIGNMENT.md` exists — only include it when the file is actually present in that folder.

### review/ folder

Every lesson folder may contain a `review/` subfolder. Inside it, any number of `.md` files can exist — one per concept being reviewed. These files are **composable review components**, reusable by any class day in any module, not just the one they live in. **Standard since 2026-10-21: a day uses a review by linking it**, with a `**Review:** [Concept Name](../../Topic/Lesson/review/file.md)` line directly under `**Lesson:**` in its ASSIGNMENT.md, so students (and the live view) get a link to the fragment instead of a copy pasted into the page. The Module Planner's `review` references in `_modules/*.json`, which the live view renders as inline purple blocks, are the legacy mechanism: they still work for days that already use them, but new days link instead.

```
LessonFolder/
  README.md
  ASSIGNMENT.md        (optional)
  review/
    concept-name.md    (one file per reviewable concept)
    another-concept.md
```

**review file format:**

```markdown
# Review - [Concept Name]

*Originally covered in [Lesson](../README.md)*

---

[Terse reference — a table or bullet list of commands/syntax only. No explanations. Jog memory, do not re-teach.]

---

## Tasks

1. [Concrete action the student performs]
2. [Next action — builds on the prior one]
```

Rules for review files:

- **Task-based, not checkbox-based.** Reviews are exercises the student performs, not self-assessments. Use a numbered `## Tasks` list, not "I can…" checkboxes (those belong in Check for Understanding sections).
- **Terse reference only.** The top section must fit in a table or a few bullet points. If you find yourself writing a sentence of explanation, stop — that belongs in the lesson README.
- **Self-contained.** Must make sense when inserted into any other assignment with no surrounding context.
- **Cumulative scope.** Each review file covers content up to and including the current lesson, plus any earlier lessons in the same module.
- **Progressive complexity within a set.** When creating multiple review files for one lesson, each should be harder than the last — Day 1 tests isolated commands, Day 2 chains them, Day 3 requires multi-step reasoning.
- **Name files descriptively in kebab-case, after what the review covers** — not after its position in a sequence. e.g. `absolute-vs-relative-paths.md`, `branch-and-merge-basics.md`. Only append a number (`-1`, `-2`, ...) when two or more files in the same set cover the identical topic and must be distinguished.
- **Source link is required.** Points back to the lesson where the content was originally taught.
- **No navigation links at the bottom.** These are fragments, not standalone pages.

### ASSIGNMENT.md format

Every assignment file follows this structure:

```markdown
# Assignment - [Lesson Name]

**Lesson:** [Lesson Name](README.md)  
**Review:** [Concept Name](../../Topic/Lesson/review/concept-name.md)  
**Due:** [due date or relative deadline]

---

## Success Criteria

Confirm each of the following before submitting:

- [ ] **Item:** one-sentence description of what "done" looks like.
- [ ] **Item:** ...

---

## Submission

Submit **[text / screenshot / both]** on Canvas.

### Text response

Copy the stencil below, fill in each line, and paste it into the Canvas text box:

\`\`\`
Field label:   value
Field label:   value
\`\`\`

### Screenshot

[Description of what the screenshot must show and what it must NOT show]
```

When converting old-format assignments (pasted from Notion or elsewhere), always:

1. Rewrite success criteria as explicit checkboxes with a one-sentence pass/fail description
2. Add a Submission section with a copy-paste stencil for any text fields
3. Specify exactly what the screenshot must show (and what disqualifies it)
4. Clarify any ambiguous criteria with a `> [!NOTE]` callout

The `**Lesson:** [Lesson Name](README.md)` line is required on every ASSIGNMENT.md, as the first line of the metadata block right under the title, formatted exactly like `**Duration:**` and `**Due:**` (bold label, colon, then the lesson name as the link; two trailing spaces end each line so they stack). It's how a student opens the day's lesson from inside Canvas. When the hub pushes this assignment to Canvas, the Canvas description is only a link to (and frame of) the live lesson view, which shows the reviews, then this file (the lesson is reached through that link, not embedded) (see "Live lesson view" and `live_description` in `_admin/_hub/server.py`) — that's pipeline behavior, not something to hand-author. Milestone files (`milestones/Git-X-N.md`) don't need their own lesson link — they already link to their parent ASSIGNMENT.md, which links to the lesson.

The `**Review:**` line is optional and sits directly under `**Lesson:**`, in the same bold-label format: it appears only on a day that revisits an earlier concept, and links the review fragment (in the `review/` folder of the lesson that taught it, often in another topic). **Since 2026-10-21 this link is how a review reaches a class day**: students and the live view get a link to the fragment, never a copy of it pasted into the page.

### Mini-Site Project callout (purple)

A unit can carry one product that students keep building across several days (in Web Programming, the **Mini-Site Project**: Intro to AI Coding through The Network Stack). Each of those days' ASSIGNMENT.md ends its task portion with one purple callout, and its Success Criteria end with one purple item:

```markdown
> <font color="#a371f7">**Mini-Site Project:**</font> One short sentence saying what to do on your own site today.

- [ ] <font color="#a371f7">**Mini-Site Project:**</font> you worked on your app with today's context and pushed the latest to GitHub and Firebase.
```

- The label text and the purple `#a371f7` are fixed. The live view finds the label and draws the callout with a purple bar and background (`.mini-site` in `view.html`) instead of the gold used for Warning, Note, and Tip.
- The callout sits directly above the `---` before `## Success Criteria`, and the item is the last criterion. It follows rule 14 (one short sentence) and does not count toward that rule's one callout per section.
- The success item is the same sentence on every day. Only the callout changes.

## WORKSHEET.md files (printable practice)

A lesson folder may hold a `WORKSHEET.md`: a printable sheet that asks every concept of the lesson twice, once while the student reads and once afterwards. Every MiniGPT chapter has one (since 2026-12-11); `MiniGPT/TrainableBigram/WORKSHEET.md` is the reference. **Chapter 3 is the exception (teacher decision, 2026-12-12):** its worksheet is a PDF the teacher supplied, `MiniGPT/FixedAttention/assets/chapter-3-worksheet.pdf`, linked from its pages in place of a `WORKSHEET.md`, so that lesson's top level holds only `README.md`, the day pages, and `ASSIGNMENT.md`.

**Design standard, worksheets only (teacher decision, 2026-12-12): a worksheet always matches the formatting of the ACSCurriculum worksheets.** The markup, the look on screen, and the printed page all come from the sibling repo, and nothing else in this repo does: lesson pages, assignments, activities, and reviews keep the conventions in the rest of this file (title blocks, `<font>` colors, blue links). Read these before writing or changing a worksheet, and follow them when they change:

- `../ACSCurriculum/context/about-curriculum/About-Worksheets.md`: what a worksheet is and its clarity rules.
- `../ACSCurriculum/context/skills/Write-Worksheet-And-Solutions/SKILL.md`: the components, the card for each kind of task, and the Markdown rules.
- `../ACSCurriculum/styles/markdown.css`: the worksheet stylesheet. `view.html` carries a port of its worksheet rules (see "How it is drawn" below).

**Skeleton.** A worksheet is HTML components with Markdown between them:

```markdown
<div class="worksheet-runheader">
  <span>Harvard-Westlake | Honors Topics</span>
  <span>MiniGPT - Chapter 3</span>
</div>

<div class="worksheet-pathbar">
  <span class="worksheet-pathbar__crumbs">
    topics<span class="worksheet-pathbar__sep">/</span>minigpt<span class="worksheet-pathbar__sep">/</span><span class="worksheet-pathbar__leaf">3-fixed-attention</span>
  </span>
  <span>WORKSHEET.md</span>
</div>

# 3 - The Hand-Built Spotlight

<header class="worksheet-header">
  <div class="worksheet-header__field"><span class="worksheet-header__label">Name</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Date</span><span class="worksheet-header__line"></span></div>
  <div class="worksheet-header__field"><span class="worksheet-header__label">Block</span><span class="worksheet-header__line"></span></div>
</header>

## Part 1: As You Read

<div class="callout">
  <span class="callout__label">Task</span>
  <p class="callout__text">Part 1 follows the lesson. Stop at each <strong>Worksheet</strong> line in the <a href="README.md">lesson</a> and answer those questions with the page open.</p>
</div>

<div class="exercise-starter-code">
<div class="exercise-starter-code__head"><span>Reference (3.1 to 3.16)</span></div>

<div class="exercise-body-text">

The lesson's table of cards, and any constant a student needs by hand.

</div>

</div>

### Stage 1: every card counts the same (Day 1)

<div class="worksheet-grid">

<section class="exercise exercise--response">
<div class="exercise__head"><span class="exercise__id">3.5</span><span class="exercise__hint">ground rule</span></div>

<div class="exercise-body-text">

In Stage 1, does anything about a card change the share it gets?

</div>

<div class="response-box"></div>
</section>

</div>

## Part 2: On Your Own

(the Name / Date / Block strip again, a Task callout, a Reference panel, then one grid of cards)

<footer class="worksheet-footer">
  3 Worksheet - The Hand-Built Spotlight
</footer>
```

**What comes from ACSCurriculum (do not invent alternatives):**

- **The components:** run header, path bar, `# N - Lesson Title`, the Name / Date / Block strip, `##` sections, the `Task` callout, `worksheet-grid` holding `exercise` cards, the card head (`exercise__id` and a lowercase action-word `exercise__hint`), `exercise-body-text` and `exercise-body-code`, the answer areas below, the `exercise-starter-code` panel for material several questions share, and the footer.
- **The answer area fits the task.** A blank inside a sentence is a run of underscores. A worked calculation is a fill-in table: a Markdown table with empty cells inside `exercise-body-text`. A one-line answer is a one-row scaffold (`<div class="response-box response-box--scaffold"><span>answer:</span></div>`). A sentence or more ends the card in `<div class="response-box"></div>` (ACS's four ruled lines, never a custom height). When a question has parts a student could name, prefer one labelled scaffold row per part over one ruled box. What code prints goes in `<pre class="output-box"><code></code></pre>`. Multiple choice is `exercise exercise--choice` with `<ol class="choices">`.
- **Card width.** `exercise--response` and `exercise--wide` cards span the sheet. A plain `exercise` is half width and must sit beside another half-width card (ACS: "pair half-width cards"), so use it only for two short neighbours: no code, no table wider than three columns, and at most one answer area of a sentence or two. A half-width card may end in a `response-box`; an explanation of three lines or more gets the full-width `exercise--response`.
- **Markdown inside the components.** A blank line follows every opening `<div class="exercise-body-…">` and precedes its `</div>`, or the Markdown inside is not rendered. Backticks do not work inside a one-line HTML element (`<span>`, `<p class="callout__text">`): write `<code>`, `<strong>`, and `<a href>` there. A code line holds at most 78 characters in a full-width card and 36 in a half-width one. A card never splits across pages, so one over-tall card costs most of a page.
- **No page-specific styling.** A worksheet never carries `<style>`, inline styles, `<font>`, or a class the stylesheet does not define.

**What a Topics worksheet adds (content, not formatting):**

- **Two parts, every concept in both.** `## Part 1: As You Read` is formative: it follows the lesson section by section (one `###` group per section, each followed by its own grid), is answered with the page open, and uses the lesson's own running example. `## Part 2: On Your Own` is summative: the same concepts once more, on a fresh example with different numbers, answered with the lesson closed, with no hints and no `###` groups. Part 2 is handed in on its own, so it repeats the Name / Date / Block strip and prints starting on a new page.
- **The card id is the question number, `chapter.question`**, counted straight through both parts (`3.1` … `3.24`). The chapter number is the lesson's place in its topic's `LESSONS.md` (FixedAttention is the third MiniGPT lesson, so `3.N`). It replaces ACS's `EX 01`, because lesson pages point at questions by number.
- **Ground-rule questions.** Each Part 1 group opens with a card whose hint is `ground rule`: a question about a scope or setup decision made before that point (what is given and what is computed, what is fixed and what changes, whether any logic is being applied yet). Part 2 opens with a `ground rule` card holding a short true/false table on the same decisions.
- **The lesson points at the worksheet.** Right after the section that teaches a concept, the lesson has one line: `**Worksheet:** to see if you understand this, do [questions 3.5 to 3.10](WORKSHEET.md).` Write ranges with "to", not a dash. This line replaces in-lesson "Check yourself" question sets: the questions live in Part 1 and the lesson keeps only the pointer.
- **Answers.** Part 1 answers stay public for self-checking, in a `## Worksheet Answers - Part 1` section at the end of the lesson page (or of each day page), grouped under the same group names, one numbered line per question (`1. **3.5:** …`). Part 2 answers never enter this repo: it is the part a teacher collects. (ACS keeps a `worksheet-solutions.md` beside each sheet; a public repo cannot.)
- **Every number is machine-checked** before it ships, like the lesson's own numbers, and any constant a student needs by hand (values of $e^x$, a square root) is printed in the part's Reference panel so no calculator is required.
- **Length follows the chapter.** ACS holds a class day's sheet to four pages; a MiniGPT chapter runs about a week, so its sheet is longer. ACS's item mix for the AP exam (multiple-choice and free-response quotas, Practice and Review sections) belongs to that course and is not copied.

**How it is drawn.**

- **The live view** recognizes a worksheet by its markup (`.worksheet-header` or `.worksheet-grid`) and draws it with the ACS design: `renderMarkdown` in `view.html` adds the class `ws`, and every rule lives in the `.md.ws` block of its stylesheet, a port of the worksheet rules in `../ACSCurriculum/styles/markdown.css`. Keep the two in step: change a value there only when it changes in ACSCurriculum, and mark anything Topics adds with a "Topics addition" comment (today: ruled lines drawn as solid layers so every line prints, tall empty table cells, Part 2 on a new page, a hairline between the parts of one card, a half-width card's answer area growing to its row's height). The sheet is white paper in both themes, links are the ACS red, and Geist and JetBrains Mono load from Google Fonts only when a worksheet is shown.
- **Printing.** Open the worksheet in the live view and use the **Print** button in its top bar: letter paper, ACS margins, "Page N of M" at the foot, cards kept whole, Part 2 on a new sheet.
- **On github.com** the classes are stripped, so a worksheet reads as plain headings, prompts, and tables with no boxes. That is the fallback, never the way to print one. The hub's Canvas Preview shows the same unstyled fallback: use its **Student View** button, which opens the live view.

**Not added to `LESSONS.md`, the root `README.md`, or module JSONs.** A worksheet is lesson support material. No Check for Understanding, no bottom nav. A topic README may list its worksheets in a table (see `MiniGPT/README.md`).

## Content conventions

- All lessons are GitHub-rendered Markdown — write for GitHub's renderer, not a local previewer.
- Use bold-label blockquotes for key asides: `> **Note:** text`, `> **Tip:** text`, `> **Warning:** text`. Do not use the `> [!NOTE]` GitHub alert syntax — it does not render correctly in this repo's context.
- Use fenced code blocks with `bash` syntax highlighting for all terminal commands.
- **GitHub from the terminal goes through the GitHub CLI (`gh`)**, installed in Initial Install (`brew install gh` on Mac, `apt install gh` in WSL, then `gh auth login` over SSH). Creating a repository from a local folder is `gh repo create <name> --source=. --public --push` — never teach a hand-written `git remote add origin` + `git push -u origin main` as the way to publish (lessons may show it only as "what gh did for you"). Cloning is `gh repo clone owner/repo`; forking is `gh repo fork owner/repo --clone`, which also adds the `upstream` remote. The GitHub website and GitKraken remain the visual alternatives, shown after the terminal path.
- Each subtopic README ends with `← prev — Next: next` navigation links using relative paths.
- No emojis in body text, with two fixed exceptions that are structural markers, not decoration: the `☑️`/`🚀` prefixes on the Check for Understanding / Stretch Goals headers (see above). No frontmatter. No HTML unless Markdown genuinely can't express it.
- Audience: high school students new to CS. Be precise, not condescending.
- Keep writing `- [ ]` / `- [x]` for every checkbox (Check for Understanding, Stretch Goals, Success Criteria) — GitHub renders these as real checkboxes natively, and the hub/planner renderer rewrites the same markers into actual `<input type="checkbox" disabled>` elements before conversion, so they also render as checkboxes in the Canvas-fidelity preview and on Canvas itself (see `_TASKLIST_RE` in `_admin/_hub/server.py` and `_admin/_coursePlannerUI/mdrender.py`). Never hand-write `<input>` checkboxes in content — the renderer already does it.

## Starter-code conventions

Applies to every file under a lesson's `starter/` folder, in any language — students read this code as teaching material, so every name carries meaning:

- **No single-letter identifiers.** Never `i`/`j`/`k`/`d`/`t`/`p` — name every loop index and local for the thing it enumerates or holds: `queryPosition`, `keyPosition`, `slot`, `slotsPerCard`, `currentToken`, `nextToken`, `position`, `mergeNumber`, `flashcardStart`, `entry`. Meaning-free math locals in provided helpers still get full words (`sum`, `max`, `total`).
- **Parameters say what they hold, not just their shape.** `double[][] statCards`, never `double[][] sequence`; `queryCard, keyCard`, never `left, right`; `attentionWeights`, never `weights`. If a student would ask "a sequence of *what*?", the name is wrong.
- **Use the lesson's own vocabulary in names** (query/key/value, stat card, slot, flashcard, logit) so the code and the prose teach the same words. Validator error messages speak the same language.
- **Every TODO comment opens with a motivator**: a plain-language "The question: …" / "The answer: …" pair (no jargon), then a `Dimensions:` block naming each input and output, the per-element rule, and a worked example using the lesson's exact machine-verified numbers.
- **When one artifact is built several ways across a lesson** (e.g. the attention matrix's three fillings), tag each TODO with its place in that progression and mark shared machinery as shared — the segmentation in code must mirror the lesson page.

## Multi-day assignments

When an assignment spans more than one class period, add a `**Duration:**` field between `**Lesson:**` and `**Due:**`:

```markdown
# Assignment - [Lesson Name]

**Lesson:** [Lesson Name](README.md)  
**Duration:** 3 class periods  
**Due:** Before the start of the next lesson's class
```

In `LESSONS.md`, show the day range in the Day column using an en dash:

```markdown
| Day | Lesson | Path |
|---|---|---|
| 2–4 | Lesson Name | [FolderName/](FolderName/) |
```

Single-day lessons omit the `**Duration:**` field entirely and use a single number in the Day column.

### Day pages (a long multi-day lesson split by class period)

When a multi-day lesson's README is too long to read in one sitting, split the teaching by class period into sibling files `Day1.md`, `Day2.md`, … beside the README (the same sibling-file pattern as `Mac.md` / `PC.md`). `MiniGPT/FixedAttention` is the reference.

- **The README stays the lesson's front page.** It keeps the title block, the one running example and any picture every day depends on, a `**Jump to:** [Day 1](Day1.md) | [Day 2](Day2.md)` line near the top, a table with one row per day (page link, what happens, homework), the chapter-level sections (starter code, misconceptions, extensions), Check for Understanding, the Stretch Goal, the assignment link, and the lesson nav. Every index (`LESSONS.md`, module JSONs, the root README) still points at the folder, so nothing else changes.
- **Each day page teaches one class period.** Title `# [Lesson Name] - Day N of M` in the standard centered block with a one-sentence italic line, then that day's vocabulary, teaching sections, activity toggles, and homework line. It has no Check for Understanding and no assignment link.
- **Day page nav** is the last line: `← Back to [chapter overview](README.md) | Next: [Day 2](Day2.md)` on the first day, `← [Day 1](Day1.md) | Back to [chapter overview](README.md)` on the last.
- **Activity toggles live on the day page that teaches the concept.** The hub's toggle sync (`_sync_activity_toggle`) looks for an activity's embed in every `.md` file in the lesson folder, and only inserts a new one into the README when no page has it.
- Day pages are not added to `LESSONS.md`, the root `README.md`, or module JSONs.

---

## milestones/ subfolder

When an assignment contains multiple distinct milestones (typically multi-day work), split it into a menu-plus-subfiles structure rather than one long file.

**Folder layout:**

```
LessonName/
  ASSIGNMENT.md            — menu only (links to docs + each milestone)
  milestones/
    Git-X-1.md              — one file per milestone
    Git-X-2.md
    Git-X-3.md
```

**`ASSIGNMENT.md` menu format:**

```markdown
# Assignment - [Lesson Name]

**Lesson:** [Lesson Name](README.md)  
**Duration:** N class periods  
**Due:** [due date]

---

## Reference Documentation

| Doc | Read before |
|---|---|
| [Doc Name](docs/doc-name.md) | Starting this assignment |

---

## Milestones

| Milestone | Description |
|---|---|
| [Git-X.1](milestones/Git-X-1.md) | One-line description |
| [Git-X.2](milestones/Git-X-2.md) | One-line description |

---

## Success Criteria

- [ ] **Item:** what "done" looks like overall.
```

**Individual milestone file format:**

```markdown
# Git-X.N: Milestone Title

*Part of the [LessonName](../ASSIGNMENT.md) assignment*

---

## Recall   (optional — brief refresher linking to relevant Docs)

## Instructions

[Numbered steps]

---

**Commit summary:** `(Git-X.N): Short Description`

---

← [Git-X.prev](Git-X-prev.md) | [Back to assignment](../ASSIGNMENT.md) | Next: [Git-X.next](Git-X-next.md) →
```

Rules:

- **ASSIGNMENT.md becomes a menu**, not the full assignment. Move all milestone content into subfiles.
- Each milestone file is **self-contained** — it must make sense without the surrounding assignment.
- Include a **Recall** section only when the student needs a quick pointer to prior content or reference docs.
- The milestone file nav links follow the same first/middle/last pattern as lesson bottom navs, replacing prev/next with the adjacent milestone files.
- **No Check for Understanding / Stretch Goals section** in milestone files — those belong in the lesson README only.

**When adding milestone files to an existing lesson (Common Operations checklist):**

1. Create `LessonName/milestones/` folder
2. Create `milestones/Git-X-N.md` for each milestone
3. Rewrite `LessonName/ASSIGNMENT.md` as a menu (links to docs + milestones table + overall success criteria)

---

## docs/ folders (documentation lives with its lesson)

**Documentation about a concept lives inside the lesson that teaches it**, in a lowercase `docs/` subfolder: everything about commits is in `GitProject/Commits/docs/`, everything about trees in `GitProject/Trees/docs/`. Never collect a module's concept docs into a separate top-level folder. (Moved 2026-10: `GitProject/Docs/` → `InitAndBlobs/docs/blobs.md`, `InitAndBlobs/docs/index-file.md`, `Trees/docs/trees.md`, `Commits/docs/commits.md`.)

```
Commits/
  README.md
  ASSIGNMENT.md
  docs/
    commits.md        (one file per concept, kebab-case)
  assets/
    commits-and-parents.png   (doc images share the lesson's assets/, linked as ../assets/…)
```

Rules for `docs/` folders:

- **Not added to `LESSONS.md`, the root `README.md`, or module JSONs**: it is support material, like `review/` and `assets/`.
- **A topic's doc and its lesson are identical.** The doc is the lesson README's teaching content (title block through the last concept section) with image paths as `../assets/…`, without Check for Understanding, Stretch Goals, the assignment link, or the nav, and ending with `← Back to [lesson](../README.md)`. When the README's teaching content changes, copy it to the doc again (`Commits/docs/commits.md` is the model).
- **Never link a lesson's own doc from that lesson's README, ASSIGNMENT, or milestones:** the lesson is already on the page (milestones point at `../README.md` instead). A "Reference Docs" list appears only when a day pulls in *other* lessons, for example a Commits day that leans on the Trees doc. The module `README.md`'s "Reference Documentation" table still lists every doc.
- Doc files follow the standard title format (centered `<div>` block with `#` title and a one-sentence definition) but have **no lesson type label**, **no Check for Understanding section**, and **no bottom nav**: only `← Back to [lesson](../README.md)`.
- The doc exists so a teacher can build a different day around the same concept in the hub without pulling in that lesson's checks and assignment.
- Doc files use the same `##` / `###` color scheme as lesson pages. Images go in the lesson's `assets/` and are linked `../assets/name.png`.
- The hub's Module Editor shows them in a **Docs** tab row, and the "Copy for AI" bundle includes them.

**Legacy module-level `Docs/` folders.** `WebProgramming/Docs/`, `AppDesign/Docs/`, and `MiniGPT/Docs/` still hold module-wide references (HTML/CSS/JS references, grading, design rationale) that several lessons share. Leave them until each is moved into the lesson it belongs to; `verify.py` still skips a folder named `Docs` when listing lessons.

---

## demos/ folders (standalone HTML pages)

A lesson folder may contain a `demos/` subfolder holding standalone interactive HTML pages used for in-class demonstration — visualizers, calculators, activity tools. **The committed file in this repo is the source of truth**; never maintain a copy elsewhere that can drift.

Rules for `demos/` folders:

- **One self-contained file per demo.** A complete HTML document (`<!doctype html>` through `</html>`) with all CSS and JavaScript inline. No external requests of any kind: no CDNs, no webfonts, no analytics, and no data leaving the page (classroom inputs stay in the browser).
- **Naming:** lowercase kebab-case, e.g. `demos/spotlight-bench.html`.
- **Viewing:** GitHub shows `.html` files as source only. The rendered page is served by **GitHub Pages** at `https://harvard-westlake.github.io/Topics/<Module>/<Lesson>/demos/<name>.html`. One-time setup (repo admin): Settings → Pages → Deploy from a branch → `main`, `/ (root)`. Pages serves whatever is on `main`, so a demo goes live on push.
- **Pages serves files verbatim — never rendered markdown.** The root `.nojekyll` file disables Jekyll on purpose: Jekyll's kramdown cannot process markdown inside the `<div align="center">` title blocks (headers rendered as literal `# Topics *…*`), and Liquid can break builds on brace-heavy code. Do not delete `.nojekyll`, and never link students to a `.md` file on the Pages domain — lessons are read on github.com, which is the only renderer the markdown targets. The root `index.html` redirects Pages visitors to the GitHub repo.
- **Linking from the lesson README** — always link both the live page and the source, in this format:

  ```markdown
  [The Spotlight Bench](https://harvard-westlake.github.io/Topics/MiniGPT/FixedAttention/demos/spotlight-bench.html) ([source](demos/spotlight-bench.html))
  ```

- `demos/` is never added to `LESSONS.md`, the root `README.md`, or module JSONs — demos are lesson support material, like `review/`.
- Demos must be usable by keyboard and render correctly in both light and dark system themes.
- The planner UI lists `demos/*.html` as tabs in the lesson file editor and renders them live (demo tabs open directly into Live Preview, an embedded frame showing the current buffer), so demos are viewable and editable inside the UI alongside the lesson's markdown.

---

## assets/ folders (images and other embedded media)

Any lesson folder, or `Docs/` folder, that embeds images (diagrams, screenshots, figures) holds them in an `assets/` subfolder rather than loose beside the `.md` file.

Rules for `assets/` folders:

- **Naming:** lowercase kebab-case, matching the concept it depicts, e.g. `assets/blob-example.png`, `assets/attention-matrix.png`.
- **Referencing:** link with a relative path and a full descriptive alt text — the alt text is the only version of the image many students effectively read, so describe what it shows, not just its filename: `![Alt text describing the figure](assets/blob-example.png)`.
- **One `assets/` folder per lesson (or per `Docs/` folder)** — do not create nested subfolders inside it or share an `assets/` folder across lessons.
- **Prefer PNG/SVG** for diagrams and screenshots; keep files reasonably sized (compress before committing) since GitHub renders them inline in the lesson page.
- `assets/` is never added to `LESSONS.md`, the root `README.md`, or module JSONs — it is lesson support material, like `review/` and `demos/`.
- This is distinct from `demos/`: `demos/` holds standalone interactive HTML pages served by GitHub Pages; `assets/` holds static media embedded directly in markdown via `![]()`. A diagram that is a static export of a demo (e.g. a frozen screenshot) still lives in `assets/`, not `demos/`.

---

## activities/ folders (in-lesson engagement exercises)

**Current standard for every new or edited lesson.** Every lesson's `README.md` must weave short, hands-on activities directly into its lecture — right after the section that introduces a concept, not saved up for homework — so students prove each idea to themselves before moving on. The activities themselves live as separate files in an `activities/` subfolder.

```
LessonFolder/
  README.md
  ASSIGNMENT.md        (optional — this is separate from activities; see below)
  activities/
    01-descriptive-name.md    (one file per activity, numbered in README order)
    02-descriptive-name.md
```

**Activity file format:**

```markdown
# Activity - [Title]

*Concept: [one sentence naming the idea this activity proves]*

## Task

1. [Concrete, numbered step]
2. [Next step — builds on the prior one]
```

**Weaving into the README:** immediately after the section whose concept the activity reinforces, embed the activity as a numbered `Activity N` header with a collapsed, togglable `<details>` block on the very next line — not just a link — so a student can do it inline without leaving the page:

```markdown
### <font color="#79c0ff">Activity 1</font>
<details>
<summary><strong>[Title]</strong></summary>

*Concept: [one sentence naming the idea this activity proves]*

## Task

1. [Concrete, numbered step]
2. [Next step — builds on the prior one]

*(Standalone file: [activities/01-descriptive-name.md](activities/01-descriptive-name.md))*

</details>
```

The `<details>` body is a **full, byte-for-byte duplicate** of the activity file's content (everything below its own `# Activity - [Title]` line) — GitHub markdown has no way to transclude another file, so this is the only way to get an inline toggle. This means every activity's content is intentionally maintained in two places; when you edit one, edit the other to match. **The one permitted divergence is asset paths:** an activity's diagram lives in the lesson's `assets/` folder, which the standalone file reaches as `../assets/…` and the README embed as `assets/…` — the hub's toggle auto-sync rewrites the prefix automatically (`_sync_activity_toggle` in `_admin/_hub/server.py`).

Rules:

- **Naming:** the activity file is numbered (`01-`, `02-`, ...) matching the order activities appear in the README, then a short kebab-case description, e.g. `activities/02-clone-vs-zip-challenge.md`. The embedded toggle's summary is always the bare `[Title]`, the same activity's title **before** it was turned into the kebab-case filename (e.g. file `02-clone-vs-zip-challenge.md` ↔ summary `Clone vs. ZIP Challenge`) — this is the fixed, mechanical link between a toggle you see in the README and the file it lives in, so anyone can find one from the other.
- **Header, then dropdown, nothing between.** The `### Activity N` header (N = the file's `NN-` number, so `02-…md` is **Activity 2**; activities are a significant part of a lesson and are referred to by number) stands on its own line so it renders large while scrolling a lesson, and the `<details>` opens on the very next line with no blank line (the live view also removes the gap between them). The summary is just the activity's name in bold: no 👉, no "Activity:" prefix, and no "click to expand", since the arrow already says it expands. The hub's Module Editor writes and re-syncs toggles in this format automatically (`_activity_toggle` in `_admin/_hub/server.py`), and still recognizes the retired `👉 <details>` form so it can rewrite it.
- **The Concept line names what the student is about to do,** the top-level idea of the activity in plain words (e.g. "Grab a classmate's code without asking permission and start working from it"), not a restatement of a definition.
- **One concept per activity.** Keep each one short enough to do in a few minutes without breaking lecture flow.
- **Self-contained task steps.** A student should be able to follow the numbered steps without leaving the toggle (or the standalone file) for more instructions.
- **Say "in your terminal" in the prose.** Students run zsh, bash, or WSL — the step introducing a command block should say where to type it ("In your terminal, create the branch:"), never rely on the code fence's `bash` tag to communicate that.
- **Give each activity a diagram.** A small SVG in the lesson's `assets/` (dark self-backgrounded, using the repo's colors) embedded right after the `*Concept:*` line with full descriptive alt text, showing the effect the student is about to cause — commit graphs for Git activities, data-flow for hashing, etc.
- **A blank line must follow `<summary>...</summary>`** — GitHub only renders the markdown inside an HTML block (headers, lists, code fences) when a blank line separates it from the opening tag; skip it and the whole body renders as literal text.
- **Not added to `LESSONS.md`, the root `README.md`, or module JSONs** — like `review/`, `demos/`, and `assets/`, this is lesson support material.
- **Distinct from `ASSIGNMENT.md`:** activities are in-lecture engagement/comprehension checks completed as you read; `ASSIGNMENT.md` is the graded homework due after class. A lesson can have both, neither, or just one.
- **Always include the "Standalone file" link** shown in the template above, inside the toggle. It's not just a courtesy — it's the one real markdown link connecting the embed back to `activities/*.md`, so `verify.py`'s link checker still confirms the file exists.

---

## Common Operations

These checklists are the authoritative source for keeping the repo consistent. Every item is required unless marked optional. **Finish every operation by running `python3 _admin/_verification/verify.py`** — it catches broken links, missing index rows, and stale module references.

### Add a new module

A module is a new top-level folder (e.g. `Python/`, `DataStructures/`).

**Create:**

1. `ModuleName/README.md` — centered title block + type label + one-paragraph intro + TOC linking to each lesson + Lessons table at bottom
2. `ModuleName/LESSONS.md` — machine-readable lesson index
3. For each day lesson inside it: see **Add a lesson to an existing module** below

**Update:**
4. Root `README.md` — add a bold linked entry under the correct `■ Type Label` group (create the group if the type is new); include one-sentence summary and a subtopic bullet per lesson
5. `CLAUDE.md` — add the new module to the "Current topics:" line with its lessons in parentheses

---

### Add a lesson to an existing module

A lesson is a new subfolder inside a module (e.g. `Terminal/PipeAndGREP/`).

**Create:**

1. `ModuleName/LessonName/README.md` — centered title block (one-sentence definition, no type label) + all lesson content woven with numbered `### Activity N` toggles + Check for Understanding / Stretch Goals sections + bottom nav
2. `ModuleName/LessonName/activities/` — one numbered file per activity break referenced from the README; see **activities/ folders**
3. `ModuleName/LessonName/ASSIGNMENT.md` — optional; if present, add `[Assignment](ASSIGNMENT.md)` link above the nav line in the README
4. `ModuleName/LessonName/review/` — optional; see **Add review files** below

**Update:**
5. `ModuleName/LESSONS.md` — add a row for the new lesson
6. `ModuleName/README.md` — add a row to the Lessons table; if the module README has a TOC, add an entry there too
7. Root `README.md` — add a subtopic bullet under the module's entry
8. `CLAUDE.md` — add the new lesson name to the module's parenthetical in "Current topics:"
9. Previous lesson's README — update its bottom nav to add `Next: [NewLesson](../NewLesson/)`
10. New lesson's README bottom nav — add `← [PrevLesson](../PrevLesson/)` on the left side
11. If the module is on a calendar (`curriculum.py where`), add the lesson to its curated module(s) with `python3 _admin/_hub/curriculum.py insert <slug> <Module>/<LessonName> --after <PrevLesson>` and report which schedule blocks moved — see "Re-dating" under Curated modules

---

### Add review files to a lesson

Review files are composable fragments in `LessonFolder/review/`. The module importer picks them up automatically — no index changes are needed.

**Create:**

1. `LessonFolder/review/descriptive-name.md` — named for what it covers, e.g. `branch-and-merge-basics.md` (add a `-N` suffix only when two files in the set cover the identical topic)
   - Title: `# Review - [Concept Name]`
   - Source link: `*Originally covered in [Lesson Title](../README.md)*`
   - Terse reference table (commands/syntax only — no explanations)
   - `## Tasks` numbered list (concrete actions, not "Can you…" checkboxes)
   - Cumulative scope: cover content up to and including this lesson plus all prior lessons in the module
   - Progressive complexity: each file in a set must be harder than the last
2. Link it from the ASSIGNMENT.md of each day that uses it: `**Review:** [Concept Name](<relative path to the file>)` directly under `**Lesson:**`. Do not attach it in the Module Planner as well, or the live view shows it twice.

**No other files need updating.**

---

### Add a media asset to a lesson

1. Place the image in `LessonFolder/assets/` (create the folder if it doesn't exist yet), named descriptively in kebab-case
2. Embed it in the relevant `.md` file with `![Descriptive alt text](assets/file-name.png)`

**No other files need updating.**

---

### Rename a lesson folder

1. `mv ModuleName/OldName/ ModuleName/NewName/` (bash)
2. `ModuleName/LESSONS.md` — update the Path cell for that row; update the Lesson name if it changed
3. `ModuleName/README.md` — update the Lessons table link and label; update any TOC entry
4. Root `README.md` — update the subtopic bullet link and label
5. `CLAUDE.md` — update the lesson name in "Current topics:"
6. Previous lesson's README bottom nav — update its `Next:` link to `NewName/`
7. Next lesson's README bottom nav — update its `←` link to `NewName/`
8. Any review files in sibling lessons that link back to this lesson (source links) — update the path and label

---

### Rename a module

1. `mv OldModule/ NewModule/` (bash)
2. Root `README.md` — update the bold linked entry path and all subtopic bullet paths
3. `CLAUDE.md` — update the module name in "Current topics:"
4. Any review files in other modules that link back to a lesson in this module — scan with `grep -r "OldModule"` and update paths

---

### Edit lesson content (no rename)

When updating content inside an existing lesson:

- **New commands or concepts added:** add or update Check for Understanding items to test them, and consider whether a new `activities/` exercise would reinforce it in-lecture; add the commands to any existing review files that cover this lesson
- **Commands or concepts removed:** remove them from Check for Understanding (and delete any activity that exercised them); update or remove the corresponding review file tasks; update the source link label in any review files that referenced the removed content
- **ASSIGNMENT.md criteria change:** update the Success Criteria checkboxes; update the submission stencil if new fields are needed
- **Section renamed within a README:** search for anchor links (`#section-name`) in the same file's TOC and in any review files — update them

---

### Navigation link format reference

Bottom nav lines use this pattern. Adapt based on position in the module:

```markdown
← [Prev Lesson](../PrevLesson/) | Next: [Next Lesson](../NextLesson/)
```

First lesson in a module (no prev):

```markdown
← Back to [Module Name](../) | Next: [NextLesson](../NextLesson/)
```

Last lesson in a module (no next):

```markdown
← [PrevLesson](../PrevLesson/) | Back to [Module Name](../)
```

When an `ASSIGNMENT.md` is present, the assignment link goes on the line immediately above the nav line with a blank line between them:

```markdown
[Assignment](ASSIGNMENT.md)

← [Prev](../Prev/) | Next: [Next](../Next/)
```
