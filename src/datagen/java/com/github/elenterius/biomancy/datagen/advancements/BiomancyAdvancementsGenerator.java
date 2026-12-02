package com.github.elenterius.biomancy.datagen.advancements;

import com.github.elenterius.biomancy.BiomancyMod;
import com.github.elenterius.biomancy.datagen.lang.LangProvider;
import com.github.elenterius.biomancy.init.ModBlocks;
import com.github.elenterius.biomancy.init.ModEntityTypes;
import com.github.elenterius.biomancy.init.ModItems;
import com.github.elenterius.biomancy.init.ModVillagerTrades;
import com.github.elenterius.biomancy.init.tags.ModItemTags;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.minecraft.data.advancements.AdvancementSubProvider;

import java.util.Comparator;

import static com.github.elenterius.biomancy.datagen.advancements.ModAdvancementProvider.*;

public class BiomancyAdvancementsGenerator extends AdvancementSubProvider {

	private final LangProvider lang;

	public BiomancyAdvancementsGenerator(BootstrapContext<Advancement> output, LangProvider lang) {
		super(output);
		this.lang = lang;
	}

	private AdvancementBuilder createAdvancement(String id) {
		return AdvancementBuilder.create(BiomancyMod.MOD_ID, id, lang);
	}

	private AdvancementBuilder createEmptyAdvancementAfter(AdvancementHolder parent) {
		String id = "empty_after_" + parent.id().getPath().replace("biomancy/", "");
		return AdvancementBuilder.create(BiomancyMod.MOD_ID, id, lang).parent(parent).empty();
	}

