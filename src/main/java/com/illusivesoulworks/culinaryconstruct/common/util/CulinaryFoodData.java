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

package com.illusivesoulworks.culinaryconstruct.common.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public final class CulinaryFoodData {

  public static final CulinaryFoodData EMPTY = new CulinaryFoodData(
      ItemStack.EMPTY,
      Collections.emptyList(),
      0,
      0.0F,
      0,
      0,
      Optional.empty(),
      Collections.emptyList(),
      0,
      1
  );

  public static final Codec<CulinaryFoodData> CODEC = RecordCodecBuilder.create(instance ->
      instance.group(
          ItemStack.OPTIONAL_CODEC.optionalFieldOf("base", ItemStack.EMPTY)
              .forGetter(CulinaryFoodData::base),
          ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("ingredients", Collections.emptyList())
              .forGetter(CulinaryFoodData::ingredients),
          Codec.INT.optionalFieldOf("food", 0).forGetter(CulinaryFoodData::food),
          Codec.FLOAT.optionalFieldOf("saturation", 0.0F).forGetter(CulinaryFoodData::saturation),
          Codec.INT.optionalFieldOf("size", 0).forGetter(CulinaryFoodData::size),
          Codec.INT.optionalFieldOf("quality", 0).forGetter(CulinaryFoodData::quality),
          Codec.INT.listOf().optionalFieldOf("liquids").forGetter(CulinaryFoodData::liquids),
          ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("solids", Collections.emptyList())
              .forGetter(CulinaryFoodData::solids),
          Codec.INT.optionalFieldOf("solids_size", 0).forGetter(CulinaryFoodData::solidsSize),
          Codec.INT.optionalFieldOf("original_count", 1).forGetter(CulinaryFoodData::originalCount)
      ).apply(instance, CulinaryFoodData::new)
  );

  public static final StreamCodec<RegistryFriendlyByteBuf, CulinaryFoodData> STREAM_CODEC =
      StreamCodec.of(CulinaryFoodData::encode, CulinaryFoodData::decode);

  private static void encode(RegistryFriendlyByteBuf buf, CulinaryFoodData data) {
    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, data.base);
    ItemStack.OPTIONAL_LIST_STREAM_CODEC.encode(buf, data.ingredients);
    buf.writeVarInt(data.food);
    buf.writeFloat(data.saturation);
    buf.writeVarInt(data.size);
    buf.writeVarInt(data.quality);
    ByteBufCodecs.optional(ByteBufCodecs.INT.apply(ByteBufCodecs.list())).encode(buf, data.liquids);
    ItemStack.OPTIONAL_LIST_STREAM_CODEC.encode(buf, data.solids);
    buf.writeVarInt(data.solidsSize);
    buf.writeVarInt(data.originalCount);
  }

  private static CulinaryFoodData decode(RegistryFriendlyByteBuf buf) {
    ItemStack base = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
    List<ItemStack> ingredients = ItemStack.OPTIONAL_LIST_STREAM_CODEC.decode(buf);
    int food = buf.readVarInt();
    float saturation = buf.readFloat();
    int size = buf.readVarInt();
    int quality = buf.readVarInt();
    Optional<List<Integer>> liquids =
        ByteBufCodecs.optional(ByteBufCodecs.INT.apply(ByteBufCodecs.list())).decode(buf);
    List<ItemStack> solids = ItemStack.OPTIONAL_LIST_STREAM_CODEC.decode(buf);
    int solidsSize = buf.readVarInt();
    int originalCount = buf.readVarInt();
    return new CulinaryFoodData(base, ingredients, food, saturation, size, quality, liquids,
        solids, solidsSize, originalCount);
  }

  private final ItemStack base;
  private final List<ItemStack> ingredients;
  private final int food;
  private final float saturation;
  private final int size;
  private final int quality;
  private final Optional<List<Integer>> liquids;
  private final List<ItemStack> solids;
  private final int solidsSize;
  private final int originalCount;

  public CulinaryFoodData(ItemStack base, List<ItemStack> ingredients, int food, float saturation,
                          int size, int quality, Optional<List<Integer>> liquids,
                          List<ItemStack> solids, int solidsSize, int originalCount) {
    this.base = base.copy();
    this.ingredients = copyList(ingredients);
    this.food = food;
    this.saturation = saturation;
    this.size = size;
    this.quality = quality;
    this.liquids = liquids.map(l -> Collections.unmodifiableList(new ArrayList<>(l)));
    this.solids = copyList(solids);
    this.solidsSize = solidsSize;
    this.originalCount = originalCount;
  }

  private static List<ItemStack> copyList(List<ItemStack> list) {
    if (list.isEmpty()) {
      return Collections.emptyList();
    }
    List<ItemStack> copy = new ArrayList<>(list.size());
    for (ItemStack s : list) {
      copy.add(s.copy());
    }
    return Collections.unmodifiableList(copy);
  }

  public ItemStack base() {
    return this.base.copy();
  }

  public List<ItemStack> ingredients() {
    return copyList(this.ingredients);
  }

  public int food() {
    return this.food;
  }

  public float saturation() {
    return this.saturation;
  }

  public int size() {
    return this.size;
  }

  public int quality() {
    return this.quality;
  }

  public Optional<List<Integer>> liquids() {
    return this.liquids;
  }

  public List<ItemStack> solids() {
    return copyList(this.solids);
  }

  public int solidsSize() {
    return this.solidsSize;
  }

  public int originalCount() {
    return this.originalCount;
  }

  public boolean isEmpty() {
    return this.size == 0 && this.food == 0 && this.base.isEmpty() && this.ingredients.isEmpty();
  }

  public CulinaryFoodData withBase(ItemStack newBase) {
    return new CulinaryFoodData(newBase, this.ingredients, this.food, this.saturation, this.size,
        this.quality, this.liquids, this.solids, this.solidsSize, this.originalCount);
  }

  public CulinaryFoodData withIngredients(List<ItemStack> newIngredients) {
    return new CulinaryFoodData(this.base, newIngredients, this.food, this.saturation, this.size,
        this.quality, this.liquids, this.solids, this.solidsSize, this.originalCount);
  }

  public CulinaryFoodData withFood(int newFood) {
    return new CulinaryFoodData(this.base, this.ingredients, newFood, this.saturation, this.size,
        this.quality, this.liquids, this.solids, this.solidsSize, this.originalCount);
  }

  public CulinaryFoodData withSaturation(float newSaturation) {
    return new CulinaryFoodData(this.base, this.ingredients, this.food, newSaturation, this.size,
        this.quality, this.liquids, this.solids, this.solidsSize, this.originalCount);
  }

  public CulinaryFoodData withSize(int newSize) {
    return new CulinaryFoodData(this.base, this.ingredients, this.food, this.saturation, newSize,
        this.quality, this.liquids, this.solids, this.solidsSize, this.originalCount);
  }

  public CulinaryFoodData withQuality(int newQuality) {
    return new CulinaryFoodData(this.base, this.ingredients, this.food, this.saturation, this.size,
        newQuality, this.liquids, this.solids, this.solidsSize, this.originalCount);
  }

  public CulinaryFoodData withLiquids(List<Integer> newLiquids) {
    return new CulinaryFoodData(this.base, this.ingredients, this.food, this.saturation, this.size,
        this.quality, Optional.ofNullable(newLiquids), this.solids, this.solidsSize,
        this.originalCount);
  }

  public CulinaryFoodData withSolids(List<ItemStack> newSolids) {
    return new CulinaryFoodData(this.base, this.ingredients, this.food, this.saturation, this.size,
        this.quality, this.liquids, newSolids, this.solidsSize, this.originalCount);
  }

  public CulinaryFoodData withSolidsSize(int newSolidsSize) {
    return new CulinaryFoodData(this.base, this.ingredients, this.food, this.saturation, this.size,
        this.quality, this.liquids, this.solids, newSolidsSize, this.originalCount);
  }

  public CulinaryFoodData withOriginalCount(int newCount) {
    return new CulinaryFoodData(this.base, this.ingredients, this.food, this.saturation, this.size,
        this.quality, this.liquids, this.solids, this.solidsSize, newCount);
  }

  private static boolean listsMatch(List<ItemStack> a, List<ItemStack> b) {
    if (a.size() != b.size()) {
      return false;
    }
    for (int i = 0; i < a.size(); i++) {
      if (!ItemStack.matches(a.get(i), b.get(i))) {
        return false;
      }
    }
    return true;
  }

  private static int hashList(List<ItemStack> list) {
    int h = 1;
    for (ItemStack s : list) {
      h = 31 * h + ItemStack.hashItemAndComponents(s);
    }
    return h;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof CulinaryFoodData that)) {
      return false;
    }
    return this.food == that.food
        && Float.compare(this.saturation, that.saturation) == 0
        && this.size == that.size
        && this.quality == that.quality
        && this.solidsSize == that.solidsSize
        && this.originalCount == that.originalCount
        && ItemStack.matches(this.base, that.base)
        && listsMatch(this.ingredients, that.ingredients)
        && Objects.equals(this.liquids, that.liquids)
        && listsMatch(this.solids, that.solids);
  }

  @Override
  public int hashCode() {
    int result = ItemStack.hashItemAndComponents(this.base);
    result = 31 * result + hashList(this.ingredients);
    result = 31 * result + this.food;
    result = 31 * result + Float.hashCode(this.saturation);
    result = 31 * result + this.size;
    result = 31 * result + this.quality;
    result = 31 * result + Objects.hashCode(this.liquids);
    result = 31 * result + hashList(this.solids);
    result = 31 * result + this.solidsSize;
    result = 31 * result + this.originalCount;
    return result;
  }
}
