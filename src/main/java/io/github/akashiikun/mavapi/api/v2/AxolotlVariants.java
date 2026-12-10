// Copyright (c) 2025-2026 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.api.v2;

import io.github.akashiikun.mavapi.impl.AxolotlVariantKeyResolver;
import io.github.akashiikun.mavapi.impl.extension.AxolotlExtension;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@SuppressWarnings("NullableProblems")
public class AxolotlVariants {
    public static final ResourceKey<AxolotlVariant> LUCY = createKey(Identifier.withDefaultNamespace("lucy"));
    public static final ResourceKey<AxolotlVariant> WILD = createKey(Identifier.withDefaultNamespace("wild"));
    public static final ResourceKey<AxolotlVariant> GOLD = createKey(Identifier.withDefaultNamespace("gold"));
	public static final ResourceKey<AxolotlVariant> CYAN = createKey(Identifier.withDefaultNamespace("cyan"));
	public static final ResourceKey<AxolotlVariant> BLUE = createKey(Identifier.withDefaultNamespace("blue"));
	public static final ResourceKey<AxolotlVariant> DEFAULT = LUCY;

	// Vanilla's Axolotl#saveToBucketTag writes the variant as the enum id (TAG_Int "Variant"). Indexing by
	// id replaces Axolotl.Variant.byId + the fromVanilla switch with one lookup, and clamps an out-of-range
	// id to the default instead of throwing. A List rather than an array because ResourceKey is generic.
	private static final List<ResourceKey<AxolotlVariant>> BY_VANILLA_ID = List.of(LUCY, WILD, GOLD, CYAN, BLUE);

	public static ResourceKey<AxolotlVariant> keyByVanillaId(int id) {
		return id >= 0 && id < BY_VANILLA_ID.size() ? BY_VANILLA_ID.get(id) : DEFAULT;
	}

    private static ResourceKey<AxolotlVariant> createKey(Identifier identifier) {
        return ResourceKey.create(MavApiRegistries.AXOLOTL_VARIANT, identifier);
    }

	public static Holder<AxolotlVariant> getCommonSpawnVariant(RegistryAccess registryAccess, RandomSource random) {
		return getSpawnVariant(registryAccess, random, true);
	}

	public static Holder<AxolotlVariant> getRareSpawnVariant(RegistryAccess registryAccess, RandomSource random) {
		return getSpawnVariant(registryAccess, random, false);
	}

	private static Holder<AxolotlVariant> getSpawnVariant(RegistryAccess registryAccess, RandomSource random, boolean common) {
		//? if >=1.21.5 {
		//noinspection unchecked
		Holder<AxolotlVariant>[] array = registryAccess.lookupOrThrow(MavApiRegistries.AXOLOTL_VARIANT).entrySet().stream().filter(variant -> common != variant.getValue().rare()).map(a -> registryAccess.getOrThrow(a.getKey())).toArray(Holder.Reference[]::new);
		if (false) for (Map.Entry<ResourceKey<AxolotlVariant>, AxolotlVariant> resourceKeyAxolotlVariantEntry : registryAccess.lookupOrThrow(MavApiRegistries.AXOLOTL_VARIANT).entrySet()) {
			System.err.println(resourceKeyAxolotlVariantEntry);
		}
		return Util.getRandom(array, random);
		//?} else {
		/*// No entrySet() on HolderLookup.RegistryLookup at 1.21.1, and no spawn-condition selectors to
		// consult either — the common/rare pick is just the rare flag.
		List<Holder.Reference<AxolotlVariant>> variants = registryAccess.lookupOrThrow(MavApiRegistries.AXOLOTL_VARIANT)
				.listElements()
				.filter(variant -> common != variant.value().rare())
				.toList();
		return Util.getRandom(variants, random);
		*///?}
	}

	public static ResourceKey<AxolotlVariant> fromVanilla(Axolotl.Variant variant) {
		return switch (variant) {
			case LUCY -> LUCY;
			case GOLD -> GOLD;
			case WILD -> WILD;
			case CYAN -> CYAN;
			case BLUE -> BLUE;
		};
	}

