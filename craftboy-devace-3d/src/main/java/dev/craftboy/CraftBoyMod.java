package dev.craftboy;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class CraftBoyMod implements ModInitializer {
	public static final String ID = "craftboy";

	@Override
	public void onInitialize() {
		Identifier id = Identifier.fromNamespaceAndPath(ID, "craftboy_devace");
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
		Item item = new CraftBoyItem(new Item.Properties().setId(key).stacksTo(1));
		Registry.register(BuiltInRegistries.ITEM, id, item);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(entries -> entries.accept(item));
	}
}
