// Copyright (c) 2025 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without any implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl.mixin.client;

import io.github.akashiikun.mavapi.api.v2.AxolotlVariant;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariants;
import io.github.akashiikun.mavapi.impl.extension.client.AxolotlRenderStateExtension;
//? if >=1.21.2 {
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
//?} else {
/*import io.github.akashiikun.mavapi.impl.extension.AxolotlExtension;
*///?}
import net.minecraft.client.renderer.entity.AxolotlRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AxolotlRenderer.class)
public class AxolotlRendererMixin {
	/**
	 * @author Jab125
	 * @reason There's no keeping compat here, this keeps our intentions clear.
	 */
	//? if >=1.21.2 {
	@Overwrite
	public Identifier getTextureLocation(AxolotlRenderState axolotlRenderState) {
		return ((AxolotlRenderStateExtension) axolotlRenderState).mavapi$getVariant() == null ? MissingTextureAtlasSprite.getLocation() : getAxolotlTextureFromVariant(((AxolotlRenderStateExtension) axolotlRenderState).mavapi$getVariant(), axolotlRenderState.isBaby);
	}
	//?} else {
	/*@Overwrite
	public Identifier getTextureLocation(Axolotl axolotl) {
		// No render state at 1.21.1: the renderer is handed the entity itself.
		AxolotlVariant variant = ((AxolotlExtension) axolotl).mavapi$getVariant().value();
		return variant == null ? MissingTextureAtlasSprite.getLocation() : getAxolotlTextureFromVariant(variant, axolotl.isBaby());
	}
	*///?}

	// texturePath(boolean) is the shape every version agrees on — assetInfo()/babyTexture() only exist
	// from 1.21.5/26.1 up, so the helper goes through it instead of reaching for those.
	@Unique
	private Identifier getAxolotlTextureFromVariant(AxolotlVariant axolotlVariant, boolean isBaby) {
		return axolotlVariant.texturePath(isBaby);
	}

	//? if >=1.21.2 {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/axolotl/Axolotl;Lnet/minecraft/client/renderer/entity/state/AxolotlRenderState;F)V", at = @At("RETURN"))
	void mavapi$extractRenderState(Axolotl entity, AxolotlRenderState state, float f, CallbackInfo ci) {
		((AxolotlRenderStateExtension) state).mavapi$setVariant(AxolotlVariants.getVariant(entity).value());
	}
	//?}
}
