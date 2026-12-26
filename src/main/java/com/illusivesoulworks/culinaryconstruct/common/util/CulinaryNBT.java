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

import com.illusivesoulworks.culinaryconstruct.common.registry.CulinaryConstructRegistry;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public class CulinaryNBT {

  public static CulinaryFoodData getData(ItemStack stack) {
    return stack.getOrDefault(CulinaryConstructRegistry.FOOD_DATA.get(), CulinaryFoodData.EMPTY);
  }

  public static void setData(ItemStack stack, CulinaryFoodData data) {
    stack.set(CulinaryConstructRegistry.FOOD_DATA.get(), data);
  }

  public static ItemStack getBase(ItemStack stack) {
    return getData(stack).base();
  }

  public static int getQuality(ItemStack stack) {
    return getData(stack).quality();
  }

  public static int getSize(ItemStack stack) {
    return getData(stack).size();
  }

  public static int getFoodAmount(ItemStack stack) {
    return getData(stack).food();
  }

  public static float getSaturation(ItemStack stack) {
    return getData(stack).saturation();
  }

  public static NonNullList<ItemStack> getIngredientsList(ItemStack stack) {
    List<ItemStack> stored = getData(stack).ingredients();
    NonNullList<ItemStack> list = NonNullList.create();
    list.addAll(stored);
    return list;
  }

  @Nullable
  public static List<Integer> getLiquids(ItemStack stack) {
    return getData(stack).liquids().map(ArrayList::new).orElse(null);
  }

  public static int getSolidsSize(ItemStack stack) {
    return getData(stack).solidsSize();
  }

  public static NonNullList<ItemStack> getSolids(ItemStack stack) {
    List<ItemStack> stored = getData(stack).solids();
    NonNullList<ItemStack> list = NonNullList.create();
    list.addAll(stored);
    return list;
  }

  public static int getOriginalCount(ItemStack stack) {
    return getData(stack).originalCount();
  }

  public static void setBase(ItemStack stack, ItemStack base) {
    setData(stack, getData(stack).withBase(base));
  }

  public static void setQuality(ItemStack stack, int quality) {
    setData(stack, getData(stack).withQuality(quality));
  }

  public static void setSize(ItemStack stack, int size) {
    setData(stack, getData(stack).withSize(size));
  }

  public static void setFoodAmount(ItemStack stack, int food) {
    setData(stack, getData(stack).withFood(food));
  }

  public static void setSaturation(ItemStack stack, float saturation) {
    setData(stack, getData(stack).withSaturation(saturation));
  }

  public static void setIngredientsList(ItemStack stack, NonNullList<ItemStack> ingredients) {
    setData(stack, getData(stack).withIngredients(ingredients));
  }

  public static void setLiquids(ItemStack stack, List<Integer> liquids) {
    setData(stack, getData(stack).withLiquids(liquids));
  }

  public static void setSolidsSize(ItemStack stack, int size) {
    setData(stack, getData(stack).withSolidsSize(size));
  }

  public static void setSolids(ItemStack stack, NonNullList<ItemStack> solids) {
    setData(stack, getData(stack).withSolids(solids));
  }

  public static void setOriginalCount(ItemStack stack, int count) {
    setData(stack, getData(stack).withOriginalCount(count));
  }
}
