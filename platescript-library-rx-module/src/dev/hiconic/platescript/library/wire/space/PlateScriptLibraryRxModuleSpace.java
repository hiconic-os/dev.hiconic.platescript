package dev.hiconic.platescript.library.wire.space;

import java.util.Map;
import com.braintribe.wire.api.annotation.Managed;

import dev.hiconic.platescript.library.api.PlateScriptLibrariesContract;
import dev.hiconic.platescript.library.impl.ClasspathPlateScriptLibraries;
import hiconic.rx.module.api.wire.RxModuleContract;

@Managed
public class PlateScriptLibraryRxModuleSpace implements RxModuleContract, PlateScriptLibrariesContract {
	@Override
	public Map<String, String> sources() { return libraries().sources(); }

	@Override
	public void registerSource(String name, String source) { libraries().registerSource(name, source); }

	@Managed
	private ClasspathPlateScriptLibraries libraries() {
		ClassLoader loader = Thread.currentThread().getContextClassLoader();
		return new ClasspathPlateScriptLibraries(loader == null ? getClass().getClassLoader() : loader);
	}
}
