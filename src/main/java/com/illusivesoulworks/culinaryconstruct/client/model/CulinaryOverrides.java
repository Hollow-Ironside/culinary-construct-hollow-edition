/*
 * Copyright (C) 2018-2022 Illusive Soulworks
 * Ported to Minecraft 1.21.1 NeoForge by Hollow (2026)
 *
 * Culinary Construct is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * Culinary Construct is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Culinary Construct.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.illusivesoulworks.culinaryconstruct.client.model;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.illusivesoulworks.culinaryconstruct.CulinaryConstructConstants;
import com.illusivesoulworks.culinaryconstruct.common.util.CulinaryFoodData;
import com.illusivesoulworks.culinaryconstruct.common.util.CulinaryNBT;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;

public abstract class CulinaryOverrides<T extends IUnbakedGeometry<T>> extends ItemOverrides {

  protected final T model;
  protected final ModelBaker baker;
  protected final IGeometryBakingContext context;
  protected final Function<Material, TextureAtlasSprite> spriteGetter;
  protected final ModelState modelState;

  private final Cache<CacheKey, BakedModel> bakedModelCache =
      CacheBuilder.newBuilder().maximumSize(1000).expireAfterWrite(5, TimeUnit.MINUTES).build();

  public CulinaryOverrides(T model, IGeometryBakingContext context, ModelBaker baker,
                           Function<Material, TextureAtlasSprite> spriteGetter,
                           ModelState modelState) {
    super();
    this.model = model;
    this.context = context;
    this.baker = baker;
    this.spriteGetter = spriteGetter;
    this.modelState = modelState;
  }

  @Nonnull
  @Override
  public BakedModel resolve(@Nonnull BakedModel originalModel, @Nonnull ItemStack stack,
                            @Nullable ClientLevel level, @Nullable LivingEntity entity, int pSeed) {
    CulinaryFoodData data = CulinaryNBT.getData(stack);
    BakedModel output = originalModel;

    if (!data.isEmpty()) {
      CacheKey key = new CacheKey(originalModel, data);
      try {
        output = bakedModelCache.get(key, () -> getBakedModel(originalModel, stack, level, entity));
      } catch (ExecutionException e) {
        CulinaryConstructConstants.LOG.error("Error baking model!", e);
      }
    }
    return output;
  }

  protected abstract BakedModel getBakedModel(BakedModel originalModel, ItemStack stack,
                                              @Nullable Level world, @Nullable LivingEntity entity);

  public static class CacheKey {

    final BakedModel parent;
    final CulinaryFoodData data;

    public CacheKey(BakedModel parent, CulinaryFoodData data) {
      this.parent = parent;
      this.data = data;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (o == null || getClass() != o.getClass()) {
        return false;
      }
      CacheKey cacheKey = (CacheKey) o;
      return this.parent == cacheKey.parent && Objects.equals(this.data, cacheKey.data);
    }

    @Override
    public int hashCode() {
      int result = this.parent != null ? this.parent.hashCode() : 0;
      result = 31 * result + (this.data != null ? this.data.hashCode() : 0);
      return result;
    }
  }
}
