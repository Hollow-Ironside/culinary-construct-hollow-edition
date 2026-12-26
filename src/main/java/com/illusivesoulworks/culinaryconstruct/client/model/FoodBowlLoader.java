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

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import javax.annotation.Nonnull;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;

public enum FoodBowlLoader implements IGeometryLoader<FoodBowlGeometry> {

  INSTANCE;

  @Nonnull
  @Override
  public FoodBowlGeometry read(@Nonnull JsonObject jsonObject,
                               @Nonnull JsonDeserializationContext deserializationContext)
      throws JsonParseException {
    return new FoodBowlGeometry();
  }
}
