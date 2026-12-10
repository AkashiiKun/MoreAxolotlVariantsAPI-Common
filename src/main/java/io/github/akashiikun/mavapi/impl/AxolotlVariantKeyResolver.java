// Copyright (c) 2026 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl;

import io.github.akashiikun.mavapi.api.v2.AxolotlVariant;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariants;
import io.github.akashiikun.mavapi.api.v2.MavApiRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.IdentifierException;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;

public final class AxolotlVariantKeyResolver {
	private AxolotlVariantKeyResolver() {}

	public static Optional<ResourceKey<AxolotlVariant>> keyFromName(String name) {
		Identifier id;
		try {
			id = AxolotlMigrationsImpl.migrateIdentifier(name);
		} catch (IdentifierException e) {
			return Optional.empty();
		}
		return Optional.of(ResourceKey.create(MavApiRegistries.AXOLOTL_VARIANT, id));
	}

	public static ResourceKey<AxolotlVariant> keyFromInt(int id) {
		return AxolotlVariants.keyByVanillaId(id);
	}

	public static Optional<ResourceKey<AxolotlVariant>> nameKey(CompoundTag tag) {
		return name(tag).flatMap(AxolotlVariantKeyResolver::keyFromName);
	}

	public static Optional<ResourceKey<AxolotlVariant>> intKey(CompoundTag tag) {
		return id(tag).map(AxolotlVariantKeyResolver::keyFromInt);
	}

	public static Optional<ResourceKey<AxolotlVariant>> resolve(CompoundTag tag) {
		Optional<ResourceKey<AxolotlVariant>> key = nameKey(tag);
		return key.isPresent() ? key : intKey(tag);
	}

	//? if >=1.21.11 {
	private static Optional<String> name(CompoundTag tag) {
		return tag.getString("variant");
	}

	private static Optional<Integer> id(CompoundTag tag) {
		return tag.getInt("Variant");
	}
	//?} else {
	/*private static Optional<String> name(CompoundTag tag) {
		return tag.contains("variant", 8) ? Optional.of(tag.getString("variant")) : Optional.empty();
	}

	private static Optional<Integer> id(CompoundTag tag) {
		return tag.contains("Variant", 3) ? Optional.of(tag.getInt("Variant")) : Optional.empty();
	}
	*///?}
}
