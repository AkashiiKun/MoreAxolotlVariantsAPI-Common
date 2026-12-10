// Copyright (c) 2025 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without any implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl.mixin;

import com.mojang.serialization.Dynamic;
import io.github.akashiikun.mavapi.impl.AxolotlItemVariantComponentFixHelper;
//? if >=1.21.5 {
import net.minecraft.util.datafix.fixes.EntitySpawnerItemVariantComponentFix;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;

// The datafix only exists from 1.21.5 up (there is no variant data component to fix before that), and the
// mixin config cannot be conditional — Stonecutter copies resources verbatim — so the class stays listed for
// every version and is skipped at 1.21.1 by @Pseudo.
//? if >=1.21.5 {
@Mixin(EntitySpawnerItemVariantComponentFix.class)
//?} else {
/*@Pseudo @Mixin(targets = "net.minecraft.util.datafix.fixes.EntitySpawnerItemVariantComponentFix")
*///?}
public class EntitySpawnerItemVariantComponentFixMixin {
	/**
	 * @author Jab125
	 * @reason Makes our intentions clearer
	 */
	//? if >=1.21.5 {
	@Overwrite
	private static <T> Dynamic<T> fixAxolotlBucket(Dynamic<T> data, Dynamic<T> entityData) {
		return AxolotlItemVariantComponentFixHelper.fixAxolotlBucket(data, entityData);
	}
	//?}
}
