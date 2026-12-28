package litematicablockfilter.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;

import fi.dy.masa.litematica.util.WorldUtils;

import litematicablockfilter.HiddenBlocks;

/** Easy place, as used by default. */
@Mixin(WorldUtils.class)
abstract class WorldUtilsMixin
{
	@WrapMethod(method = "doEasyPlaceAction")
	private static InteractionResult blockfilter$skipHidden(Minecraft mc, Operation<InteractionResult> original)
	{
		return HiddenBlocks.easyPlace(() -> original.call(mc));
	}
}
