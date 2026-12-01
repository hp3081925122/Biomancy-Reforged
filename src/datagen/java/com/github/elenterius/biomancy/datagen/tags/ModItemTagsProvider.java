package com.github.elenterius.biomancy.datagen.tags;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.init.ModItems;
import com.github.elenterius.biomancy.api.livingtool.LivingTool;
import com.github.elenterius.biomancy.item.armor.LivingArmorItem;
import com.github.elenterius.biomancy.item.extractor.ExtractorItem;
import com.github.elenterius.biomancy.item.injector.InjectorItem;
import com.github.elenterius.biomancy.item.weapon.ClawsItem;
import com.github.elenterius.biomancy.item.weapon.gun.GunbladeItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import com.github.elenterius.biomancy.item.weapon.DespoilingSwordItem;
import com.github.elenterius.biomancy.init.tags.ModItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.core.registries.BuiltInRegistries;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.world.item.Items.*;

public class ModItemTagsProvider extends ItemTagsProvider {

	public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
		super(output, lookupProvider, BiomancyMod.MOD_ID);
	}

	private static TagKey<Item> conventionalTag(String path) {
		return ItemTags.create(Identifier.fromNamespaceAndPath("c", path));
	}

	private static TagKey<Item> biomancyTag(String path) {
		return ItemTags.create(BiomancyMod.rl(path));
	}

	protected EnhancedTagAppender<Item> createTag(TagKey<Item> tag) {
		return new EnhancedTagAppender<>(tag(tag), getOrCreateRawBuilder(tag), BuiltInRegistries.ITEM, modId);
	}

	@Override
	protected void addTags(HolderLookup.Provider provider) {
		addBiomancyTags();
		addMinecraftTags();
		addForgeTags();
		addConventionalTags();
		addEnchantableTags();
	}

	private void addBiomancyTags() {
		createTag(ModItemTags.SUGARS)
				.addTag(conventionalTag("foods/cookie"), conventionalTag("foods/candy"))
				.add(SUGAR, CAKE, HONEYCOMB, HONEY_BLOCK, HONEYCOMB_BLOCK, HONEY_BOTTLE, SWEET_BERRIES, COCOA_BEANS, APPLE)
				.addOptional("farmersdelight:hot_cocoa", "farmersdelight:glow_berry_custard", "farmersdelight:melon_juice", "farmersdelight:cake_slice", "farmersdelight:apple_pie_slice", "farmersdelight:chocolate_pie_slice", "farmersdelight:sweet_berry_cheesecake_slice")
				.addOptional("create:sweet_roll", "create:chocolate_glazed_berries", "create:honeyed_apple", "create:bar_of_chocolate")
				.addOptional("createaddition:chocolate_cake");

		createTag(ModItemTags.FRESH_RAW_MEATS)
				.addTag(conventionalTag("foods/raw_meat"))
				.remove(ROTTEN_FLESH);

		createTag(ModItemTags.COOKED_MEATS)
				.addTag(conventionalTag("foods/cooked_meat"));

		createTag(ModItemTags.CANNOT_BE_EATEN_BY_CRADLE)
				.add(DRAGON_EGG, SPAWNER, HEART_OF_THE_SEA)
				.add(NAME_TAG, BUNDLE)
				.addTag(Tags.Items.MUSIC_DISCS)
				.add(ELYTRA)
				.addTag(Tags.Items.ARMORS, Tags.Items.TOOLS)
				.addTag(Tags.Items.ORES_NETHERITE_SCRAP, Tags.Items.INGOTS_NETHERITE, Tags.Items.STORAGE_BLOCKS_NETHERITE)
				.addTag(Tags.Items.SHULKER_BOXES);

		createTag(ModItemTags.CANNOT_BE_DIGESTED_IN_ACID)
				.add(ModItems.NUTRIENT_PASTE.get())
				.add(ModItems.NUTRIENT_BAR.get())
				.add(ModItems.LIVING_FLESH.get());

		Set<Item> advancedTypes = Set.of(
				ModItems.ACID_GRENADE.get(),
				ModItems.DECAY_GRENADE.get(),
				ModItems.VOLATILE_GRENADE.get(),
				ModItems.TOXIN_GRENADE.get(),

				ModItems.FERTILIZER.get(),
				ModItems.AGEING_SERUM.get(),
				ModItems.CLEANSING_SERUM.get(),
				ModItems.ENLARGEMENT_SERUM.get(),
				ModItems.FRENZY_SERUM.get(),
				ModItems.REJUVENATION_SERUM.get(),
				ModItems.SHRINKING_SERUM.get(),
				ModItems.POTION_SERUM.get(),
				ModItems.BREEDING_STIMULANT.get(),
				ModItems.INSOMNIA_CURE.get(),
				ModItems.ABSORPTION_BOOST.get(),

				ModItems.FLESH_SPIKE.get(),
				ModItems.ONEWAY_MEMBRANE.get(),
				ModItems.IMPERMEABLE_MEMBRANE.get(),
				ModItems.IMPERMEABLE_MEMBRANE_PANE.get(),
				ModItems.BABY_PERMEABLE_MEMBRANE.get(),
				ModItems.BABY_PERMEABLE_MEMBRANE_PANE.get(),
				ModItems.ADULT_PERMEABLE_MEMBRANE.get(),
				ModItems.ADULT_PERMEABLE_MEMBRANE_PANE.get(),
				ModItems.UNDEAD_PERMEABLE_MEMBRANE.get(),
				ModItems.UNDEAD_PERMEABLE_MEMBRANE_PANE.get(),

				ModItems.CHISELED_FLESH_BLOCK.get(),
				ModItems.FLESH_PILLAR.get(),
				ModItems.ORNATE_FLESH_BLOCK.get(),
				ModItems.ORNATE_FLESH_SLAB.get(),
				ModItems.TUBULAR_FLESH_BLOCK.get(),

				ModItems.INJECTOR.get(),
				ModItems.ESSENCE_EXTRACTOR.get(),
				ModItems.ESSENCE.get(),
				ModItems.MAW_HOPPER.get(),
				ModItems.TONGUE.get(),
				ModItems.MODULAR_LARYNX.get(),
				ModItems.JUMP_PAD.get(),
				ModItems.CHRYSALIS.get()
		);
		Set<Item> specialTypes = Set.of(
				ModItems.TAB_ICON.get(),
				ModItems.DEV_GUIDE_BOOK.get(),

				ModItems.BIO_FORGE.get(),
				ModItems.BIO_LAB.get(),
				ModItems.DECOMPOSER.get(),
				ModItems.DIGESTER.get(),

				ModItems.FLESHKIN_CHEST.get(),
				ModItems.FLESHKIN_PRESSURE_PLATE.get(),
				ModItems.BIOMETRIC_MEMBRANE.get(),

				ModItems.RAVENOUS_CLAWS.get(),
				ModItems.IMPALER.get(),
				ModItems.THORN_SHIELD.get(),
				ModItems.CAUSTIC_GUNBLADE.get(),

				ModItems.ACOLYTE_ARMOR_HELMET.get(),
				ModItems.ACOLYTE_ARMOR_CHESTPLATE.get(),
				ModItems.ACOLYTE_ARMOR_LEGGINGS.get(),
				ModItems.ACOLYTE_ARMOR_BOOTS.get(),
				ModItems.WARRIOR_ARMOR_HELMET.get(),
				ModItems.WARRIOR_ARMOR_CHESTPLATE.get(),
				ModItems.WARRIOR_ARMOR_LEGGINGS.get(),
				ModItems.WARRIOR_ARMOR_BOOTS.get()
		);
		Set<Item> primordialTypes = Set.of(
				ModItems.DESPOIL_SICKLE.get(),
				ModItems.LIVING_FLESH.get(),
				ModItems.CREATOR_MIX.get(),

				ModItems.PRIMORDIAL_FLESH_BLOB_SPAWN_EGG.get(),
				ModItems.PRIMORDIAL_HUNGRY_FLESH_BLOB_SPAWN_EGG.get(),

				ModItems.PRIMORDIAL_CRADLE.get(),
				ModItems.PRIMORDIAL_CORE.get(),
				ModItems.PRIMAL_BLOOM.get(),
				ModItems.BLOOMBERRY.get(),
				ModItems.BLOOMLIGHT.get(),
				ModItems.PRIMORDIAL_BIO_LANTERN.get(),
				ModItems.PRIMAL_ORIFICE.get(),
				ModItems.PRIMAL_PERMEABLE_MEMBRANE.get(),
				ModItems.PRIMAL_PERMEABLE_MEMBRANE_PANE.get(),

				ModItems.PRIMAL_FLESH_BLOCK.get(),
				ModItems.PRIMAL_FLESH_WALL.get(),
				ModItems.PRIMAL_FLESH_STAIRS.get(),
				ModItems.PRIMAL_FLESH_SLAB.get(),
				ModItems.POROUS_PRIMAL_FLESH_BLOCK.get(),
				ModItems.POROUS_PRIMAL_FLESH_WALL.get(),
				ModItems.POROUS_PRIMAL_FLESH_STAIRS.get(),
				ModItems.POROUS_PRIMAL_FLESH_SLAB.get(),
				ModItems.SMOOTH_PRIMAL_FLESH_BLOCK.get(),
				ModItems.SMOOTH_PRIMAL_FLESH_WALL.get(),
				ModItems.SMOOTH_PRIMAL_FLESH_STAIRS.get(),
				ModItems.SMOOTH_PRIMAL_FLESH_SLAB.get(),
				ModItems.FIBROUS_PRIMAL_FLESH_BLOCK.get(),
				ModItems.FIBROUS_PRIMAL_FLESH_WALL.get(),
				ModItems.FIBROUS_PRIMAL_FLESH_STAIRS.get(),
				ModItems.FIBROUS_PRIMAL_FLESH_SLAB.get()
		);

		Set<Item> types = new HashSet<>();
		types.addAll(advancedTypes);
		types.addAll(specialTypes);
		types.addAll(primordialTypes);

		createTag(biomancyTag("normal_type")).add(ModItems.stream().filter(item -> !types.contains(item)).sorted(Comparator.comparing(Item::getDescriptionId)));
		createTag(biomancyTag("advanced_type")).add(advancedTypes.stream().sorted(Comparator.comparing(Item::getDescriptionId)));
		createTag(biomancyTag("special_type")).add(specialTypes.stream().sorted(Comparator.comparing(Item::getDescriptionId)));
		createTag(biomancyTag("primordial_type")).add(primordialTypes.stream().sorted(Comparator.comparing(Item::getDescriptionId)));
	}

	private void addMinecraftTags() {
		createTag(BlockItemTags.DOORS.item())
				.add(ModItems.FLESH_DOOR.get(), ModItems.FULL_FLESH_DOOR.get());

		createTag(BlockItemTags.TRAPDOORS.item())
				.add(ModItems.FLESH_IRIS_DOOR.get());

		createTag(ItemTags.MEAT)
				.add(ModItems.VOLATILE_GLAND.get(), ModItems.TOXIN_GLAND.get(), ModItems.GENERIC_MOB_GLAND.get(), ModItems.LIVING_FLESH.get());

		createTag(ItemTags.LOOM_PATTERNS)
				.add(ModItems.MASCOT_BANNER_PATTERNS.get());
	}

	private void addForgeTags() {
		createTag(Tags.Items.STRINGS)
				.add(ModItems.MOB_SINEW.get());

		TagKey<Item> clawsTag = conventionalTag("tools/claws");
		createTag(clawsTag)
				.add(ModItems.RAVENOUS_CLAWS.get());

		TagKey<Item> swordsTag = conventionalTag("tools/swords");
		createTag(swordsTag)
				.add(ModItems.DESPOIL_SICKLE.get());
		createTag(ItemTags.SWORDS)
				.add(ModItems.DESPOIL_SICKLE.get());

		createTag(Tags.Items.TOOLS_SHIELD)
				.add(ModItems.THORN_SHIELD.get());

		createTag(Tags.Items.TOOLS)
				.addTag(clawsTag)
				.addTag(swordsTag)
				.add(ModItems.INJECTOR.get(), ModItems.ESSENCE_EXTRACTOR.get());

		createTag(conventionalTag("armors/helmets")).add(ModItems.stream().filter(item -> item instanceof LivingArmorItem armor && armor.getType() == ArmorType.HELMET));
		createTag(conventionalTag("armors/chestplates")).add(ModItems.stream().filter(item -> item instanceof LivingArmorItem armor && armor.getType() == ArmorType.CHESTPLATE));
		createTag(conventionalTag("armors/leggings")).add(ModItems.stream().filter(item -> item instanceof LivingArmorItem armor && armor.getType() == ArmorType.LEGGINGS));
		createTag(conventionalTag("armors/boots")).add(ModItems.stream().filter(item -> item instanceof LivingArmorItem armor && armor.getType() == ArmorType.BOOTS));

		createTag(Tags.Items.CHESTS).add(ModItems.FLESHKIN_CHEST.get());

		EnhancedTagAppender<Item> shulkerBoxes = createTag(Tags.Items.SHULKER_BOXES);
		for (Item item : BuiltInRegistries.ITEM) {
			if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
				shulkerBoxes.add(item);
			}
		}
	}

	private void addEnchantableTags() {
		createTag(ModItemTags.ENCHANTABLE_LIVING).add(ModItems.stream().filter(LivingTool.class::isInstance));
		createTag(ModItemTags.ENCHANTABLE_SYRINGE).add(ModItems.stream().filter(item -> item instanceof ExtractorItem || item instanceof InjectorItem));
		createTag(ModItemTags.ENCHANTABLE_SURGERY).add(ModItems.stream().filter(ExtractorItem.class::isInstance));
		createTag(ModItemTags.ENCHANTABLE_WEAPON)
				.addTag(ItemTags.SWORDS, ItemTags.AXES)
				.addOptionalTag(ModItemTags.C_TOOLS_KNIFE.location())
				.add(ModItems.stream().filter(ClawsItem.class::isInstance));

		createTag(ItemTags.SWORDS).add(ModItems.stream().filter(DespoilingSwordItem.class::isInstance));

		createTag(ItemTags.SWEEPING_ENCHANTABLE).add(ModItems.stream().filter(ClawsItem.class::isInstance));
		createTag(ItemTags.SHARP_WEAPON_ENCHANTABLE).add(ModItems.stream().filter(ClawsItem.class::isInstance));
		createTag(ItemTags.FIRE_ASPECT_ENCHANTABLE).add(ModItems.stream().filter(ClawsItem.class::isInstance));
		createTag(ItemTags.DURABILITY_ENCHANTABLE).add(ModItems.stream().filter(item -> item instanceof ClawsItem && !(item instanceof LivingTool)));
		createTag(ItemTags.VANISHING_ENCHANTABLE).add(ModItems.stream().filter(item -> item instanceof ClawsItem || item instanceof GunbladeItem || item instanceof LivingArmorItem));

		createTag(ItemTags.BOW_ENCHANTABLE).add(ModItems.stream().filter(ProjectileWeaponItem.class::isInstance));

		createTag(ItemTags.ARMOR_ENCHANTABLE).add(ModItems.stream().filter(LivingArmorItem.class::isInstance));
		addLivingArmor(ArmorType.HELMET, ItemTags.HEAD_ARMOR, ItemTags.HEAD_ARMOR_ENCHANTABLE);
		addLivingArmor(ArmorType.CHESTPLATE, ItemTags.CHEST_ARMOR, ItemTags.CHEST_ARMOR_ENCHANTABLE);
		addLivingArmor(ArmorType.LEGGINGS, ItemTags.LEG_ARMOR, ItemTags.LEG_ARMOR_ENCHANTABLE);
		addLivingArmor(ArmorType.BOOTS, ItemTags.FOOT_ARMOR, ItemTags.FOOT_ARMOR_ENCHANTABLE);

		createTag(ModItemTags.C_WITHER_BONES);
	}

	private void addLivingArmor(ArmorType type, TagKey<Item> armorTag, TagKey<Item> enchantableTag) {
		createTag(armorTag).add(ModItems.stream().filter(item -> item instanceof LivingArmorItem armor && armor.getType() == type));
		createTag(enchantableTag).add(ModItems.stream().filter(item -> item instanceof LivingArmorItem armor && armor.getType() == type));
	}

	private void addConventionalTags() {
		createTag(ModItemTags.C_CLAWS)
				.add(ModItems.MOB_CLAW.get());

		createTag(ModItemTags.C_FANGS)
				.add(ModItems.MOB_FANG.get());

		createTag(conventionalTag("foods/candy"))
				.addOptionalTag("c:foods/candies", "c:candies", "c:candy");

		createTag(conventionalTag("foods/cookie"))
				.addOptionalTag("c:foods/cookies", "c:cookies", "c:cookie")
				.add(COOKIE)
				.addOptional("farmersdelight:sweet_berry_cookie", "farmersdelight:honey_cookie");

		createTag(ModItemTags.C_RAW_PORK)
				.addOptionalTag("c:raw_pork")
				.addOptional("farmersdelight:ham");

		createTag(conventionalTag("foods/raw_meat"))
				.addOptionalTag("c:foods/raw_meats", "c:raw_meats", "c:raw_meat")
				.addOptionalTag("c:raw_bacon", "c:raw_beef", "c:raw_chicken", "c:raw_pork", "c:raw_mutton")
				.addTag(ModItemTags.C_RAW_PORK)
				.add(BEEF, PORKCHOP, CHICKEN, RABBIT, MUTTON)
				.addOptional("farmersdelight:ham")
				.addOptional("createfa:ground_chicken", "createfa:ground_beef")
				.addOptional("rats:raw_rat")
				.addOptional("circus:clown")
				.addOptional("evilcraft:flesh_humanoid", "evilcraft:flesh_werewolf");

		createTag(conventionalTag("foods/cooked_meat"))
				.addOptionalTag("c:foods/cooked_meats", "c:cooked_meat", "c:cooked_meats")
				.add(COOKED_BEEF, COOKED_PORKCHOP, COOKED_CHICKEN, COOKED_RABBIT, COOKED_MUTTON)
				.addOptional("farmersdelight:smoked_ham")
				.addOptional("createfa:schnitzel", "createfa:meatballs", "createfa:chicken_nuggets")
				.addOptional("rats:cooked_rat");

		createTag(conventionalTag("foods/raw_fish"))
				.addOptionalTag("c:foods/raw_fishes", "c:raw_fishes", "c:raw_fish")
				.add(COD, SALMON, TROPICAL_FISH, PUFFERFISH);

		createTag(conventionalTag("foods/cooked_fish"))
				.addOptionalTag("c:foods/cooked_fishes", "c:cooked_fishes", "c:cooked_fish")
				.add(COOKED_COD, COOKED_SALMON);
	}

	@Override
	public String getName() {
		return StringUtils.capitalize(modId) + " " + super.getName();
	}

}
