package com.serilum.moveboats.events;

import com.natamus.collective.services.Services;
import com.serilum.moveboats.config.ConfigHandler;
import com.serilum.moveboats.util.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;

public class BoatEvent {
	private static final HashMap<String, Entity> pickedUpBoats = new HashMap<String, Entity>();
	private static final HashMap<String, Boolean> playerStoodUp = new HashMap<String, Boolean>();

	public static void onPlayerTick(ServerLevel serverLevel, ServerPlayer player) {
		String playerName = player.getName().getString();
		if (!pickedUpBoats.containsKey(playerName)) {
			return;
		}

		Entity pickedUpBoat = pickedUpBoats.get(playerName);
		for (Entity passenger : pickedUpBoat.getPassengers()) {
			if (passenger.is(player)) {
				pickedUpBoats.remove(playerName);
				return;
			}
		}

		boolean stoodUp = playerStoodUp.getOrDefault(playerName, false);
		if (!stoodUp) {
			if (!player.isCrouching()) {
				playerStoodUp.put(playerName, true);
			}
		}
		else {
			if (player.isCrouching()) {
				pickedUpBoats.remove(playerName);
				playerStoodUp.remove(playerName);
				return;
			}
		}

		Vec3 look = player.getLookAngle();
		float distance = 2.0F;
		double dx = player.getX() + (look.x * distance);
		double dy = player.getY() + player.getEyeHeight();
		if (ConfigHandler.carriedBoatFollowsLookPitch) {
			dy = Math.max(player.getY(), dy + (look.y * distance));
		}

		double dz = player.getZ() + (look.z * distance);
		pickedUpBoat.setPos(dx, dy, dz);
		pickedUpBoat.setDeltaMovement(Vec3.ZERO);
		pickedUpBoat.resetFallDistance();
	}

	public static InteractionResult onBoatClick(Player player, Level level, InteractionHand hand, Entity target, EntityHitResult hitResult) {
		if (!(target instanceof AbstractBoat)) {
			return InteractionResult.PASS;
		}

		if (level.isClientSide() || !hand.equals(InteractionHand.MAIN_HAND)) {
			return InteractionResult.PASS;
		}

		String playerName = player.getName().getString();
		if (target.equals(pickedUpBoats.get(playerName))) {
			return InteractionResult.SUCCESS;
		}

		if (!player.isCrouching()) {
			return InteractionResult.PASS;
		}

		if (Services.MODLOADER.isModLoaded("dismountentity") && Util.hasNonPlayerPassenger(target)) {
			return InteractionResult.PASS;
		}

		boolean isStorageBoat = target instanceof ContainerEntity;
		if (isStorageBoat && ConfigHandler.onlyCarryStorageBoatsWithEmptyHand && !player.getMainHandItem().isEmpty()) {
			return InteractionResult.PASS;
		}

		pickedUpBoats.put(playerName, target);
		playerStoodUp.put(playerName, false);

		return InteractionResult.SUCCESS;
	}
}
