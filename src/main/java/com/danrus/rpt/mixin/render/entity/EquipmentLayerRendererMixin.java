package com.danrus.rpt.mixin.render.entity;

import com.danrus.rpt.Rpt;
import com.danrus.rpt.duck.LivingEntityHolder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.atomic.AtomicReference;

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {
    @WrapOperation(
            method =
                    "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At(value = "INVOKE", target =
                    "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCull(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"
            )
    )
    private RenderType onGetIdentifier(Identifier location, Operation<RenderType> original, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) Model armorModel) {
        return rpt$swapTexture(location, original, stack, armorModel);
    }

    @WrapOperation(
            method =
                    "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
            at = @At(value = "INVOKE", target =
                    "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCullGlint(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"
            )
    )
    private RenderType onGetGlintIdentifier(Identifier location, Operation<RenderType> original, @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) Model armorModel) {
        return rpt$swapTexture(location, original, stack, armorModel);
    }

    @Unique
    private RenderType rpt$swapTexture(Identifier location, Operation<RenderType> original, ItemStack stack, Model armorModel) {
        AtomicReference<Identifier> swap = new AtomicReference<>(location);
        //FIXME: i dont really sure is it right to put Entity to render things. I think i should to figure out light container of entity/level data
        Rpt.getTextureSwappersManager().swap(location, stack, ((armorModel instanceof LivingEntityHolder holder) ? holder.rpt$getEntity() : null), swap::set);
        return original.call(swap.get());
    }
}
