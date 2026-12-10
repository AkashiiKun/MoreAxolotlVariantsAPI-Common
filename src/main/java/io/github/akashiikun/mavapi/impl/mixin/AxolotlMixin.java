// Copyright (c) 2025 Jab125. All rights reserved.
// This file is part of More Axolotl Variants API.
// More Axolotl Variants API is free software: you can redistribute it and/or modify it under the terms of the GNU Lesser General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
// More Axolotl Variants API distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
// You should have received a copy of the GNU Lesser General Public License along with More Axolotl Variants API. If not, see <https://www.gnu.org/licenses/>.
package io.github.akashiikun.mavapi.impl.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariant;
import io.github.akashiikun.mavapi.api.v2.AxolotlVariants;
import io.github.akashiikun.mavapi.api.v2.MavApiAxolotlGroupData;
import io.github.akashiikun.mavapi.api.v2.MavApiDataComponents;
import io.github.akashiikun.mavapi.api.v2.MavApiRegistries;
import io.github.akashiikun.mavapi.impl.extension.AxolotlExtension;
import io.github.akashiikun.mavapi.impl.extension.AxolotlGroupDataExtension;
import io.github.akashiikun.mavapi.impl.init.ModEntityDataSerializers;
import net.minecraft.core.Holder;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
//?}
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
//? if >=1.21.5 {
import net.minecraft.world.entity.variant.VariantUtils;
//?}
import net.minecraft.world.item.ItemStack;
//? if <1.21.5 {
/*import net.minecraft.world.item.component.CustomData;
*///?}
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}

import java.util.Optional;

@SuppressWarnings("NullableProblems")
@Mixin(Axolotl.class)
public abstract class AxolotlMixin extends LivingEntity implements AxolotlExtension {
	@Shadow
	private static native boolean useRareVariant(RandomSource random);

	@Unique
	private static @Final @Mutable EntityDataAccessor<Holder<AxolotlVariant>> DATA_VARIANT_ID;

	protected AxolotlMixin(EntityType<? extends LivingEntity> entityType, Level level) {
		super(entityType, level);
	}

	// Since initialization order matters, we make sure we always get the same numerical id by replacing Axolotl.DATA_VARIANT with our DATA_VARIANT_ID
	@SuppressWarnings("WrongEntityDataParameterClass")
	@WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/syncher/SynchedEntityData;defineId(Ljava/lang/Class;Lnet/minecraft/network/syncher/EntityDataSerializer;)Lnet/minecraft/network/syncher/EntityDataAccessor;"))
	private static <T> EntityDataAccessor<T> mavapi$clinit(Class<? extends SyncedDataHolder> clazz, EntityDataSerializer<T> serializer, Operation<EntityDataAccessor<T>> original) {
		if (serializer == EntityDataSerializers.INT) {
			DATA_VARIANT_ID = SynchedEntityData.defineId(Axolotl.class, ModEntityDataSerializers.AXOLOTL_VARIANT);
			return null;
		}
		return original.call(clazz, serializer);
	}

