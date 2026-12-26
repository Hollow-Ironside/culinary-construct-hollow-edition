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

package com.illusivesoulworks.culinaryconstruct;

import com.illusivesoulworks.culinaryconstruct.api.CulinaryConstructCapabilities;
import com.illusivesoulworks.culinaryconstruct.api.ICulinaryIngredient;
import com.illusivesoulworks.culinaryconstruct.client.CulinaryConstructClientMod;
import com.illusivesoulworks.culinaryconstruct.common.capability.CulinaryIngredients;
import com.illusivesoulworks.culinaryconstruct.common.config.CulinaryConstructConfig;
import com.illusivesoulworks.culinaryconstruct.common.item.FoodBowlItem;
import com.illusivesoulworks.culinaryconstruct.common.item.SandwichItem;
import com.illusivesoulworks.culinaryconstruct.common.network.CPacketRename;
import com.illusivesoulworks.culinaryconstruct.common.registry.CulinaryConstructRegistry;
import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(CulinaryConstructConstants.MOD_ID)
public class CulinaryConstructNeoForgeMod {

  public CulinaryConstructNeoForgeMod(IEventBus eventBus, ModContainer modContainer) {
    CulinaryIngredients.setup();
    CulinaryConstructRegistry.register(eventBus);

    modContainer.registerConfig(ModConfig.Type.SERVER, CulinaryConstructConfig.serverSpec);
    eventBus.addListener(this::onConfigLoading);
    eventBus.addListener(this::onConfigReloading);
    eventBus.addListener(this::registerCapabilities);
    eventBus.addListener(this::registerPayloads);
    eventBus.addListener(this::creativeTabs);

    if (FMLEnvironment.dist == Dist.CLIENT) {
      CulinaryConstructClientMod.register(eventBus);
    }
  }

  private void onConfigLoading(final ModConfigEvent.Loading evt) {
    if (evt.getConfig().getSpec() == CulinaryConstructConfig.serverSpec) {
      CulinaryConstructConfig.reload();
    }
  }

  private void onConfigReloading(final ModConfigEvent.Reloading evt) {
    if (evt.getConfig().getSpec() == CulinaryConstructConfig.serverSpec) {
      CulinaryConstructConfig.reload();
    }
  }

  private void registerCapabilities(final RegisterCapabilitiesEvent evt) {
    for (Pair<Predicate<Item>, Function<ItemStack, ICulinaryIngredient>> entry :
        CulinaryIngredients.getDefaults()) {
      Item[] matching = BuiltInRegistries.ITEM.stream()
          .filter(entry.getFirst())
          .toArray(Item[]::new);
      if (matching.length > 0) {
        evt.registerItem(
            CulinaryConstructCapabilities.CULINARY_INGREDIENT,
            (stack, ctx) -> entry.getSecond().apply(stack),
            matching
        );
      }
    }
  }

  private void registerPayloads(final RegisterPayloadHandlersEvent evt) {
    PayloadRegistrar registrar = evt.registrar("1");
    registrar.playToServer(CPacketRename.TYPE, CPacketRename.STREAM_CODEC, CPacketRename::handle);
  }

  private void creativeTabs(final BuildCreativeModeTabContentsEvent evt) {
    ResourceKey<CreativeModeTab> tab = evt.getTabKey();

    if (tab == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
      evt.accept(CulinaryConstructRegistry.CULINARY_STATION_ITEM.get());
    } else if (tab == CreativeModeTabs.FOOD_AND_DRINKS) {
      evt.accept(SandwichItem.generateCreativeItem());
      evt.accept(FoodBowlItem.generateCreativeItem());
    }
  }
}
