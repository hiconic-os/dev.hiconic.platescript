package dev.hiconic.platescript.library.api;

import java.util.Map;
import hiconic.rx.module.api.wire.RxExportContract;

/** RX export providing the libraries available to PlateScript parsers. */
public interface PlateScriptLibrariesContract extends RxExportContract {
	/** Stable library identity to UTF-8 PlateScript source. Compilation belongs to the consumer. */
	Map<String, String> sources();

	/** RX modules may contribute a wired source during deployment. Duplicate identities are rejected. */
	void registerSource(String name, String source);
}