	// RegistryAccess has no get(ResourceKey) at 1.21.1, so this goes through the lookup there.
	public static Optional<Holder.Reference<AxolotlVariant>> get(HolderLookup.Provider lookup, ResourceKey<AxolotlVariant> key) {
		//? if >=1.21.5 {
        return (Optional<Holder.Reference<AxolotlVariant>>) lookup.lookupOrThrow(MavApiRegistries.AXOLOTL_VARIANT).get(key);
		//?} else {
		/*return lookup.lookupOrThrow(MavApiRegistries.AXOLOTL_VARIANT).get(key);
		*///?}
	}

	public static void setVariant(Axolotl axolotl, Holder<AxolotlVariant> variantHolder) {
		((AxolotlExtension) axolotl).mavapi$setVariant(variantHolder);
	}

	public static Holder<AxolotlVariant> getVariant(Axolotl axolotl) {
		return ((AxolotlExtension) axolotl).mavapi$getVariant();
	}

	// Works on every version: HolderLookup.RegistryLookup has both get(ResourceKey) and listElements().
	public static Holder<AxolotlVariant> getDefaultOrAny(HolderLookup.Provider lookup, ResourceKey<AxolotlVariant> fallback) {
		HolderLookup.RegistryLookup<AxolotlVariant> registry = lookup.lookupOrThrow(MavApiRegistries.AXOLOTL_VARIANT);
		return registry.get(fallback).orElseGet(() -> registry.listElements().findFirst().orElseThrow());
	}

	//? if >=1.21.5 {
	public static Optional<? extends Holder<AxolotlVariant>> getBucketVariant(RegistryAccess access, DataComponentGetter dataComponentGetter) {
		{
			Axolotl.Variant variant = dataComponentGetter.get(DataComponents.AXOLOTL_VARIANT);
			if (variant != null) return access.get(fromVanilla(variant));
		}
		{
			Holder<AxolotlVariant> variant = dataComponentGetter.get(MavApiDataComponents.AXOLOTL_VARIANT);
			if (variant != null) return Optional.of(variant);
		}
		// A bucket captured on 1.21.1 still carries the variant as the minecraft:bucket_entity_data
		// component; only the read path used to look at components. This is reached only when both variant
		// components are absent, so a stack that already carries one pays nothing here.
		CustomData bucketData = dataComponentGetter.get(DataComponents.BUCKET_ENTITY_DATA);
		if (bucketData == null) return Optional.empty();
		return AxolotlVariantKeyResolver.resolve(bucketData.copyTag()).flatMap(key -> get(access, key));
	}

	// Extended to include the legacy source, otherwise ItemModelResolverMixin's gate never reaches the
	// fallback in getBucketVariant. The name still says "component", which is accurate: the legacy value is
	// itself a component, just not a variant one.
	public static boolean hasAxolotlVariantComponent(DataComponentGetter dataComponentGetter) {
		if (dataComponentGetter.get(DataComponents.AXOLOTL_VARIANT) != null) return true;
		if (dataComponentGetter.get(MavApiDataComponents.AXOLOTL_VARIANT) != null) return true;
		CustomData bucketData = dataComponentGetter.get(DataComponents.BUCKET_ENTITY_DATA);
		return bucketData != null && AxolotlVariantKeyResolver.resolve(bucketData.copyTag()).isPresent();
	}
	//?} else {
	/*// No data components for the variant at 1.21.1: a bucket carries it as NBT under
	// DataComponents.BUCKET_ENTITY_DATA, written by Axolotl#saveToBucketTag.
	public static Optional<Holder.Reference<AxolotlVariant>> readVariant(HolderLookup.Provider lookup, CompoundTag input) {
		return AxolotlVariantKeyResolver.nameKey(input).flatMap(key -> get(lookup, key));
	}

	// VariantUtils.writeVariant is 1.21.5+; here the variant is written as a plain String key.
	public static void writeVariant(CompoundTag output, Holder<AxolotlVariant> holder) {
		output.putString("variant", holder.unwrapKey().orElseThrow().location().toString());
	}
	*///?}
}