	// replace DATA_VARIANT with DATA_VARIANT_ID
	@Redirect(method = "defineSynchedData", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/syncher/SynchedEntityData$Builder;define(Lnet/minecraft/network/syncher/EntityDataAccessor;Ljava/lang/Object;)Lnet/minecraft/network/syncher/SynchedEntityData$Builder;", ordinal = 0))
	<T> SynchedEntityData.Builder mavapi$defineSynchedData(SynchedEntityData.Builder builder, EntityDataAccessor<T> accessor, T value) {
		// getDefaultOrAny works on every version, so this no longer needs a VariantUtils branch.
		return builder.define(DATA_VARIANT_ID, AxolotlVariants.getDefaultOrAny(this.registryAccess(), AxolotlVariants.LUCY));
	}

	//? if >=1.21.5 {
	@Redirect(method = "addAdditionalSaveData", at = @At(value = "INVOKE", target = /*? if >=1.21.6 {*/"Lnet/minecraft/world/level/storage/ValueOutput;store(Ljava/lang/String;Lcom/mojang/serialization/Codec;Ljava/lang/Object;)V"/*?} else {*//*"Lnet/minecraft/nbt/CompoundTag;store(Ljava/lang/String;Lcom/mojang/serialization/Codec;Ljava/lang/Object;)V"*//*?}*/)) // watch this just incase mojang adds more
	<T> void mavapi$addAdditionalSaveData(/*? if >=1.21.6 {*/ValueOutput/*?} else {*//*CompoundTag*//*?}*/ output, String string, Codec<T> tCodec, T t) {
		VariantUtils.writeVariant(output, this.mavapi$getVariant());
	}
	//?} else {
	/*@Redirect(method = "addAdditionalSaveData", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;putInt(Ljava/lang/String;I)V"))
	// Redirect handler for 1.21.1. Vanilla writes the variant as an int (Variant.getId()), not through a
	// Codec, so the redirect targets putInt: there is no store(String, Codec) on CompoundTag at this version,
	// and only one putInt call site in this method.
	void mavapi$addAdditionalSaveData(CompoundTag output, String key, int value) {
		AxolotlVariants.writeVariant(output, this.mavapi$getVariant());
	}
	*///?}

	// make vanilla getVariant always return the default.
	@Inject(method = "getVariant", at = @At("HEAD"), cancellable = true)
	void mavapi$getVariant(CallbackInfoReturnable<Axolotl.Variant> cir) {
		//? if >=1.21.5 {
		cir.setReturnValue(Axolotl.Variant.DEFAULT);
		//?} else {
		/*// Axolotl.Variant is an enum at 1.21.1 and has no DEFAULT constant.
		cir.setReturnValue(Axolotl.Variant.LUCY);
		*///?}
	}

	// make vanilla setVariant set the mavapi variant if possible. vanilla setVariant should only be called in mods without mavapi compatibility.
	@Inject(method = "setVariant", at = @At("HEAD"), cancellable = true)
	void mavapi$setVariant(Axolotl.Variant variant, CallbackInfo ci) {
		AxolotlVariants.get(this.registryAccess(), AxolotlVariants.fromVanilla(variant)).ifPresent(this::mavapi$setVariant);
		ci.cancel();
	}

	// Use mavapi's AxolotlVariant instead
	@Redirect(method = "finalizeSpawn", at = @At(value = "NEW", target = "net/minecraft/world/entity/animal/axolotl/Axolotl$AxolotlGroupData"))
	Axolotl.AxolotlGroupData mavapi$finalizeSpawn(Axolotl.Variant[] types) {
		return MavApiAxolotlGroupData.create(AxolotlVariants.getCommonSpawnVariant(registryAccess(), random), AxolotlVariants.getCommonSpawnVariant(registryAccess(), random));
	}

	// done so a call isn't wasted, also AxolotlGroupData#getVariant() throws an exception when used.
	@Redirect(method = "finalizeSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/axolotl/Axolotl$AxolotlGroupData;getVariant(Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/entity/animal/axolotl/Axolotl$Variant;"))
	Axolotl.Variant mavapi$finalizeSpawn(Axolotl.AxolotlGroupData instance, RandomSource random) {
		return null;
	}

