/*
 * X Generators - Adds a variety of industrial-style Forge Energy (FE) generators to power your machines, factories, and tech setups.
 * Copyright (C) 2026 xslrdv
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.xslrdv.xgenerators;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

import com.xslrdv.xgenerators.registry.ModBlockEntities;
import com.xslrdv.xgenerators.registry.ModBlocks;
import com.xslrdv.xgenerators.registry.ModCapabilities;
import com.xslrdv.xgenerators.registry.ModCreativeTabs;
import com.xslrdv.xgenerators.registry.ModDataComponents;
import com.xslrdv.xgenerators.registry.ModItems;
import com.xslrdv.xgenerators.registry.ModMenus;

@Mod(XGenerators.MODID)
public class XGenerators {
    public static final String MODID = "xgenerators";
    public static final String LEGACY_MODID = "xgenerators";

    public XGenerators(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModCapabilities.register(modEventBus);
        ModDataComponents.register(modEventBus);
    }
    
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
