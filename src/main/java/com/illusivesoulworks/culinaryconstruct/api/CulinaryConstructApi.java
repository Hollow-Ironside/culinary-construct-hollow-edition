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

package com.illusivesoulworks.culinaryconstruct.api;

import java.util.Optional;
import net.minecraft.world.item.ItemStack;

public final class CulinaryConstructApi {

  public static Optional<ICulinaryIngredient> getCulinaryIngredient(ItemStack stack) {
    if (stack.isEmpty()) {
      return Optional.empty();
    }
    return Optional.ofNullable(stack.getCapability(CulinaryConstructCapabilities.CULINARY_INGREDIENT));
  }
}
