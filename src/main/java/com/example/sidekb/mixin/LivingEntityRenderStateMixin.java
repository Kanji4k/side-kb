package com.example.sidekb.mixin;

import com.example.sidekb.SideOffsetAccess;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements SideOffsetAccess {
	@Unique private double sidekb$dx, sidekb$dz;
	@Override public void sidekb$set(double dx, double dz) { sidekb$dx = dx; sidekb$dz = dz; }
	@Override public double sidekb$dx() { return sidekb$dx; }
	@Override public double sidekb$dz() { return sidekb$dz; }
}
