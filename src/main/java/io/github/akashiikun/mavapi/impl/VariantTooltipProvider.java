// Copyright (c) 2025 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl;

import io.github.akashiikun.mavapi.api.v2.AxolotlVariant;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariants;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
//? if >=1.21.5 {
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
//? if >=26.2 {
import net.minecraft.locale.Language;
//?} else {
/*import net.minecraft.client.resources.language.I18n;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import org.jetbrains.annotations.Nullable;
//? if >=1.21.5 {
import org.jspecify.annotations.NonNull;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipProvider;
//?}

import java.util.Locale;
import java.util.Optional;
//? if >=1.21.5 {
import java.util.function.Consumer;
//?}
import java.util.function.Predicate;

//? if >=1.21.5 {
public final class VariantTooltipProvider implements TooltipProvider {
	private final @Nullable Holder<AxolotlVariant> variantHolder;
	private final boolean legacy;

	public VariantTooltipProvider(@org.jspecify.annotations.Nullable Holder<AxolotlVariant> variantHolder) {
		this.variantHolder = variantHolder;
		this.legacy = false;
	}

	public VariantTooltipProvider(@Nullable HolderLookup.Provider access, Axolotl.Variant legacyVariant) {
		this.variantHolder = access == null ? null : access.get(AxolotlVariants.fromVanilla(legacyVariant)).orElse(null);
		this.legacy = true;
	}

	@Override
	public void addToTooltip(Item.@NonNull TooltipContext context, @NonNull Consumer<Component> tooltipAdder, @NonNull TooltipFlag flag, DataComponentGetter componentGetter) {
		Optional<ResourceKey<AxolotlVariant>> axolotlVariantResourceKey = variantHolder == null ? Optional.empty() : variantHolder.unwrapKey();
		MutableComponent component;
		enum Age {
			ADULT("mavapi.bucket.translation.adult"),
			BABY("mavapi.bucket.translation.baby");

			private final String translationKey;

			Age(String translationKey) {
				this.translationKey = translationKey;
			}
		}
		CustomData customData = componentGetter.get(DataComponents.BUCKET_ENTITY_DATA);
		if (customData != null && axolotlVariantResourceKey.isPresent()) {
			Optional<Integer> ageInt = customData.copyTag().getInt("Age");
			Age age = ageInt.map(nbtAge -> nbtAge < 0 ? Age.BABY : Age.ADULT).orElse(Age.ADULT);
			Identifier id = MultiversionHelper.toIdentifier(axolotlVariantResourceKey.get());
			component = Component.translatable("mavapi.bucket.format",
					Component.translatable(age.translationKey),
					translateOrFormat(String.format("mavapi.variant.%s.%s", id.getNamespace(), id.getPath()), id.getPath()),
					translateOrFormat(String.format("mavapi.mod.%s", id.getNamespace()), id.getNamespace())
			);
		} else {
			component = Component.literal("missingno");
		}

		component.setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
		if (legacy) component.withStyle(style -> style.withItalic(true));
		tooltipAdder.accept(component);
	}

	private MutableComponent translateOrFormat(String translation, String toFormat) {
		MutableComponent component = Component.translatable(translation);
		//~ if >=26.2 'I18n.exists' -> 'Language.getInstance().has'
		if (!Language.getInstance().has(translation)) {
			component = Component.literal(formatName(toFormat));
		}
		return component;
	}

	private String formatName(String s) {
		s = s.replace("_", " ");
		s = String.valueOf(s.charAt(0)).toUpperCase(Locale.ROOT) + s.substring(1);
		return s;
	}
}
//?} else {
/*// Neither TooltipProvider nor TooltipDisplay exist at 1.21.1, so the tooltip is attached by injecting on
// MobBucketItem#appendHoverText (see client/mixin/MobBucketItemTooltipMixin). Only the text building stays
// here, in the common source set: the translation lookup arrives as a Predicate because I18n is client-only
// and this class must not import net.minecraft.client.*.
public final class VariantTooltipProvider {
	public static final String FORMAT_KEY = "mavapi.bucket.format";

	public enum Age {
		ADULT("mavapi.bucket.translation.adult"),
		BABY("mavapi.bucket.translation.baby");

		private final String translationKey;

		Age(String translationKey) {
			this.translationKey = translationKey;
		}

		public String translationKey() {
			return this.translationKey;
		}
	}

	private VariantTooltipProvider() {}

	// "Age" is written by vanilla's Axolotl#saveToBucketTag. Absent or >= 0 is adult; only a negative age
	// is a baby.
	public static Age age(CompoundTag tag) {
		return tag.contains("Age") && tag.getInt("Age") < 0 ? Age.BABY : Age.ADULT;
	}

	public static Component build(CompoundTag tag, ResourceKey<AxolotlVariant> key, boolean legacy, Predicate<String> hasTranslation) {
		Identifier id = MultiversionHelper.toIdentifier(key);

		MutableComponent component = Component.translatable(FORMAT_KEY,
				Component.translatable(age(tag).translationKey()),
				translateOrFormat("mavapi.variant." + id.getNamespace() + "." + id.getPath(), id.getPath(), hasTranslation),
				translateOrFormat("mavapi.mod." + id.getNamespace(), id.getNamespace(), hasTranslation));

		component.setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY));
		if (legacy) component.withStyle(style -> style.withItalic(true));

		return component;
	}

	public static MutableComponent translateOrFormat(String translationKey, String toFormat, Predicate<String> hasTranslation) {
		if (!hasTranslation.test(translationKey)) return Component.literal(formatName(toFormat));
		return Component.translatable(translationKey);
	}

	public static String formatName(String s) {
		s = s.replace("_", " ");
		return String.valueOf(s.charAt(0)).toUpperCase(Locale.ROOT) + s.substring(1);
	}
}
*///?}
