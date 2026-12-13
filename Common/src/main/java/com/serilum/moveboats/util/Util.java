package com.serilum.moveboats.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class Util {
	public static boolean hasNonPlayerPassenger(Entity boat) {
		for (Entity passenger : boat.getPassengers()) {
			if (!(passenger instanceof Player)) {
				return true;
			}
		}

		return false;
	}
}
