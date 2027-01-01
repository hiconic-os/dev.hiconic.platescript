package dev.hiconic.platescript.library.wire;

import dev.hiconic.platescript.library.api.PlateScriptLibrariesContract;
import dev.hiconic.platescript.library.wire.space.PlateScriptLibraryRxModuleSpace;
import hiconic.rx.module.api.wire.Exports;
import hiconic.rx.module.api.wire.RxModule;

public enum PlateScriptLibraryRxModule implements RxModule<PlateScriptLibraryRxModuleSpace> {
	INSTANCE;

	@Override
	public void bindExports(Exports exports) {
		exports.bind(PlateScriptLibrariesContract.class, PlateScriptLibraryRxModuleSpace.class);
	}
}
