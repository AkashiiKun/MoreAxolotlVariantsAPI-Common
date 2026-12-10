// Copyright (c) 2026 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without any implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariant;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariants;
import io.github.akashiikun.mavapi.impl.AxolotlVariantKeyResolver;
import io.github.akashiikun.mavapi.impl.MultiversionHelper;
import net.minecraft.client.Minecraft;
//? if >=1.21.2 {
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.core.component.DataComponentType;
//?} else {
/*import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelIdentifier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import java.util.Optional;

// ItemModelResolver, ItemModel and the data-driven assets/<ns>/items/*.json are 1.21.2+. At 1.21.1 the
// per-stack model decision is ItemRenderer#getModel, and models are baked from assets/<ns>/models/item/*.json,
// so the variant model is looked up through ModelManager and only used when it was actually baked — a datapack
// variant with no model JSON falls back to vanilla's model instead of rendering missing.
// Upstream resolved the variant from the ITEM_MODEL component; at 1.21.1 buckets carry it as NBT under
// BUCKET_ENTITY_DATA, which is the same source the tooltip mixin reads.
//? if >=1.21.2 {
@Mixin(ItemModelResolver.class)
//?} else {
/*@Mixin(ItemRenderer.class)
*///?}
public class ItemModelResolverMixin {
	//? if >=1.21.2 {
	@SuppressWarnings("MixinAnnotationTarget") // IDE doesn't like wildcards apparently
	@WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
	private <T> T get(ItemStack stack, DataComponentType<T> dataComponentType, Operation<T> original) {
		Identifier identifier;
		Holder<AxolotlVariant> axolotlVariantHolder;
		if (dataComponentType == DataComponents.ITEM_MODEL && stack.is(Items.AXOLOTL_BUCKET) && !stack.hasNonDefault(DataComponents.ITEM_MODEL) && AxolotlVariants.hasAxolotlVariantComponent(stack)) {
            assert Minecraft.getInstance().level != null;
            if ((axolotlVariantHolder = AxolotlVariants.getBucketVariant(Minecraft.getInstance().level.registryAccess(), stack).orElse(null)) != null && !(Minecraft.getInstance().getModelManager().getItemModel(identifier = axolotlVariantHolder.unwrapKey().map(MultiversionHelper::toIdentifier).map(a -> a.withSuffix("_axolotl_bucket")).orElse(Identifier.withDefaultNamespace("missingno"))) instanceof MissingItemModel)) {
//noinspection unchecked
                return (T) identifier;
            }
        }
		return original.call(stack, dataComponentType);
	}
	//?} else {
	/*// cancellable is required: cir.setReturnValue on a RETURN injector throws
	// CancellationException ("The call getModel is not cancellable") without it.
	@Inject(method = "getModel", at = @At("RETURN"), cancellable = true)
	private void mavapi$resolveModel(ItemStack stack, Level level, LivingEntity entity, int seed, CallbackInfoReturnable<BakedModel> cir) {
		if (!stack.is(Items.AXOLOTL_BUCKET)) return;

		// getModel is also called with level == null (GUI), so the registry comes from the client level,
		// which is null only on screens with no world.
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null) return;

		CustomData customData = stack.get(DataComponents.BUCKET_ENTITY_DATA);
		if (customData == null) return;
		CompoundTag tag = customData.copyTag();

		// mavapi's String key first, then vanilla's int Variant, same order as the tooltip - the resolver
		// is that order, so the model path does not re-implement it.
		Optional<ResourceKey<AxolotlVariant>> key = AxolotlVariantKeyResolver.resolve(tag);
		if (key.isEmpty()) return;

		ModelIdentifier modelLocation = ModelIdentifier.inventory(MultiversionHelper.toIdentifier(key.get()).withSuffix("_axolotl_bucket"));
		ModelManager modelManager = minecraft.getItemRenderer().getItemModelShaper().getModelManager();
		BakedModel model = modelManager.getModel(modelLocation);
		if (model != modelManager.getMissingModel()) cir.setReturnValue(model);
	}
	*///?}
}
