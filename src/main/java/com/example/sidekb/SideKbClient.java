package com.example.sidekb;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Purely visual: whenever a hit YOU caused actually lands (any item, fists, bow, trident,
 * snowball, wind charge, fishing rod...), the victim's model slides sideways.
 * A hit is detected by the victim's hurt animation starting, so blocked/missed clicks don't count.
 */
public class SideKbClient implements ClientModInitializer {
	public static final float DISTANCE = 0.7f;      // blocks the model slides
	public static final float DURATION = 10f;       // ticks
	public static final boolean ALTERNATE = true;   // flip left/right each hit
	public static final int MELEE_WINDOW = 6;       // ticks after a swing a hurt counts as your hit
	public static final int RANGED_WINDOW = 60;     // ticks after using an item (bow, snowball...) a hurt counts
	public static final double MAX_RANGE = 64;

	public record Slide(long startTick, double dx, double dz) {}
	public static final Map<Integer, Slide> SLIDES = new ConcurrentHashMap<>();
	private static final Map<Integer, Integer> LAST_HURT = new HashMap<>();
	private static long lastAttackTick = -1000, lastUseTick = -1000;
	private static int flip = 1;

	@Override
	public void onInitializeClient() {
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (world.isClient() && player == MinecraftClient.getInstance().player) lastAttackTick = world.getTime();
			return ActionResult.PASS;
		});
		UseItemCallback.EVENT.register((player, world, hand) -> {
			if (world.isClient() && player == MinecraftClient.getInstance().player) lastUseTick = world.getTime();
			return net.minecraft.util.ActionResult.PASS;
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			ClientWorld world = client.world;
			if (world == null || client.player == null) { LAST_HURT.clear(); SLIDES.clear(); return; }
			long now = world.getTime();
			boolean melee = now - lastAttackTick <= MELEE_WINDOW;
			boolean ranged = now - lastUseTick <= RANGED_WINDOW;

			for (Entity e : world.getEntities()) {
				if (!(e instanceof LivingEntity le) || le == client.player) continue;
				int prev = LAST_HURT.getOrDefault(le.getId(), 0);
				int cur = le.hurtTime;
				LAST_HURT.put(le.getId(), cur);
				boolean newlyHurt = cur > prev; // hurt animation just (re)started

				if (!newlyHurt || (!melee && !ranged)) continue;
				if (le.squaredDistanceTo(client.player) > MAX_RANGE * MAX_RANGE) continue;
				if (!melee && le.squaredDistanceTo(client.player) < 2.0) continue; // ranged use but target adjacent: ignore

				// attacker -> victim direction; slide along the attacker's right-hand side
				Vec3d d = le.getPos().subtract(client.player.getPos());
				double fx = d.x, fz = d.z, len = Math.sqrt(fx * fx + fz * fz);
				if (len < 1.0E-4) { // standing on top of each other: use look direction
					float y = client.player.getYaw() * (float) (Math.PI / 180.0);
					fx = -Math.sin(y); fz = Math.cos(y); len = 1;
				}
				fx /= len; fz /= len;
				if (ALTERNATE) flip = -flip;
				SLIDES.put(le.getId(), new Slide(now, -fz * flip, fx * flip));
			}
			LAST_HURT.keySet().removeIf(id -> world.getEntityById(id) == null);
		});
	}

	/** Returns {dx, dz} world offset for this entity at the given time, or null. */
	public static double[] offsetFor(int id, float tickDelta) {
		Slide s = SLIDES.get(id);
		var world = MinecraftClient.getInstance().world;
		if (s == null || world == null) return null;
		float age = (world.getTime() - s.startTick()) + tickDelta;
		if (age >= DURATION) { SLIDES.remove(id); return null; }
		float t = age / DURATION;
		float ease = 1f - (1f - t) * (1f - t);        // fast out, slow settle
		float amount = DISTANCE * (1f - t) * ease * 2f; // slide out then return
		return new double[]{ s.dx() * amount, s.dz() * amount };
	}
}
