package litematicablockfilter.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.InteractionResult;

import fi.dy.masa.litematica.util.EasyPlaceUtils;

import litematicablockfilter.HiddenBlocks;

/** Easy place with Litematica's easyPlacePostRewrite option on. */
@Mixin(EasyPlaceUtils.class)
abstract class EasyPlaceUtilsMixin
{
	@WrapMethod(method = "handleEasyPlace")
	private static InteractionResult blockfilter$skipHidden(Operation<InteractionResult> original)
	{
		return HiddenBlocks.easyPlace(original::call);
	}
}
