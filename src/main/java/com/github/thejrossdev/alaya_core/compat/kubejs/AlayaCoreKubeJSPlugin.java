package com.github.thejrossdev.alaya_core.compat.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingsEvent;

public class AlayaCoreKubeJSPlugin extends KubeJSPlugin {
	@Override
	public void registerBindings(BindingsEvent event) {
		event.add("AlayaCore", new AlayaCoreJS());
	}
}
