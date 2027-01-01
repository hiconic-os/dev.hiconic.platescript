# PlateScript

PlateScript is a modeled language built on GM. This group owns its language model, Java parser and execution engine, template integration, and tests. GM remains a dependency, not the owner of the language artifacts.

| Artifact | Purpose |
| --- | --- |
| platescript-model | Language expressions and resumable execution state |
| platescript | Direct and continuation execution |
| platescript-json-state-store | File-backed JSON execution state |
| platescript-js | Browser and Node parser, editor analysis, and evaluator |
| platescript-library-module-api | RX contract for offered script libraries |
| platescript-library-rx-module | Discovers classpath script resources and exports the library catalog |
| modeled-templates-model | Template-specific nodes and output model |
| modeled-templates | Text, HTML, and Word-adjacent template parsing and evaluation |
| *-test and *-test-model | Regression tests and fixtures |

Java packages and GM type signatures are retained during the artifact migration. Consumers replace the artifact group in their POMs; serialized templates and model references retain their existing type signatures. The TypeScript package keeps the npm name `@dev.hiconic/platescript` and moves here with its Maven wrapper.

Script libraries and the RX catalog are described in [docs/rx-libraries.md](docs/rx-libraries.md). The language core stays independent of Reflex.
