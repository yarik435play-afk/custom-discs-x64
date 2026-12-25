package com.example.customdiscs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.block.jukebox.JukeboxSong;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class CustomDiscsMod implements ModInitializer {
	public static final String MOD_ID = "customdiscs";

	/** Розмір стаку всіх платівок. */
	public static final int STACK_SIZE = 64;

	/** Artificial Gravity: шанс випадіння з будь-якого моба (0.05 = 5%). */
	public static final float MOB_DROP_CHANCE = 0.05f;
	/** REDACTED: шанс випадіння при спрацюванні тотема безсмертя (0.5 = 50%). */
	public static final float TOTEM_DROP_CHANCE = 0.5f;
	/** Nuke-Powder: шанс у кожному сундуці Енд-міста (0.075 = 7.5%). */
	public static final float END_CITY_CHANCE = 0.075f;

	private static final Identifier END_CITY_CHEST = Identifier.of("minecraft", "chests/end_city_treasure");

	public static Item DISC_ARTIFICIAL_GRAVITY;
	public static Item DISC_REDACTED;
	public static Item DISC_NUKE_POWDER;
	public static Item DISC_RICOCHET_LOVE;

	/** Реєструє звук, платівку (стак 64) і прив'язує її до jukebox_song з тим самим іменем. */
	private static Item registerDisc(String name) {
		Identifier soundId = Identifier.of(MOD_ID, "music_disc." + name);
		Registry.register(Registries.SOUND_EVENT, soundId, SoundEvent.of(soundId));

		RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "music_disc_" + name));
		RegistryKey<JukeboxSong> songKey = RegistryKey.of(RegistryKeys.JUKEBOX_SONG, Identifier.of(MOD_ID, name));

		return Registry.register(Registries.ITEM, itemKey, new Item(
				new Item.Settings()
						.registryKey(itemKey)
						.maxCount(STACK_SIZE)
						.rarity(Rarity.RARE)
						.jukeboxPlayable(songKey)
		));
	}

	@Override
	public void onInitialize() {
		DISC_ARTIFICIAL_GRAVITY = registerDisc("artificial_gravity");
		DISC_REDACTED = registerDisc("redacted");
		DISC_NUKE_POWDER = registerDisc("nuke_powder");
		DISC_RICOCHET_LOVE = registerDisc("ricochet_love");

		// Креативне меню: вкладка "Tools & Utilities" (де лежать усі ванільні платівки)
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
			entries.add(DISC_ARTIFICIAL_GRAVITY);
			entries.add(DISC_REDACTED);
			entries.add(DISC_NUKE_POWDER);
			entries.add(DISC_RICOCHET_LOVE);
		});

		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!source.isBuiltin()) {
				return;
			}
			Identifier id = key.getValue();

			// Artificial Gravity: з будь-якої сутності
			if (id.getPath().startsWith("entities/")) {
				tableBuilder.pool(LootPool.builder()
						.rolls(ConstantLootNumberProvider.create(1))
						.conditionally(RandomChanceLootCondition.builder(MOB_DROP_CHANCE))
						.with(ItemEntry.builder(DISC_ARTIFICIAL_GRAVITY))
						.build());
			}

			// Nuke-Powder: сундуки Енд-міста
			if (END_CITY_CHEST.equals(id)) {
				tableBuilder.pool(LootPool.builder()
						.rolls(ConstantLootNumberProvider.create(1))
						.conditionally(RandomChanceLootCondition.builder(END_CITY_CHANCE))
						.with(ItemEntry.builder(DISC_NUKE_POWDER))
						.build());
			}
		});
		// REDACTED (тотем) обробляє mixin/LivingEntityMixin; RicochetLove - рецепт у data/.../recipe/
	}
}
