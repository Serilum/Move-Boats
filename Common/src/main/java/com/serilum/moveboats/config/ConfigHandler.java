package com.serilum.moveboats.config;

import com.serilum.collective.config.DuskConfig;
import com.serilum.moveboats.util.Reference;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ConfigHandler extends DuskConfig {
	public static HashMap<String, List<String>> configMetaData = new HashMap<>();

	@Entry public static boolean onlyCarryStorageBoatsWithEmptyHand = true;
	@Entry public static boolean carriedBoatFollowsLookPitch = true;

	public static void initConfig() {
		configMetaData.put("onlyCarryStorageBoatsWithEmptyHand", Arrays.asList(
			"Whether boats with storage, like chest boats, are only picked up with an empty hand. With an item in hand, crouch-clicking opens the storage."
		));
		configMetaData.put("carriedBoatFollowsLookPitch", Arrays.asList(
			"Whether the carried boat moves up and down with where the player looks, instead of staying at eye height."
		));

		DuskConfig.init(Reference.NAME, Reference.MOD_ID, ConfigHandler.class);
	}
}