	// Use mavapi's AxolotlVariant instead
	@Redirect(method = "finalizeSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/axolotl/Axolotl;setVariant(Lnet/minecraft/world/entity/animal/axolotl/Axolotl$Variant;)V"))
	void mavapi$finalizeSpawn(Axolotl instance, Axolotl.Variant variant, @Local(argsOnly = true) SpawnGroupData data) {
		AxolotlVariants.setVariant(instance, MavApiAxolotlGroupData.getVariant((Axolotl.AxolotlGroupData) data, random));
	}

	// Read mavapi's variant, not vanilla's "Variant"
	@Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
	void mavapi$readAdditionalSaveData(/*? if >=1.21.6 {*/ValueInput/*?} else {*//*CompoundTag*//*?}*/ input, CallbackInfo ci) {
		if (!readLegacyVariant(input)) {
			//? if >=1.21.5 {
			VariantUtils.readVariant(input, MavApiRegistries.AXOLOTL_VARIANT).ifPresent(this::mavapi$setVariant);
			//?} else {
			/*AxolotlVariants.readVariant(this.registryAccess(), (CompoundTag) input).ifPresent(this::mavapi$setVariant);
			*///?}
		}
	}

	// Read vanilla's "Variant", as well as mavapi's v1 "Variant"
	@Unique
	private boolean readLegacyVariant(/*? if >=1.21.6 {*/ValueInput/*?} else {*//*CompoundTag*//*?}*/ input) {
		//? if >=1.21.5 {
		Axolotl.Variant legacyVariant = input.read("Variant", Axolotl.Variant.CODEC).orElse(null);
		// Handle vanilla's variant
		if (legacyVariant != null) {
			AxolotlVariants.get(this.registryAccess(), AxolotlVariants.fromVanilla(legacyVariant)).ifPresent(this::mavapi$setVariant);
			return true; // even if this fails to set, there's a Variant so "variant" shouldn't be used.
		}
		Identifier mavApiV1Variant = input.read("Variant", Identifier.CODEC).orElse(null);
		// Handle mavapi v1's variant
		if (mavApiV1Variant != null) {
			AxolotlVariants.get(this.registryAccess(), ResourceKey.create(MavApiRegistries.AXOLOTL_VARIANT, mavApiV1Variant)).ifPresent(this::mavapi$setVariant);
			return true; // even if this fails to set, there's a Variant so "variant" shouldn't be used.
		}
		return false;
		//?} else {
		/*// CompoundTag has no read(String, Codec) at 1.21.1, so the two legacy shapes are told apart by
		// tag type: vanilla writes TAG_Int, mavapi v1 wrote TAG_String.
		CompoundTag tag = (CompoundTag) input;
		if (!tag.contains("Variant")) return false;

		if (tag.contains("Variant", 3)) {
			AxolotlVariants.get(this.registryAccess(), AxolotlVariants.fromVanilla(Axolotl.Variant.byId(tag.getInt("Variant"))))
					.ifPresent(this::mavapi$setVariant);
			return true;
		}

		if (tag.contains("Variant", 2)) { // TAG_String — mavapi v1, or a vanilla enum name
			String legacy = tag.getString("Variant");
			if (legacy.indexOf(':') >= 0) {
				AxolotlVariants.get(this.registryAccess(), ResourceKey.create(MavApiRegistries.AXOLOTL_VARIANT, Identifier.parse(legacy)))
						.ifPresent(this::mavapi$setVariant);
			} else {
				AxolotlVariants.get(this.registryAccess(), AxolotlVariants.fromVanilla(Axolotl.Variant.valueOf(legacy)))
						.ifPresent(this::mavapi$setVariant);
			}
			return true; // even if this fails to set, there's a Variant so "variant" shouldn't be used
		}

		return false;
		*///?}
	}

	//? if >=1.21.5 {
	@Inject(method = "get", at = @At("HEAD"), cancellable = true)
	<T> void mavapi$get(DataComponentType<? extends T> type, CallbackInfoReturnable<T> cir) {
		if (type == MavApiDataComponents.AXOLOTL_VARIANT) {
			cir.setReturnValue(castComponentValue(type, this.mavapi$getVariant()));
		}
	}

	@Inject(method = "applyImplicitComponents", at = @At("HEAD"))
	void mavapi$applyImplicitComponents(DataComponentGetter components, CallbackInfo ci) {
		this.applyImplicitComponentIfPresent(components, MavApiDataComponents.AXOLOTL_VARIANT);
	}

	@Inject(method = "applyImplicitComponent", at = @At("HEAD"), cancellable = true)
	<T> void mavapi$applyImplicitComponent(DataComponentType<T> type, T value, CallbackInfoReturnable<Boolean> cir) {
		if (type == MavApiDataComponents.AXOLOTL_VARIANT) {
			this.mavapi$setVariant(castComponentValue(MavApiDataComponents.AXOLOTL_VARIANT, value));
			cir.setReturnValue(true);
		}
	}
	//?}

	// Basically identical to vanilla's except that we are using mavapi's AxolotlVariant
	@Inject(method = "getBreedOffspring", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/axolotl/Axolotl;setPersistenceRequired()V"))
	void mavapi$getBreedOffspring(ServerLevel level, AgeableMob partner, CallbackInfoReturnable<AgeableMob> cir, @Local Axolotl baby) {
		Holder<AxolotlVariant> variant;
		if (useRareVariant(this.random)) {
			variant = AxolotlVariants.getRareSpawnVariant(registryAccess(), random);
		} else {
			variant = this.random.nextBoolean() ? this.mavapi$getVariant() : AxolotlVariants.getVariant((Axolotl) partner);
		}
		AxolotlVariants.setVariant(baby, variant);
	}

	// Use mavapi's component instead of vanilla's.
	//? if >=1.21.5 {
	@Redirect(method = "saveToBucketTag", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;copyFrom(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/core/component/DataComponentGetter;)V"))
	<T> void mavapi$saveToBucketTag(ItemStack instance, DataComponentType<T> type, DataComponentGetter source) {
		instance.copyFrom(MavApiDataComponents.AXOLOTL_VARIANT, source);
	}
	//?} else {
	/*// No ItemStack#copyFrom and no variant component at 1.21.1: the bucket carries the variant as NBT
	// under DataComponents.BUCKET_ENTITY_DATA. Vanilla's own lambda writes the enum id as an int under
	// "Variant"; we add the mavapi id as a String under "variant".
	@Inject(method = "saveToBucketTag", at = @At("RETURN"))
	void mavapi$saveToBucketTag(ItemStack stack, CallbackInfo ci) {
		CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, tag -> AxolotlVariants.writeVariant(tag, this.mavapi$getVariant()));
	}

	// Vanilla reads "Variant" as an int here; our String key wins when both are present.
	@Inject(method = "loadFromBucketTag", at = @At("RETURN"))
	void mavapi$loadFromBucketTag(CompoundTag input, CallbackInfo ci) {
		AxolotlVariants.readVariant(this.registryAccess(), input).ifPresent(this::mavapi$setVariant);
	}
	*///?}

	@Override
	public void mavapi$setVariant(Holder<AxolotlVariant> holder) {
		this.entityData.set(DATA_VARIANT_ID, holder);
	}

	@Override
	public Holder<AxolotlVariant> mavapi$getVariant() {
		return this.entityData.get(DATA_VARIANT_ID);
	}

	@Mixin(Axolotl.AxolotlGroupData.class)
	public static class AxolotlGroupDataMixin implements AxolotlGroupDataExtension {
		@Unique
		private @Mutable @Final Holder<AxolotlVariant>[] variants; // TODO holder?
		@Inject(method = "<init>", at = @At("CTOR_HEAD"))
		void mavapi$init(Axolotl.Variant[] types, CallbackInfo ci) {
			if (types != null) throw new AssertionError("Use MavApiAxolotlGroupData#create instead!");
		}

		@Override
		public void mavapi$setVariants(Holder<AxolotlVariant>[] variants) {
			this.variants = variants;
		}

		@Override
		public Holder<AxolotlVariant> mavapi$getVariant(RandomSource random) {
			return this.variants[random.nextInt(this.variants.length)];
		}
	}

	// Needed since they have clashing names
	@Mixin(Axolotl.AxolotlGroupData.class)
	public static class AxolotlGroupData2Mixin {
		/**
		 * @author Jab125
		 * @reason Make our intentions clear
		 */
		@Overwrite
		public Axolotl.Variant getVariant(RandomSource random) {
			throw new AssertionError("Use MavApiAxolotlGroupData#getVariant instead!");
		}
	}
}
