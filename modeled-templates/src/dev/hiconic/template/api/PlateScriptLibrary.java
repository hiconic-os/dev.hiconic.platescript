package dev.hiconic.template.api;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.braintribe.gm.model.reason.Maybe;
import com.braintribe.model.generic.reflection.GenericModelType;

import dev.hiconic.template.model.core.decl.FunctionDefinition;
import dev.hiconic.template.model.core.vd.ExpressionBlock;

/** A compiled, transportable collection of PlateScript functions. */
public record PlateScriptLibrary(String name, List<FunctionDefinition> functions) {
	public PlateScriptLibrary {
		Objects.requireNonNull(name, "name");
		if (!name.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*"))
			throw new IllegalArgumentException("Invalid library name: " + name);
		functions = List.copyOf(functions);
		Map<String, FunctionDefinition> signatures = new LinkedHashMap<>();
		for (FunctionDefinition function : functions) {
			String signature = function.getName() + "/" + function.getReceiverType();
			if (signatures.putIfAbsent(signature, function) != null)
				throw new IllegalArgumentException("Duplicate library function: " + signature);
		}
	}

	/** Compile a library in the same model and expert context as its consumers. */
	public static Maybe<PlateScriptLibrary> compile(String name, String source, TypedTemplateFactory<?> factory) {
		Maybe<ExpressionBlock> parsed = factory.parseScript(source);
		if (parsed.isUnsatisfied()) return Maybe.empty(parsed.whyUnsatisfied());
		List<FunctionDefinition> functions = parsed.get().getExpressions().stream()
				.filter(FunctionDefinition.class::isInstance).map(FunctionDefinition.class::cast).toList();
		if (functions.size() != parsed.get().getExpressions().size())
			throw new IllegalArgumentException("PlateScript library " + name + " may contain only function declarations");
		return Maybe.complete(new PlateScriptLibrary(name, functions));
	}

	/** Compile a catalog against the consumer's models and install it for explicit script imports. */
	public static TemplateFactory installAll(TemplateFactory base, GenericModelType rootType,
			Map<String, String> sources) {
		TemplateFactory result = Objects.requireNonNull(base, "base");
		Objects.requireNonNull(rootType, "rootType");
		for (String name : sources.keySet().stream().sorted().toList()) {
			Maybe<PlateScriptLibrary> compiled = compile(name, sources.get(name), result.withRootType(rootType));
			if (compiled.isUnsatisfied())
				throw new IllegalArgumentException("Invalid PlateScript library " + name + ": "
						+ compiled.whyUnsatisfied().stringify());
			result = result.withLibrary(compiled.get());
		}
		return result;
	}
}
