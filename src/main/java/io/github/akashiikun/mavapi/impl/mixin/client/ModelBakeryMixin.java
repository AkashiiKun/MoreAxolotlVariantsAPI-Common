// Copyright (c) 2026 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl.mixin.client;

import net.minecraft.client.resources.model.ModelBakery;
import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.2 {

//?} else {
/*import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.ModelIdentifier;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
*///?}

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
	//? if >=1.21.2 {
	
	//?} else {
	/*@Shadow @Final private Map<Identifier, BlockModel> modelResources;
	@Shadow private Map<ModelIdentifier, UnbakedModel> topLevelModels;
	@Shadow abstract UnbakedModel getModel(Identifier resourceLocation);

	@Inject(method = "bakeModels", at = @At("HEAD"))
	private void mavapi$registerVariantBucketModels(ModelBakery.TextureGetter textureGetter, CallbackInfo ci) {
		for (Map.Entry<Identifier, BlockModel> entry : this.modelResources.entrySet()) {
			Identifier file = entry.getKey();
			if (!file.getPath().startsWith("models/item/") || !file.getPath().endsWith("_axolotl_bucket.json")) continue;

			String name = file.getPath().substring("models/item/".length(), file.getPath().length() - ".json".length());

			Identifier modelId = Identifier.fromNamespaceAndPath(file.getNamespace(), "item/" + name);
			Identifier itemName = Identifier.fromNamespaceAndPath(file.getNamespace(), name);
			UnbakedModel model = this.getModel(modelId);
			model.resolveParents(this::getModel);
			this.topLevelModels.put(ModelIdentifier.inventory(itemName), model);
		}
	}
	*///?}
}
