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

package com.illusivesoulworks.culinaryconstruct.common.capability;

import com.illusivesoulworks.culinaryconstruct.CulinaryConstructConstants;
import com.illusivesoulworks.culinaryconstruct.api.ICulinaryIngredient;
import com.illusivesoulworks.culinaryconstruct.client.CulinaryConstructClientMod;
import com.illusivesoulworks.culinaryconstruct.common.config.CulinaryConstructConfig;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;

public class CulinaryIngredients {

  private static final List<Pair<Predicate<Item>, Function<ItemStack, ICulinaryIngredient>>>
      DEFAULT_LIST = new ArrayList<>();

  public static void setup() {
    DEFAULT_LIST.clear();
    DEFAULT_LIST.add(new Pair<>(
        item -> item instanceof BlockItem blockItem && blockItem.getBlock() instanceof CakeBlock,
        stack -> new ICulinaryIngredient() {
          @Override
          public int getFoodAmount() {
            return 14;
          }

          @Override
          public float getSaturation() {
            return 0.2f;
          }
        }));
    DEFAULT_LIST.add(new Pair<>(
        item -> item instanceof BucketItem,
        stack -> new ICulinaryIngredient() {
          @Override
          public boolean isValid() {
            return isFluidValid(stack);
          }

          @Override
          public boolean isLiquid() {
            return true;
          }

          @Override
          public Integer getLiquidColor() {
            return getFluidColor(stack);
          }
        }));
    DEFAULT_LIST.add(new Pair<>(
        item -> item instanceof MilkBucketItem,
        stack -> new ICulinaryIngredient() {
          @Override
          public void onEaten(Player player) {
            if (!player.level().isClientSide()) {
              player.removeEffectsCuredBy(EffectCures.MILK);
            }
          }

          @Override
          public boolean isLiquid() {
            return true;
          }

          @Override
          public Integer getLiquidColor() {
            return 16777215;
          }
        }));
    DEFAULT_LIST.add(new Pair<>(
        item -> item instanceof PotionItem,
        stack -> new ICulinaryIngredient() {
          @Override
          public List<Pair<MobEffectInstance, Float>> getEffects() {
            List<Pair<MobEffectInstance, Float>> list = new ArrayList<>();
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
              contents.getAllEffects().forEach(effect ->
                  list.add(Pair.of(new MobEffectInstance(effect), 1.0F)));
            }
            return list;
          }

          @Override
          public boolean isLiquid() {
            return true;
          }

          @Override
          public Integer getLiquidColor() {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            return contents != null ? contents.getColor() : null;
          }
        }));
    DEFAULT_LIST.add(new Pair<>(
        item -> item instanceof SuspiciousStewItem,
        stack -> new ICulinaryIngredient() {
          @Override
          public int getFoodAmount() {
            FoodProperties food = stack.getFoodProperties(null);
            return food != null ? food.nutrition() : 0;
          }

          @Override
          public float getSaturation() {
            FoodProperties food = stack.getFoodProperties(null);
            return food != null ? CulinaryConstructConfig.getSaturationModifier(food) : 0.0F;
          }

          @Override
          public List<Pair<MobEffectInstance, Float>> getEffects() {
            List<Pair<MobEffectInstance, Float>> list = new ArrayList<>();
            SuspiciousStewEffects stewEffects = stack.get(DataComponents.SUSPICIOUS_STEW_EFFECTS);
            if (stewEffects != null) {
              for (SuspiciousStewEffects.Entry entry : stewEffects.effects()) {
                list.add(Pair.of(entry.createEffectInstance(), 1.0F));
              }
            }
            return list;
          }
        }));
  }

  public static List<Pair<Predicate<Item>, Function<ItemStack, ICulinaryIngredient>>> getDefaults() {
    return DEFAULT_LIST;
  }

  public static boolean isFluidValid(ItemStack stack) {
    Fluid fluid = FluidUtil.getFluidHandler(stack)
        .map(fluidHandler -> fluidHandler.getFluidInTank(0).getFluid())
        .orElse(Fluids.EMPTY);

    if (fluid == Fluids.EMPTY) {
      return false;
    }
    FluidType fluidType = fluid.getFluidType();
    return !fluidType.isLighterThanAir() && fluidType.getTemperature() <= 400 && !fluidType.isAir();
  }

  public static Integer getFluidColor(ItemStack stack) {
    Fluid fluid = FluidUtil.getFluidHandler(stack)
        .map(fluidHandler -> fluidHandler.getFluidInTank(0).getFluid())
        .orElse(Fluids.EMPTY);

    if (fluid == Fluids.WATER || fluid == Fluids.EMPTY) {
      return null;
    }

    if (FMLEnvironment.dist.isClient()) {
      return CulinaryConstructClientMod.getFluidColor(fluid);
    } else {
      CulinaryConstructConstants.LOG.debug("Skipping fluid tint lookup on dedicated server");
      return null;
    }
  }
}
