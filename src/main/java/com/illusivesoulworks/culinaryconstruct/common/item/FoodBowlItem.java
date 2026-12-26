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

package com.illusivesoulworks.culinaryconstruct.common.item;

import com.illusivesoulworks.culinaryconstruct.common.registry.CulinaryConstructRegistry;
import com.illusivesoulworks.culinaryconstruct.common.util.CulinaryNBT;
import javax.annotation.Nonnull;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class FoodBowlItem extends CulinaryItemBase {

  @Nonnull
  @Override
  public ItemStack getCraftingRemainingItem(@Nonnull ItemStack itemStack) {
    return CulinaryNBT.getBase(itemStack);
  }

  @Override
  public boolean hasCraftingRemainingItem(@Nonnull ItemStack stack) {
    return !CulinaryNBT.getBase(stack).isEmpty();
  }

  @Nonnull
  @Override
  public ItemStack finishUsingItem(@Nonnull ItemStack stack, @Nonnull Level worldIn,
                                   @Nonnull LivingEntity livingEntity) {
    ItemStack container = getCraftingRemainingItem(stack);
    ItemStack output = super.finishUsingItem(stack, worldIn, livingEntity);

    if (!container.isEmpty() && livingEntity instanceof Player player) {
      ItemHandlerHelper.giveItemToPlayer(player, container);
    }
    return output;
  }

  public static ItemStack generateCreativeItem() {
    ItemStack sub = new ItemStack(CulinaryConstructRegistry.BOWL.get());
    CulinaryNBT.setBase(sub, new ItemStack(Items.BOWL));
    generateCreativeNBT(sub);
    CulinaryNBT.setSolidsSize(sub, 5);
    CulinaryNBT.setSolids(sub, NonNullList.of(ItemStack.EMPTY,
        new ItemStack(Items.NETHER_STAR), new ItemStack(Items.NETHER_STAR),
        new ItemStack(Items.NETHER_STAR), new ItemStack(Items.NETHER_STAR),
        new ItemStack(Items.NETHER_STAR)));
    return sub;
  }

  @Nonnull
  @Override
  public String getDescriptionId(@Nonnull ItemStack stack) {
    return CulinaryNBT.getLiquids(stack) != null ? "item.culinaryconstruct.stew" :
        this.getDescriptionId();
  }
}
