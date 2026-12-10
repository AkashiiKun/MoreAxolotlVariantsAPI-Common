// Copyright (c) 2025 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.api.v2;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if >=1.21.5 {
import net.minecraft.core.ClientAsset;
//?}
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//? if >=26.3 {
/*import net.minecraft.core.registries.codec.RegistryFixedCodec;
 *///?} else {
import net.minecraft.resources.RegistryFixedCodec;
//?}

//? if >=1.21.5 {
import net.minecraft.world.entity.variant.PriorityProvider;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.SpawnPrioritySelectors;

import java.util.List;

public record AxolotlVariant(ClientAsset/*? if >=1.21.9 {*/.ResourceTexture/*?}*/ assetInfo, /*? if >=26.1 {*//*ClientAsset.ResourceTexture babyTexture,*//*?}*/ SpawnPrioritySelectors spawnConditions, boolean rare) implements PriorityProvider<SpawnContext, SpawnCondition> {
	public static final Codec<AxolotlVariant> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ClientAsset/*? if >=1.21.9 {*/.ResourceTexture/*?}*/.DEFAULT_FIELD_CODEC.forGetter(AxolotlVariant::assetInfo), /*? if >=26.1 {*//*ClientAsset.ResourceTexture.CODEC.fieldOf("baby_asset_id").forGetter(AxolotlVariant::babyTexture),*//*?}*/ SpawnPrioritySelectors.CODEC.fieldOf("spawn_conditions").forGetter(AxolotlVariant::spawnConditions), Codec.BOOL.optionalFieldOf("rare", false).forGetter(AxolotlVariant::rare)).apply(instance, AxolotlVariant::new));
	// this is from the server to the client?
	public static final Codec<AxolotlVariant> NETWORK_CODEC = RecordCodecBuilder.create(instance -> instance.group(ClientAsset/*? if >=1.21.9 {*/.ResourceTexture/*?}*/.DEFAULT_FIELD_CODEC.forGetter(AxolotlVariant::assetInfo) /*? if >=26.1 {*//*,ClientAsset.ResourceTexture.CODEC.fieldOf("baby_asset_id").forGetter(AxolotlVariant::babyTexture)*//*?}*/).apply(instance, AxolotlVariant::new));
	//?} else {
/*public record AxolotlVariant(Identifier assetId, boolean rare) {
	// The datapack key names are the same at every version: resources are copied verbatim, so one JSON has
	// to parse at 1.21.1 and at 26.x. The value is the asset id, and the texture path is rebuilt in
	// texturePath() from it.
	public static final Codec<AxolotlVariant> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Identifier.CODEC.fieldOf("asset_id").forGetter(AxolotlVariant::assetId), Codec.BOOL.optionalFieldOf("rare", false).forGetter(AxolotlVariant::rare)).apply(instance, AxolotlVariant::new));
	// Identical to DIRECT_CODEC here: there are no spawn conditions to strip out of the network form.
	public static final Codec<AxolotlVariant> NETWORK_CODEC = DIRECT_CODEC;
*///?}

	public static final Codec<Holder<AxolotlVariant>> CODEC;
	public static final StreamCodec<RegistryFriendlyByteBuf, Holder<AxolotlVariant>> STREAM_CODEC;

	//? if >=1.21.5 {
	private AxolotlVariant(ClientAsset/*? if >=1.21.9 {*/.ResourceTexture/*?}*/ assetInfo /*? if >=26.1 {*//*, ClientAsset.ResourceTexture babyTexture*//*?}*/) {
		this(assetInfo, /*? if >=26.1 {*//*babyTexture, *//*?}*/ SpawnPrioritySelectors.EMPTY, false);
	}

	public List<PriorityProvider.Selector<SpawnContext, SpawnCondition>> selectors() {
		return this.spawnConditions.selectors();
	}
	//?} else {
/*private AxolotlVariant(Identifier assetId) {
	this(assetId, false);
}
*///?}

	// The only shape every version agrees on: given a baby flag, which texture to draw. Callers use this
	// instead of reaching for assetInfo()/babyTexture(), which only exist from 1.21.5 up.
	public Identifier texturePath(boolean baby) {
		//? if >=26.1 {
		/*return baby ? this.babyTexture().texturePath() : this.assetInfo().texturePath();
		*///?} else if >=1.21.5 {
		return this.assetInfo().texturePath();
		//?} else {
		/*// ClientAsset is gone at 1.21.1, so the path it would have produced is rebuilt here: the asset id
		// with "textures/" in front and ".png" on the end. The baby flag is ignored, because vanilla has no
		// baby axolotl textures at this version and the baby ids in the shipped datapack entries only resolve
		// from 1.21.5 up — using them here would render missing. A datapack that wants a baby look at 1.21.1
		// has to leave baby_asset_id out and point asset_id at the texture it ships.
		Identifier assetId = this.assetId;
		return Identifier.fromNamespaceAndPath(assetId.getNamespace(), "textures/" + assetId.getPath() + ".png");
		*///?}
	}

	static {
		CODEC = RegistryFixedCodec.create(MavApiRegistries.AXOLOTL_VARIANT);
		STREAM_CODEC = ByteBufCodecs.holderRegistry(MavApiRegistries.AXOLOTL_VARIANT);
	}
}