	@Override
	public void generate() {
		try {
			saveAdvancements(output);
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	private void saveAdvancements(BootstrapContext<Advancement> consumer) {
		AdvancementHolder root = createAdvancement("root").icon(ModItems.FLESH_BITS.get()).background("block/smooth_primal_flesh")
				.title("Whispers in the Meat")
				.description("You feel a presence in the flesh, faint whispers reach your ears:\n\n  \"Raw Meat is useful...\"\n")
				.showToast()
				.addHasCriterion(ModItemTags.FRESH_RAW_MEATS)
				.save(consumer);

		AdvancementHolder meatCollection = createAdvancement("raw_meat_collection").parent(root).icon(Items.PORKCHOP)
				.title("Collector of Raw Meats")
				.description("Collect each type of prime meat. Pork, beef, chicken and mutton reflect their source. Primeval whispers of absurdity. You need to catch them all!")
				.frameType(AdvancementType.CHALLENGE)
				.showToast().announceToChat()
				.addCriterion("has_raw_porkchop", ModAdvancementProvider.hasItems(Items.PORKCHOP))
				.addCriterion("has_raw_beef", ModAdvancementProvider.hasItems(Items.BEEF))
				.addCriterion("has_raw_chicken", ModAdvancementProvider.hasItems(Items.CHICKEN))
				.addCriterion("has_raw_mutton", ModAdvancementProvider.hasItems(Items.MUTTON))
				.rewardsRecipe("crafting/primordial_core")
				.save(consumer);

		AdvancementHolder craftPrimalCore = createAdvancement("craft_primal_core").parent(meatCollection).icon(Items.SPIDER_EYE)
				.title("Primal Crafting")
				.description("The presence seems lost, fading into the dark...\n\nCraft the Primordial Core from raw meats and ender pearls to bridge the gap.")
				.hidden()
				.addCriterion("has_unlocked_recipe", hasUnlockedRecipe(consumer, net.minecraft.resources.ResourceKey.create(Registries.RECIPE, BiomancyMod.rl("crafting/primordial_core"))))
				.save(consumer);

		AdvancementHolder primalCore = createAdvancement("primal_vision").parent(craftPrimalCore).icon(ModItems.PRIMORDIAL_CORE.get())
				.title("Primal Vision")
				.description("You feel bare before the oculus. The mirror leers at you... infinite reflections of yourself... eternal cycles... meaningless existence?")
				.frameType(AdvancementType.GOAL).hidden().showToast()
				.addHasCriterion(ModItems.PRIMORDIAL_CORE.get())
				.save(consumer);

		AdvancementHolder greedyButcher = createAdvancement("greedy_butcher").parent(primalCore).icon(ModItems.DESPOIL_SICKLE.get())
				.title("Greedy Butcher")
				.description("You've acquired a taste for organic trinkets. Craft the plundering Sickle to get them fresh from your victims death.")
				.showToast()
				.addHasCriterion(ModItems.DESPOIL_SICKLE.get())
				.save(consumer);

		createAdvancement("organ_trader").parent(greedyButcher).icon(ModItems.VOLATILE_GLAND.get())
				.title("Organ Trader")
				.description("Become the funnel for fleshy parts and trade various organs with villagers.")
				.frameType(AdvancementType.CHALLENGE).showToast().announceToChat().hidden()
				.addCriterion("has_traded_organs", hasTradedItems(ModVillagerTrades.OrganTradeTracker.ORGANS.stream().sorted(Comparator.comparing(Item::getDescriptionId)).toArray(ItemLike[]::new)))
				.save(consumer);

		createAdvancement("poacher").parent(greedyButcher).icon(Items.LEATHER)
				.title("Rare Animal Poacher")
				.description("You have no morals and poached endangered Animals.")
				.frameType(AdvancementType.CHALLENGE).showToast().announceToChat().hidden()
				.addCriterion("has_killed_ocelot", hasKilledEntity(EntityTypes.OCELOT))
				.addCriterion("has_killed_panda", hasKilledEntity(EntityTypes.PANDA))
				.addCriterion("has_killed_polar_bear", hasKilledEntity(EntityTypes.POLAR_BEAR))
				.addCriterion("has_killed_axolotl", hasKilledEntity(EntityTypes.AXOLOTL))
				.save(consumer);

		createAdvancement("predator_killer").parent(greedyButcher).icon(ModItems.MOB_FANG.get())
				.title("Predator Killer")
				.description("Hunt predators and collect their fangs and claws.")
				.frameType(AdvancementType.CHALLENGE).showToast()
				.addHasCriterion(ModItems.MOB_FANG.get())
				.addHasCriterion(ModItems.MOB_CLAW.get())
				.save(consumer);

		createAdvancement("cat_killer").parent(greedyButcher).icon(Items.STRING)
				.title("Kitty Cat Killer")
				.description("Kill a innocent cat.")
				.frameType(AdvancementType.CHALLENGE).showToast().announceToChat().hidden()
				.addCriterion("has_killed_cat", hasKilledEntity(EntityTypes.CAT))
				.addCriterion("has_killed_ocelot", hasKilledEntity(EntityTypes.OCELOT))
				.requirements(AdvancementRequirements.Strategy.OR)
				.save(consumer);

		AdvancementHolder primalCradle = createAdvancement("cradle").parent(primalCore).icon(ModItems.PRIMORDIAL_CRADLE.get())
				.title("Cradle of Life")
				.description("The Primordial Core is whispering of a bowl filled with life... build the flesh construct and feed it with organic materials.")
				.showToast()
				.addCriterion("has_placed_cradle", hasPlacedBlock(consumer.lookup(Registries.BLOCK), ModBlocks.PRIMORDIAL_CRADLE.get()))
				.save(consumer);

		AdvancementHolder healingActivator = createAdvancement("healing_activator_sacrifice").parent(primalCradle).icon(PotionContents.createItemStack(Items.POTION, Potions.STRONG_HEALING))
				.title("Healing Activator")
				.description("It's seems like items rich in life energy are needed. Jumpstart the process with a few healing/regen potions, other special foods or artifacts containing health properties.")
				.showToast()
				.addCriterion("has_sacrificed_potion", hasSacrificedItem(Items.POTION))
				.addCriterion("has_sacrificed_healing_additive", hasSacrificedItem(ModItems.HEALING_ADDITIVE.get()))
				.addCriterion("has_sacrificed_regen_fluid", hasSacrificedItem(ModItems.REGENERATIVE_FLUID.get()))
				.requirements(AdvancementRequirements.Strategy.OR)
				.save(consumer);

		createAdvancement("nether_star_sacrifice").parent(healingActivator).icon(Items.NETHER_STAR)
				.title("Superior Sacrifice")
				.description("Sacrifice a Nether Star and watch it's consequences.")
				.hidden().showToast().announceToChat()
				.addCriterion("has_sacrificed_nether_star", hasSacrificedItem(Items.NETHER_STAR))
				.save(consumer);

		createAdvancement("raw_meat_sacrifice").parent(primalCradle).icon(Items.BEEF)
				.title("Tartar Delight")
				.description("Serve raw meat to the Primordial Cradle.")
				.showToast()
				.addCriterion("has_sacrificed_raw_meat", hasSacrificedTag(ModItemTags.FRESH_RAW_MEATS))
				.save(consumer);

		createAdvancement("cooked_meat_sacrifice").parent(primalCradle).icon(Items.COOKED_BEEF)
				.title("Cooked Meat Disrelish")
				.description("Serve cooked meat to the Primordial Cradle.")
				.showToast().hidden()
				.addCriterion("has_sacrificed_cooked_meat", hasSacrificedTag(ModItemTags.COOKED_MEATS))
				.save(consumer);

		AdvancementHolder emptyAfterPrimalCradle = createEmptyAdvancementAfter(primalCradle).save(consumer);

		AdvancementHolder malignantGrowth = createAdvancement("malignant_growth").parent(emptyAfterPrimalCradle).icon(ModItems.MALIGNANT_FLESH_BLOCK.get())
				.title("Malignant Growth")
				.description("Cultivate a flesh mound and harvest it's flesh. Excessively use your cradle or sacrifice items that contain superior life energy.")
				.showToast()
				.addCriterion("has_malignant_veins", hasItems(ModItems.MALIGNANT_FLESH_VEINS.get()))
				.addCriterion("has_malignant_block", hasItems(ModItems.MALIGNANT_FLESH_BLOCK.get()))
				.save(consumer);

		createAdvancement("primal_orifice").parent(malignantGrowth).icon(ModItems.PRIMAL_ORIFICE.get())
				.title("Trypophobia?")
				.description("Explore your flesh mound and harvest flesh blocks perforated with many holes.")
				.frameType(AdvancementType.CHALLENGE).showToast()
				.addCriterion("has_primal_orifice", hasItems(ModItems.PRIMAL_ORIFICE.get()))
				.save(consumer);

		AdvancementHolder livingFlesh = createAdvancement("living_flesh").parent(emptyAfterPrimalCradle).icon(ModItems.LIVING_FLESH.get())
				.title("Betrayal of Life")
				.description("Kill a innocent Flesh Blob to progress further. Twist their essence to your will..")
				.frameType(AdvancementType.CHALLENGE).showToast().announceToChat()
				.addCriterion("has_killed_flesh_blob", hasKilledEntity(ModEntityTypes.FLESH_BLOB.get()))
				.addCriterion("has_killed_hungry_flesh_blob", hasKilledEntity(ModEntityTypes.HUNGRY_FLESH_BLOB.get()))
				.addCriterion("has_killed_legacy_flesh_blob", hasKilledEntity(ModEntityTypes.LEGACY_FLESH_BLOB.get()))
				.requirements(AdvancementRequirements.Strategy.OR)
				.save(consumer);

		createAdvancement("decomposer").parent(livingFlesh).icon(ModItems.DECOMPOSER.get())
				.title("Munch & Crunch")
				.description("You suddenly feel disgusted by the composter. You should use a semi-living construct to decompose things into their base parts.")
				.showToast()
				.addHasCriterion(ModItems.DECOMPOSER.get())
				.save(consumer);

		AdvancementHolder bioForge = createAdvancement("bio_forge").parent(livingFlesh).icon(ModItems.BIO_FORGE.get())
				.title("Organic Smithing")
				.description("You dreamt of a Bio-Construct weaving organic parts together into intricate semi-living things... You don't know when, but you built it.")
				.frameType(AdvancementType.GOAL).showToast().announceToChat()
				.addHasCriterion(ModItems.BIO_FORGE.get())
				.save(consumer);

		createAdvancement("digester").parent(bioForge).icon(ModItems.DIGESTER.get())
				.title("Yummy Paste")
				.description("You feel tired of feeding your Bio-Constructs with poor quality food. You have the urge to produce a nutrients enriched yellow-green paste.")
				.frameType(AdvancementType.CHALLENGE).showToast()
				.addHasCriterion(ModItems.DIGESTER.get())
				.save(consumer);

		AdvancementHolder bioLab = createAdvancement("bio_lab").parent(bioForge).icon(ModItems.BIO_LAB.get())
				.title("Is this still Alchemy?")
				.description("You had an epiphany, why use crude inorganic tools to brew potions if an Bio-Construct can do it better. No longer do you need to mix or adjust the heat by yourself.")
				.frameType(AdvancementType.CHALLENGE).showToast()
				.addHasCriterion(ModItems.BIO_LAB.get())
				.save(consumer);

		createAdvancement("bio_injector").parent(bioLab).icon(ModItems.INJECTOR.get())
				.title("Injections")
				.description("Craft a Injector to be able to forcefully inject Serums into all living things.")
				.showToast()
				.addHasCriterion(ModItems.INJECTOR.get())
				.save(consumer);

		AdvancementHolder organicCompounds = createAdvancement("organic_compounds").parent(bioLab).icon(ModItems.ORGANIC_COMPOUND.get())
				.title("Organic Bio-Alchemy")
				.description("Combine various organic secretions and substances to create Compounds and Serums.")
				.showToast()
				.addHasCriterion(ModItems.ORGANIC_COMPOUND.get())
				.save(consumer);

		createAdvancement("exotic_compounds").parent(organicCompounds).icon(ModItems.EXOTIC_COMPOUND.get())
				.title("Exotic Bio-Alchemy")
				.description("Combine organic things with exotic compounds to create cures and cleansing fluids.")
				.showToast()
				.addHasCriterion(ModItems.EXOTIC_COMPOUND.get())
				.save(consumer);

		createAdvancement("genetic_compounds").parent(organicCompounds).icon(ModItems.GENETIC_COMPOUND.get())
				.title("Genetic Bio-Alchemy")
				.description("Combine organic things with genetic compounds to create fluids that influence growth and fertility.")
				.showToast()
				.addHasCriterion(ModItems.GENETIC_COMPOUND.get())
				.save(consumer);
	}

}
