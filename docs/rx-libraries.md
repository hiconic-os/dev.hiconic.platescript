# PlateScript libraries in Reflex

`platescript-library-rx-module` exports `PlateScriptLibrariesContract`. It discovers
`META-INF/platescript-libraries.properties` on the application classpath. A pure
script library is a resource artifact: it needs no Java module class or expert.

For example, the artifact contains:

```text
src/META-INF/platescript-libraries.properties
src/example/build/paths.plate
```

The descriptor maps a stable library identity to a resource in the same artifact:

```properties
example.build.paths=example/build/paths.plate
```

The script contains function declarations:

```platescript
function fileName(base: string, suffix: string): string {
  base + "." + suffix;
}
```

An RX consumer imports the exported `PlateScriptLibrariesContract`. The contract
returns the library sources, independent of the template parser. A template
host can prepare its factory with
`PlateScriptLibrary.installAll(baseFactory, inputType, libraries.sources())`.
This compiles the available libraries against the consumer's models and experts. A
script then chooses one explicitly:

```platescript
import "example.build.paths" as paths;
paths.fileName("report", "pdf");
```

The descriptor is an offer, while the script import is the selection. Library
names are unique across the classpath. A missing resource, duplicate name, or
invalid declaration fails during library installation. Compilation is eager;
the host installs the catalog before parsing a consumer script. Libraries currently
contain function declarations. Dependencies between script libraries and RX
contributions with hosted Java experts still need a separate compilation order
and registration contract. An RX module can also call
`PlateScriptLibrariesContract.registerSource(name, source)` during deployment
to offer a source produced by its own Wire configuration.

## Persisted function types

Script functions use `RuntimeTypeSpecification` and
`RuntimePropertySpecification` as modeled signatures. They do not generate a
Java `EntityType` per function. `FunctionDefinition.body` is an explicit
`ExpressionBlock`; a compiled definition, including its body and signature,
crosses the GM JSON boundary. An `ExecutionState` containing a declaration and
a later call can also be encoded and restored. A resumed invocation still
needs the same expert and model environment as the original compilation.
