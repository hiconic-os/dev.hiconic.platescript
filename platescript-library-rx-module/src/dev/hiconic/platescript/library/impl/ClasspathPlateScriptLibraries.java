package dev.hiconic.platescript.library.impl;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/** Reads classpath library descriptors; applications still choose libraries with script imports. */
public final class ClasspathPlateScriptLibraries {
	public static final String DESCRIPTOR = "META-INF/platescript-libraries.properties";
	private final Map<String, String> sources = new LinkedHashMap<>();

	public ClasspathPlateScriptLibraries(ClassLoader loader) {
		Objects.requireNonNull(loader, "loader");
		Map<String, String> found = new LinkedHashMap<>();
		try {
			Enumeration<URL> descriptors = loader.getResources(DESCRIPTOR);
			while (descriptors.hasMoreElements()) {
				URL descriptor = descriptors.nextElement();
				Properties properties = new Properties();
				try (InputStreamReader reader = new InputStreamReader(descriptor.openStream(), StandardCharsets.UTF_8)) {
					properties.load(reader);
				}
				for (String name : properties.stringPropertyNames()) {
					if (!name.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*"))
						throw new IllegalArgumentException("Invalid PlateScript library name " + name + " in " + descriptor);
					String path = properties.getProperty(name).trim();
					if (path.startsWith("/") || path.contains("..") || path.isEmpty())
						throw new IllegalArgumentException("Invalid PlateScript resource path " + path + " in " + descriptor);
					if (found.containsKey(name))
						throw new IllegalArgumentException("Duplicate PlateScript library " + name + " in " + descriptor);
					URL source = new URL(descriptor, "../" + path);
					try (InputStream stream = source.openStream()) {
						found.put(name, new String(stream.readAllBytes(), StandardCharsets.UTF_8));
					}
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException("Cannot read PlateScript libraries", e);
		}
		this.sources.putAll(found);
	}

	public synchronized Map<String, String> sources() { return Map.copyOf(sources); }

	public synchronized void registerSource(String name, String source) {
		if (name == null || !name.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*"))
			throw new IllegalArgumentException("Invalid PlateScript library name: " + name);
		Objects.requireNonNull(source, "source");
		if (sources.containsKey(name)) throw new IllegalArgumentException("Duplicate PlateScript library " + name);
		sources.put(name, source);
	}
}
