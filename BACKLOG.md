# formod — Backlog

Features and evolutions to develop in formod (the B technology adapter, the Formose module and its resource center). Each entry says
what problem it solves and when it is done. Bugs that are known and not fixed go to `KNOWN_DEFECTS.md`, not here.

Identifiers are stable and never reused: `FORMOD-F-<n>`. Reference them from commits and from other entries.

Status legend: `TODO` · `IN PROGRESS` · `BLOCKED` · `DONE` · `DEFERRED`.

---

## Resource center

### FORMOD-F-1 — Two B methodologies built on missing VirtualModels  ·  `DONE`

**GitHub:** [openflexo-team/formod#19](https://github.com/openflexo-team/formod/issues/19)

**Problem.** Two legacy VirtualModels of `formod-rc` could not be migrated as they were: `Formose.fml/SysMLKaos-B-Methodology.fml`
mapped functional goals and refinements onto B events and proof obligations, mounting `http://formose.lacl.fr/BSystem.viewpoint` and
typing its roles with `BSystem.viewpoint/BSystemModel.fml#Event` and `#PO`; `Formose.fml/DomainModel-B-Methodology.fml` mapped domain
models, concepts and enumerated data sets onto B systems and sets, mounting `Formose.viewpoint/BSystemExtentions.fml` and
`/resources/DomainModel/DomainModel.viewpoint`. None of those VirtualModels exists in the repository, nor anywhere in its history
(checked 2026-09-18, from the initial import on).

**Decision (user, 2026-10-07): deleted.** `BMethodology` covers the same ground — goals to events, concepts to sets — with the Atelier
B technology adapter, and is exercised end to end by `T10_BMethodology`. Deleted with them: the `TestFormose.view` fixture of
`DomainModel-B-Methodology.fml/` (a 2.1 run-time instance pointing at `Formose.viewpoint` and the moved `Fib/ProjectUI.fib`, truncated
and unusable), their localized dictionaries, and the `SysMLKaos-B-Methodology` entry of the module's dictionaries.

`FormodValidationTest` no longer excludes anything: every VirtualModel of the resource center is covered.

## Formose module

### FORMOD-F-2 — The B methodology has two Atelier B project slots, only one is meant  ·  `DONE`

**GitHub:** [openflexo-team/formod#20](https://github.com/openflexo-team/formod/issues/20)

**Problem.** `BMethodology` declared two Atelier B project slots, `sourceProject` and `generatedProject`, and the wizard asked for one project and
passed it twice. Measured: `generatedProject` was never read (FML, Java, `.fib`), and every B component was created `in (sourceProject)`, in the
legacy `.fml.xml` as well. In the legacy file `generatedProject` is the older slot (`flexoID` 7) and `sourceProject` a later one (`flexoID` 2975),
which suggests the second slot was added afterwards and took over the generation: an inference, not a proof. No code reads B written by hand from
a source project.

**Decided with the user (2026-10-12).** There is one project: the Atelier B project the B models are generated in. First tried as two projects
(generate into `generatedProject`, a third wizard step), then dropped: the use case (SysML/KAOS then domain model) has no source project.

**Done.** `BMethodology` has one slot, `bProject`; `create(domainModelMethodology, bProject)`, `Element.createBMethodology(bProject)`; the wizard
asks for one project, as it did; `InstantiateBMethodology` forces the exploration of a project it has just created and reports a project that is
not recognized instead of passing `null`. Scripts T10/T11 and `TestBMethology` use one project (T10 and the test assert the models land in it).
Projects created before this change keep the old slot names in their saved methodology: to be thrown away (user's decision).

### FORMOD-F-3 — Let the graphical-representation concepts derive their inspector  ·  `DONE`

**GitHub:** [openflexo-team/formod#21](https://github.com/openflexo-team/formod/issues/21)

**Problem.** FORMOD-D-5 restored the 52 inspectors as the legacy had them: a `…GR` concept has its own inspector, which repeats entries of the
model concept it represents (`goal.name`, `modelConcept.name`, …). The free modelling editor does it differently:
`@Inspector(derived=<role>)` hands the inspection of the GR instance to the model concept's inspector, so there is one inspector per notion.

**Options.** Derive every GR whose entries all go through one role to that role; keep its own inspector for the few that show something of the
GR itself (connectors, labels).

**Acceptance.** Selecting a GR shows the inspector of its model concept; `FormodInspectorsTest` still passes with the lower count.

**Done (2026-10-09).** All 24 concrete `…GR` concepts of the goal and domain diagrams declare `@Inspector(derived=<role>)` (`derived` is a property
of each concept, not inherited), and their 23 `.inspector` files are gone (with the abstract `GoalGR` and `AgentGR`, now useless). Three model
concepts that had no inspector received the entries their representation showed: `Refinement`, `Contribution` and `Impact`. The
`FormodInspectorsTest` checks every derivation (valid binding, no inspector of its own).

### FORMOD-F-4 — Break the import cycle between FormoseCore and the methodologies  ·  `DONE`

**GitHub:** [openflexo-team/formod#22](https://github.com/openflexo-team/formod/issues/22)

**Problem.** `FormoseCore` imports `SysMLKaosMethodology`, `DomainModelMethodology` and `BMethodology` (to type the properties that give the methodology applicable to an element), and each of them imports `FormoseCore` (and `Methodology`, which does too). Loading a unit then runs into the guard of the resource loader and logs about 135 transient warnings (CORE-D-34); every unit is valid in the end.

**Options.** (a) Move the properties typed by the methodologies out of `FormoseCore` into a model both import; (b) type them by the common parent `Methodology` and let the methodologies declare the precise accessors; (c) keep the cycle and wait for the platform to load it quietly.

**Acceptance.** No `Unresolved type` / `Preventing StackOverflow` warning at the start of formod-app, `formod-test` and `formod-module` unchanged.

**Decided with the user (2026-10-12): option (c), the cycle stays.** Cyclic imports are supported by the two-passes loading; the question became why the loader still warns. Answer: it treated a unit still being loaded higher in the stack as complete, in four places of `openflexo-core` (listed in CORE-D-34, fixed 2026-10-13). Measured over the printed output of the test runs (not on a formod-app start), before → after, `formod-test` 32/32 and `formod-module` 17/17 unchanged: `Preventing StackOverflow` 213 → 0 and 110 → 0, `Unresolved type` 182 → 0 and 100 → 0, `Parent concept … not found` 2 → 0 in `formod-module`, `NullPointerException` 10 → 0. The model is untouched. What was left of the 135 was `still invalid`, not caused by the cycle: annotation arguments naming an import (diagram-specification constants), false positives fixed in `openflexo-core` afterwards (CORE-D-34): `formod-test` 574 -> 0, `formod-module` 310 -> 0. Measured on a real formod-app start (2026-10-13): `Preventing StackOverflow` 0, `Unresolved type` 0, `Parent concept … not found` 0; 62 `still invalid` remained (70 before), all of the false-positive family, fixed afterwards in `openflexo-core` (CORE-D-34): 0 on a second formod-app start (2026-10-13), as are `Preventing StackOverflow`, `Unresolved type` and `Parent concept … not found`. The acceptance (no `Unresolved type` / `Preventing StackOverflow` at the start) is met; `formod-test` 32/32 and `formod-module` 17/17 unchanged.

### FORMOD-F-6 — Show the user interfaces stored in the VirtualModel containers  ·  `TODO`

**GitHub:** [openflexo-team/formod#24](https://github.com/openflexo-team/formod/issues/24)

**Problem.** Since the migration of the resource center, formod ships the user interfaces of some concepts in the container of their
VirtualModel, by convention: `Formose.fml/Formose.fib`, `FormoseCore.fml/Element.fib`,
`SysMLKaosMethodology.fml/SysMLKaosElementMapping.fib`. No perspective of the Formose module shows them: the module views of the
perspectives used to come from gina-ta (`FMLControlledFIB*Nature`, `FMLControlledFIB*ModuleView`), which only applied to a VirtualModel
declaring a `FIBComponentModelSlot` and no longer applied to any. gina-ta is removed from 3.0 (2026-11-27), and with it these dead
branches of `BPerspective`, `DocumentAnnotationPerspective`, `DomainModelPerspective`, `FormosePerspective` and `SysMLKaosPerspective`.
Only `FormodContainerUIsTest` checks that the three components resolve, load and have valid bindings.

**Proposed solution.** Show these components through the container-based user interface of fml-gina-extension, in the places where the
gina-ta branches were:
- `isRepresentableInModuleView` / `getRepresentableMasterObject`: an instance is representable when its concept drives a component,
  the test of `FMLGINAPlugin.isRepresentableInModuleView` (`concept.getUIComponentFlexoResource() != null`);
- `createModuleViewForMasterObject`: `FMLControlledFIBModuleView.viewFor(instance, getController(), this, getController().getModuleLocales())`,
  used when it is not null, after the specific views (B mapping, domain model mapping, diagram mapping).

A version of this was written and reviewed on 2026-11-27, then set aside because it changes what the user sees and needs to be tried
in the running application first.

**Points to settle (from the review).**
- Document annotation: the former gina view was an anonymous subclass that showed and hid the references browser
  (`willShow`, `willHide`, `updateAsNormalMode`); the constructor of `FMLControlledFIBModuleView` is private, so the same behaviour needs
  a hook (a protected constructor or a callback) in openflexo-ui. Without it, opening an Element from the references browser hides
  that browser for good.
- Opening an Element (double-click in the project or references browser) would replace the current view with `Element.fib`, and the
  Formose instance would become a master object: in the SysML/KAOS, domain model and document annotation perspectives, selecting it
  may switch to the main perspective.
- `viewFor` localizes the component with the `Localized/` dictionary of its VirtualModel, which lacks labels such as `project`,
  `description`, `methodologies`, `elements`, `children`.
- The test also matches a `.fib` inherited from a parent concept: a future parent component would claim every child instance.
- The enterprise architecture editor has the same gap (`EAPerspective`, `BPMNEditor.fib` of bpmn-modeler, and a BPMN node that opens an
  empty panel); it is to be handled with the same pattern.

**Done when.** In the running formod application, double-clicking an Element, a SysML/KAOS element mapping and the Formose project shows
its component with translated labels; the references browser of document annotation stays usable; the perspective does not switch
unexpectedly; a test builds these module views headlessly.

## B technology adapter

### FORMOD-F-5 — The B adapter raises typed FML errors instead of returning null after a warning or a printed stack  ·  `DONE`

**GitHub:** [openflexo-team/formod#23](https://github.com/openflexo-team/formod/issues/23)

**Problem.** Part of `CORE-F-11` phase 6 (`openflexo-core/BACKLOG.md`): the 16 edition actions of the B adapter (b-ta) caught the failures
of their evaluations four at a time, printed the stack and went on; a missing name, operand, operator or component gave a warning and a
null result (a half-built refined operation, with `AddBRefinedOperation`); `String2Int` let a `NumberFormatException` escape.

**Done (decided with the user, 2026-11-16).** Scope: the paths that FML execution goes through.
- The actions of `fml/editionaction` and `AddAtelierBComponent` evaluate through `FMLEvaluation` and declare `throws FMLExecutionException`.
  A null receiver (B component, Atelier B project), name, operand, operator, set, predicate or refined component is an
  `FMLNullReferenceError`; an action that declares no operator an `FMLResolutionError`; an unknown substitution operator an
  `FMLTechnologyError`; a failing save of a new Atelier B component an
  `FMLTechnologyError`, a `ModelDefinitionException` an `FMLInternalError`. `AddBRefinedOperation` checks every input before it changes the
  component; `AddAtelierBComponent` checks the refined component before it creates (and saves) the new one. The `System.out` traces are
  removed.
- `CreateBPredicateFromString` / `CreateBExpressionFromString`: a text that is not B gives null, a meaningful answer that `BMethodology.fml`
  tests ("the formula is not a B predicate and is ignored"), with the former warning naming the text; an I/O failure of the parser is an
  `FMLTechnologyError`. To revisit with FML try/catch (`CORE-F-11` phase 7). Chosen without an explicit decision, kept: a null text gives
  null too (the methodology passes formulas that may be unset); "not B" also covers the unchecked failure of the predicate parser on some
  texts (caught already) and, for an expression, a text that does not make a single expression (the cast of `"e=" + text`); any other
  unchecked failure of the parser propagates (a defect).
- `String2Int`: a null text gives null (an unset cardinality), a text that is not an integer is an `FMLTypeError` naming it.

- Found by the review: `BMethodology.fml` created a B member for every individual, its name included; a nameless individual (possible from a
  drop without value in `DomainModelDiagram.fml`) used to give a warning and no member, it would now fail the whole generation. Decided with
  the user: the error stays, and the three selects of individuals of the methodology (rules 11 to 14) skip a nameless individual.

**Left as they are (scope).** The printed catches of `AtelierBComponentActorReference` (resolution of an actor, not FML execution), and the
loading and parsing code of the B models.

**Tests.** `TestBErrorKinds` (b-ta-test, which now depends on fml-cli and fml-cli-test; scripts of `BErrorKinds/` and fixture
`FML/BErrorKinds.fml` in b-ta-test-rc): an `AddBSet` in a null component (`FMLNullReferenceError`), a `String2Int` of a text that is not an
integer (`FMLTypeError`); each asserts the type, the behaviour frame and the line, and that nothing is printed to stderr.

**Known limits (found by the review, not changed).** A missing `Cardinality` of an association fails on its path before `String2Int`
(`domainCardinality.getMaxCardinality()`); a null `extendsComponent` / `sees` of `AddAtelierBComponent` is still ignored, and an invalid
binding there still skipped; the printed catches of `AtelierBComponentActorReference` (read of a role) and a `System.out` of
`AtelierBProjectFactory` remain; `RemoveBPredicateInBPredicate` compares a binding to a predicate (broken before, unused by any FML).

**Verified (2026-11-16).** Green through the openflexo-dev composite: b-ta-test 212, formod-test 32, formod-module 17. ECJ compiles b-ta.
Reviewed by `openflexo-reviewer` (its findings fixed or recorded here). Not checked in the running application (a drop without value, then
the B generation; a formula that is not B).

**Revisited with FML try/catch (`CORE-F-11` phase 7, decided with the user, 2026-11-16).** `CreateBPredicateFromString` and
`CreateBExpressionFromString` raise an `FMLTechnologyError` for a text that is not B (no longer null after a warning); a null text still
gives null. `BMethodology.fml` catches it in its six predicate creations (`catch (FMLTechnologyError e)`, logged), and keeps its
"the formula is not a B predicate and is ignored" branch; its expression creations had no null check: a text that is not B now fails there,
where it used to fail at the following substitution.
