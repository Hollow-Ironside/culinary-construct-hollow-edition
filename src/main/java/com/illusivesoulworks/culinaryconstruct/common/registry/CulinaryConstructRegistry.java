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

package com.illusivesoulworks.culinaryconstruct.common.registry;

import com.illusivesoulworks.culinaryconstruct.CulinaryConstructConstants;
import com.illusivesoulworks.culinaryconstruct.common.advancement.CraftFoodTrigger;
import com.illusivesoulworks.culinaryconstruct.common.block.CulinaryStationBlock;
import com.illusivesoulworks.culinaryconstruct.common.block.CulinaryStationBlockEntity;
import com.illusivesoulworks.culinaryconstruct.common.block.CulinaryStationMenu;
import com.illusivesoulworks.culinaryconstruct.common.item.FoodBowlItem;
import com.illusivesoulworks.culinaryconstruct.common.item.SandwichItem;
import com.illusivesoulworks.culinaryconstruct.common.util.CulinaryFoodData;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CulinaryConstructRegistry {

  public static final DeferredRegister<Item> ITEMS =
      DeferredRegister.create(Registries.ITEM, CulinaryConstructConstants.MOD_ID);
  public static final DeferredRegister<Block> BLOCKS =
      DeferredRegister.create(Registries.BLOCK, CulinaryConstructConstants.MOD_ID);
  public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
      DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CulinaryConstructConstants.MOD_ID);
  public static final DeferredRegister<MenuType<?>> CONTAINER_MENUS =
      DeferredRegister.create(Registries.MENU, CulinaryConstructConstants.MOD_ID);
  public static final DeferredRegister.DataComponents DATA_COMPONENTS =
      DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE,
          CulinaryConstructConstants.MOD_ID);
  public static final DeferredRegister<CriterionTrigger<?>> TRIGGER_TYPES =
      DeferredRegister.create(Registries.TRIGGER_TYPE, CulinaryConstructConstants.MOD_ID);

  public static final DeferredHolder<DataComponentType<?>, DataComponentType<CulinaryFoodData>>
      FOOD_DATA = DATA_COMPONENTS.registerComponentType("food_data", builder -> builder
          .persistent(CulinaryFoodData.CODEC)
          .networkSynchronized(CulinaryFoodData.STREAM_CODEC));

  public static final DeferredHolder<Item, Item> SANDWICH =
      ITEMS.register(CulinaryConstructConstants.SANDWICH_ID, SandwichItem::new);
  public static final DeferredHolder<Item, Item> BOWL =
      ITEMS.register(CulinaryConstructConstants.FOOD_BOWL_ID, FoodBowlItem::new);
  public static final DeferredHolder<Block, Block> CULINARY_STATION_BLOCK =
      BLOCKS.register(CulinaryConstructConstants.CULINARY_STATION_ID, CulinaryStationBlock::new);
  public static final DeferredHolder<Item, Item> CULINARY_STATION_ITEM =
      ITEMS.register(CulinaryConstructConstants.CULINARY_STATION_ID,
          () -> new BlockItem(CULINARY_STATION_BLOCK.get(), new Item.Properties()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CulinaryStationBlockEntity>>
      CULINARY_STATION_BLOCK_ENTITY =
      BLOCK_ENTITY_TYPES.register(CulinaryConstructConstants.CULINARY_STATION_ID,
          () -> BlockEntityType.Builder.of(CulinaryStationBlockEntity::new,
              CULINARY_STATION_BLOCK.get()).build(null));
  public static final DeferredHolder<MenuType<?>, MenuType<CulinaryStationMenu>>
      CULINARY_STATION_MENU =
      CONTAINER_MENUS.register(CulinaryConstructConstants.CULINARY_STATION_ID,
          () -> new MenuType<>(CulinaryStationMenu::new, FeatureFlags.DEFAULT_FLAGS));
  public static final DeferredHolder<CriterionTrigger<?>, CraftFoodTrigger> CRAFT_FOOD_TRIGGER =
      TRIGGER_TYPES.register("craft_food", CraftFoodTrigger::new);

  public static void register(IEventBus eventBus) {
    DATA_COMPONENTS.register(eventBus);
    BLOCKS.register(eventBus);
    ITEMS.register(eventBus);
    BLOCK_ENTITY_TYPES.register(eventBus);
    CONTAINER_MENUS.register(eventBus);
    TRIGGER_TYPES.register(eventBus);
  }
}
