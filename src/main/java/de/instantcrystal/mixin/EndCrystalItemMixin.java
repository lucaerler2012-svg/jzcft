package de.instantcrystal.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.decoration.EndCrystal;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndCrystalItem.class)
public class EndCrystalItemMixin {

	/**
	 * Nach dem Platzieren: den frisch gesetzten Kristall direkt "schlagen",
	 * also explodieren lassen. Sonst nichts.
	 */
	@Inject(method = "useOn", at = @At("RETURN"))
	private void instantcrystal$boom(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		if (!cir.getReturnValue().consumesAction()) {
			return; // Platzieren hat nicht geklappt
		}
		if (!(context.getLevel() instanceof ServerLevel level)) {
			return;
		}

		// Der Kristall steht direkt über dem angeklickten Block.
		BlockPos above = context.getClickedPos().above();
		DamageSource hit = level.damageSources().generic();

		for (EndCrystal crystal : level.getEntitiesOfClass(EndCrystal.class, new AABB(above))) {
			crystal.hurtServer(level, hit, 1.0F);
		}
	}
}
