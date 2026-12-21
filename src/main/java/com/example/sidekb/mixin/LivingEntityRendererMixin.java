package com.example.sidekb.mixin;

import com.example.sidekb.SideKbClient;
import com.example.sidekb.SideOffsetAccess;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

	@Inject(method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
	private void sidekb$capture(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
		double[] o = SideKbClient.offsetFor(entity.getId(), tickDelta);
		((SideOffsetAccess) state).sidekb$set(o == null ? 0 : o[0], o == null ? 0 : o[1]);
	}

	@Inject(method = "setupTransforms", at = @At("HEAD"))
	private void sidekb$apply(LivingEntityRenderState state, MatrixStack matrices, float bodyYaw, float baseScale, CallbackInfo ci) {
		SideOffsetAccess acc = (SideOffsetAccess) state;
		if (acc.sidekb$dx() != 0 || acc.sidekb$dz() != 0) {
			matrices.translate(acc.sidekb$dx(), 0, acc.sidekb$dz());
		}
	}
}
