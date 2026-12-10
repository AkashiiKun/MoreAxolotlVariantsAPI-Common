// Copyright (c) 2025 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without any implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl.mixin.client;

import io.github.akashiikun.mavapi.api.v2.AxolotlVariant;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariants;
import io.github.akashiikun.mavapi.impl.AxolotlVariantKeyResolver;
import io.github.akashiikun.mavapi.impl.VariantTooltipProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
//? if >=26.2 {
/*import net.minecraft.locale.Language;
*///?} else {
import net.minecraft.client.resources.language.I18n;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;

@Mixin(MobBucketItem.class)
public class MobBucketItemTooltipMixin {
	//? if >=1.21.5 {
	//?} else {
	/*@Inject(method = "appendHoverText", at = @At("RETURN"))
	void mavapi$appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag, CallbackInfo ci) {
		CustomData customData = stack.get(DataComponents.BUCKET_ENTITY_DATA);
		if (customData == null) return;

		CompoundTag tag = customData.copyTag();
		Optional<ResourceKey<AxolotlVariant>> key = AxolotlVariantKeyResolver.nameKey(tag)
				.filter(k -> AxolotlVariants.get(context.registries(), k).isPresent());
		boolean legacy = key.isEmpty();

		if (legacy) {
			key = AxolotlVariantKeyResolver.intKey(tag).filter(k -> AxolotlVariants.get(context.registries(), k).isPresent());
			if (key.isEmpty()) return;
		}

		tooltip.add(VariantTooltipProvider.build(tag, key.get(), legacy, I18n::exists));
	}
	*///?}
}
