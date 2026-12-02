package com.github.elenterius.biomancy.datagen.advancements;

import net.minecraft.world.item.ItemStackTemplate;
import com.github.elenterius.biomancy.datagen.lang.LangProvider;
import com.github.elenterius.biomancy.util.ComponentUtil;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.ImpossibleTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.Objects;

public class AdvancementBuilder {

	private final Advancement.Builder internalBuilder;
	private final LangProvider lang;

	private final String modId;
	private final String id;
	private final String titleTranslationKey;
	private final String descriptionTranslationKey;
	private String title = null;
	private String description = null;

	private ItemStack icon = ItemStack.EMPTY;
	private Identifier background = null;
	private AdvancementType frameType = AdvancementType.TASK;
	private boolean showToast = false;
	private boolean announceToChat = false;
	private boolean hidden = false;
	private boolean empty = false;

	private AdvancementBuilder(String modId, final String id, LangProvider lang) {
		this.modId = modId;
		this.id = id;
		this.lang = lang;
		internalBuilder = Advancement.Builder.advancement();
		titleTranslationKey = "advancements.%s.%s.title".formatted(modId, id);
		descriptionTranslationKey = "advancements.%s.%s.description".formatted(modId, id);
	}

	public static AdvancementBuilder create(String modId, String id, LangProvider lang) {
		return new AdvancementBuilder(modId, id, lang);
	}

	public AdvancementBuilder parent(AdvancementHolder advancement) {
		internalBuilder.parent(advancement);
		return this;
	}

	public AdvancementBuilder title(String text) {
		title = text;
		return this;
	}

	public AdvancementBuilder description(String text) {
		description = text;
		return this;
	}

	public AdvancementBuilder icon(ItemLike item) {
		icon = new ItemStack(item);
		return this;
	}

	public AdvancementBuilder icon(ItemStack stack) {
		icon = stack;
		return this;
	}

	public AdvancementBuilder background(Identifier texture) {
		this.background = texture;
		return this;
	}

	public AdvancementBuilder background(String texture) {
		return background(createRL(texture));
	}

	public AdvancementBuilder frameType(AdvancementType type) {
		frameType = type;
		return this;
	}

	public AdvancementBuilder showToast() {
		showToast = true;
		return this;
	}

	public AdvancementBuilder announceToChat() {
		announceToChat = true;
		return this;
	}

	public AdvancementBuilder hidden() {
		hidden = true;
		return this;
	}

	public AdvancementBuilder empty() {
		empty = true;
		hidden();
		impossible();
		return this;
	}

	public AdvancementBuilder impossible() {
		return addCriterion("impossible", new Criterion<>(CriteriaTriggers.IMPOSSIBLE, new ImpossibleTrigger.TriggerInstance()));
	}

	public AdvancementBuilder addCriterion(String key, Criterion<?> criterion) {
		internalBuilder.addCriterion(key, criterion);
		return this;
	}

	public AdvancementBuilder addHasCriterion(TagKey<Item> tag) {
		Identifier registryName = tag.location();
		internalBuilder.addCriterion("has_" + registryName.getPath(), ModAdvancementProvider.hasTag(tag));
		return this;
	}

	public AdvancementBuilder addHasCriterion(ItemLike item) {
		Identifier registryName = Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item.asItem()));
		internalBuilder.addCriterion("has_" + registryName.getPath(), ModAdvancementProvider.hasItems(item));
		return this;
	}

	public AdvancementBuilder requirements(AdvancementRequirements.Strategy strategy) {
		internalBuilder.requirements(strategy);
		return this;
	}

	public AdvancementBuilder rewardsDefaultRecipe(ItemLike result) {
		internalBuilder.rewards(AdvancementRewards.Builder.recipe(RecipeBuilder.getDefaultRecipeId(new ItemStackTemplate(result.asItem()))));
		return this;
	}

	public AdvancementBuilder rewardsRecipe(String recipePath) {
		internalBuilder.rewards(AdvancementRewards.Builder.recipe(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, createRL(recipePath))));
		return this;
	}

	public AdvancementBuilder rewardsExperience(int amount) {
		internalBuilder.rewards(AdvancementRewards.Builder.experience(amount));
		return this;
	}

	public AdvancementBuilder rewards(AdvancementRewards.Builder rewardsBuilder) {
		internalBuilder.rewards(rewardsBuilder);
		return this;
	}

	public AdvancementBuilder rewards(AdvancementRewards rewards) {
		internalBuilder.rewards(rewards);
		return this;
	}

	public AdvancementHolder save(BootstrapContext<Advancement> output) throws IllegalStateException {
		return save(output, modId);
	}

	public AdvancementHolder save(BootstrapContext<Advancement> output, String category) throws IllegalStateException {
		if (empty) {
			ItemStackTemplate iconTemplate = icon.isEmpty() ? new ItemStackTemplate(Items.STRUCTURE_VOID) : ItemStackTemplate.fromNonEmptyStack(icon);
			if (background != null) {
				internalBuilder.rootDisplay(iconTemplate, ComponentUtil.EMPTY, ComponentUtil.EMPTY, background, frameType, showToast, announceToChat, hidden);
			}
			else {
				internalBuilder.display(iconTemplate, ComponentUtil.EMPTY, ComponentUtil.EMPTY, frameType, showToast, announceToChat, hidden);
			}
			return internalBuilder.save(output, createRL(category + "/" + id).toString());
		}

		if (title == null || title.isBlank()) throw new IllegalStateException("Missing title for advancement " + createRL(category + "/" + id));
		if (description == null || description.isBlank()) throw new IllegalStateException("Missing description for advancement " + createRL(category + "/" + id));

		lang.add(titleTranslationKey, title);
		lang.add(descriptionTranslationKey, description);
		ItemStackTemplate iconTemplate = ItemStackTemplate.fromNonEmptyStack(icon);
		if (background != null) {
			internalBuilder.rootDisplay(iconTemplate, ComponentUtil.translatable(titleTranslationKey), ComponentUtil.translatable(descriptionTranslationKey), background, frameType, showToast, announceToChat, hidden);
		}
		else {
			internalBuilder.display(iconTemplate, ComponentUtil.translatable(titleTranslationKey), ComponentUtil.translatable(descriptionTranslationKey), frameType, showToast, announceToChat, hidden);
		}
		return internalBuilder.save(output, createRL(category + "/" + id).toString());
	}

	private Identifier createRL(String path) {
		return Identifier.fromNamespaceAndPath(modId, path);
	}

}
