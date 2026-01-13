package com.sas.cache;

import java.util.HashMap;
import java.util.Map;

public class CacheController {
	private static Map<String, Integer> mcxMultiplier = new HashMap<>();

	public static Map<String, Integer> getMcxMultiplier() {
		return mcxMultiplier;
	}

	public static void setMcxMultiplier(Map<String, Integer> mcxMultiplier) {
		CacheController.mcxMultiplier = mcxMultiplier;
	}

}
