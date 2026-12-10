// Copyright (c) 2025 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl;

import com.mojang.serialization.Dynamic;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariant;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;

// This is the only place the mapping *writes* something: it converts a legacy bucket's variant into the
// mavapi component. The mapping itself lives in AxolotlVariantKeyResolver, so the int switch and the
// migrateName call here are gone - keyByVanillaId clamps an out-of-range id to lucy exactly as the old
// default arm did, and keyFromName is migrateName plus the key. Number first, then string, as before.
public class AxolotlItemVariantComponentFixHelper {
	public static <T> Dynamic<T> fixAxolotlBucket(Dynamic<T> data, Dynamic<T> entityData) {
		Optional<Number> number = entityData.get("Variant").asNumber().result();
		Optional<ResourceKey<AxolotlVariant>> key;
		if (number.isPresent()) {
			key = Optional.of(AxolotlVariantKeyResolver.keyFromInt(number.get().intValue()));
		} else {
			Optional<String> name = entityData.get("Variant").asString().result();
			if (name.isEmpty()) return data;
			key = AxolotlVariantKeyResolver.keyFromName(name.get());
			if (key.isEmpty()) return data;
		}
		// The identifier, not the key: ResourceKey.toString() is registryName + ":" + identifier, which would
		// write "mavapi:axolotl_variant:mavapi:wild". The component is decoded through RegistryFixedCodec on
		// the identifier codec, which cannot parse a string with two colons, so the component the DFU exists
		// to create would be dropped. MultiversionHelper covers the accessor, which is identifier() at
		// 1.21.11+ and location() at 1.21.1.
		return data.update("minecraft:bucket_entity_data", dynamic -> dynamic.remove("Variant"))
				.set("mavapi:axolotl/variant", data.createString(MultiversionHelper.toIdentifier(key.get()).toString()));
	}
}
