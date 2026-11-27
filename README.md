# formod
Repository for the Formod tool result of the Formose ANR Project (LACL, IMT, Thales, ClearSy)

# B technology adapter (`b-ta`)

**Status:** Active <!-- Active · Frozen · POC · Deprecated · Retired: same as TA-CATALOG.md of openflexo-technology-adapters -->

Connects FML to B specifications (machines, refinements, implementations) and to Atelier B projects: the B files are read by a
SableCC grammar of its own (`b-ta-parser`), and their sets, constants, variables, operations, predicates and substitutions are
played by roles and created by edition actions.

## FML surface

| Model slot | FML name | Roles | Edition actions and behaviours | Fetch requests |
|---|---|---|---|---|
| `AtelierBProjectModelSlot` | `AtelierBProjectModelSlot` | `AtelierBComponentRole` | `AddAtelierBComponent` | — |
| `BModelSlot` | `BModelSlot` | `BComponentRole`, `BSetRole`, `BAbstractConstant`, `BConcreteConstantRole`, `BAbstractVariableRole`, `BConcreteVariableRole`, `BOperationRole`, `BSetValueRole`, `BPredicate`, `BExpression`, `BParallelSubstitutionRole`, `BSubstitutionRole` | `AddBSet`, `AddBAbstractConstant`, `AddBConcreteConstant`, `AddBAbstractVariable`, `AddBConcreteVariable`, `AddBOperation`, `AddBRefinedOperation`, `AddBSetValue`, `CreateBBinaryExpression`, `CreateBBinaryExpressionPredicate`, `CreateBBinaryPredicatePredicate`, `CreateBExpressionFromString`, `CreateBPredicateFromString`, `RemoveBPredicateInBPredicate`, `String2Int`, `CreateBParallelSubstitution`, `CreateBSubstitution` | — |

## Modules

| Module | Content |
|---|---|
| `b-ta` | adapter, model slots, resources, domain model, dictionaries |
| `b-ta-parser` | SableCC grammar of the files |
| `b-ta-ui` | controller, icons, module views, inspectors |
| `b-ta-test` | tests |
| `b-ta-test-rc` | test resource center |

Tests: `./gradlew --continue :formod:b-ta-test:cleanTest :formod:b-ta-test:test` from `openflexo-dev` (read the `Results:` line,
not the exit status). Known defects and features of the whole repository: [KNOWN_DEFECTS.md](KNOWN_DEFECTS.md),
[FIXED_DEFECTS.md](FIXED_DEFECTS.md), [BACKLOG.md](BACKLOG.md) (`FORMOD-D-<n>`, `FORMOD-F-<n>`).

# LICENSE
This work is published under dual license: EUPL v1.2 and GPLv3. See
LICENSE.EUPLv1.2 and LICENSE.GPLv3.

Note: The [B parser](b-ta-parser/src/main/sablecc/b.sablecc) is derived from
<https://github.com/bendisposto/probparsers/blob/develop/bparser/src/main/resources/grammars/BParser.scc>
which was published under EPL v1. Due to the compatibility between EPLv1 and
EUPL v1.2, the derived grammar can also be published under EPL v1.


