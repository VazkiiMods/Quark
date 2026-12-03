package org.violetmoon.quark.content.client.tooltip;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.jetbrains.annotations.NotNull;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.base.components.QuarkDataComponents;
import org.violetmoon.quark.content.client.module.ImprovedTooltipsModule;
import org.violetmoon.quark.content.tools.item.AncientTomeItem;
import org.violetmoon.quark.content.tools.module.AncientTomesModule;
import org.violetmoon.zeta.client.event.play.ZGatherTooltipComponents;
import org.violetmoon.zeta.module.IDisableable;

import java.util.ArrayList;
import java.util.List;

public class EnchantedBookTooltips {

	private static List<ItemStack> testItems = null;
	//TODO: UNSAFE! this is a static map holding a registry bound object. Should be cleared with level reload. posibly with a module override mehtod. holding resource key is just a workaround makes it less bad
	private static Multimap<ResourceKey<Enchantment>, ItemStack> additionalStacks = null;

	public static final String TABLE_ONLY_DISPLAY = "quark:only_show_table_enchantments";

	public static void reloaded() {
		additionalStacks = null;
		testItems = null;
	}

	//hack workaround until a better shape is found. will leave like this since rewrite is coming anyways
	@EventBusSubscriber(value = Dist.CLIENT)
	public static class LevelLifecycle {

		@SubscribeEvent
		public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
			additionalStacks = null;
		}

		@SubscribeEvent
		public static void onTagsUpdated(TagsUpdatedEvent event) {
			//server thread fires this too in singleplayer
			if(event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED)
				additionalStacks = null;
		}
	}

	public static void makeTooltip(ZGatherTooltipComponents event) {
		Minecraft mc = Minecraft.getInstance();
		if(mc.player == null)
			return;

		ItemStack stack = event.getItemStack();
		if(stack.has(DataComponents.STORED_ENCHANTMENTS) || stack.has(QuarkDataComponents.TOME_ENCHANTMENTS)) {
			List<Either<FormattedText, TooltipComponent>> tooltip = event.getTooltipElements();

			List<EnchantmentInstance> enchants = getEnchantedBookEnchantments(stack);
			for(EnchantmentInstance ed : enchants) {
				int tooltipIndex = 0;
				Component match;
				if (stack.getItem() == AncientTomesModule.ancient_tome) {
					match = AncientTomeItem.getFullTooltipText(ed.enchantment);
				} else {
					match = Enchantment.getFullname(ed.enchantment, ed.level);
				}

				for(; tooltipIndex < tooltip.size(); tooltipIndex++) {
					Either<FormattedText, TooltipComponent> elmAt = tooltip.get(tooltipIndex);
					if (elmAt.left().isPresent()) {
						if (elmAt.left().get().getString().equalsIgnoreCase(match.getString())) {
							boolean tableOnly = stack.has(QuarkDataComponents.TABLE_ONLY_ENCHANTS) && stack.get(QuarkDataComponents.TABLE_ONLY_ENCHANTS);
							List<ItemStack> items = getItemsForEnchantment(ed.enchantment, tableOnly, mc.level.registryAccess());
							int itemCount = items.size();
							int lines = (int) Math.ceil((double) itemCount / 10.0);

							int len = 3 + Math.min(10, itemCount) * 9;
							tooltip.add(tooltipIndex + 1, Either.right(new EnchantedBookComponent(len, lines * 10, ed.enchantment, tableOnly)));
							break;
						}
					}
				}
			}
		}
	}

	private static List<ItemStack> getItemsForEnchantment(Holder<Enchantment> e, boolean onlyForTable, HolderLookup.Provider ra) {
		List<ItemStack> list = new ArrayList<>();

		for(ItemStack stack : getTestItems()) {
			Item item = stack.getItem();
			if(item instanceof IDisableable<?> disableable && !disableable.isEnabled())
				continue;

			if(!stack.isEmpty() && stack.supportsEnchantment(e)) {
				if((!stack.isPrimaryItemFor(e) || !stack.isEnchantable() || Quark.ZETA.itemExtensions.get(stack).getEnchantmentValueZeta(stack) <= 0))
					continue;
				list.add(stack);
			}
		}

		if(onlyForTable) {
			list.add(Items.BOOK.getDefaultInstance());
		}

		e.unwrapKey().ifPresent(key -> list.addAll(getAdditionalStacks(ra).get(key)));

		return list;
	}

	private static List<EnchantmentInstance> getEnchantedBookEnchantments(ItemStack stack) {
		ItemEnchantments enchantments;
		if (stack.has(DataComponents.ENCHANTMENTS) && !stack.get(DataComponents.ENCHANTMENTS).isEmpty()) {
			enchantments = stack.get(DataComponents.ENCHANTMENTS);
		} else if (stack.has(DataComponents.STORED_ENCHANTMENTS) && !stack.get(DataComponents.STORED_ENCHANTMENTS).isEmpty()) {
			enchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
		} else if (stack.has(QuarkDataComponents.TOME_ENCHANTMENTS) && !stack.get(QuarkDataComponents.TOME_ENCHANTMENTS).isEmpty()) {
			enchantments = stack.get(QuarkDataComponents.TOME_ENCHANTMENTS);
		} else {
			return List.of();
		}


		List<EnchantmentInstance> retList = new ArrayList<>(enchantments.size());

		for(Holder<Enchantment> enchantment : enchantments.keySet()) {
			if(enchantment != null) {
				int level = enchantments.getLevel(enchantment);
				retList.add(new EnchantmentInstance(enchantment, level));
			}
		}

		return retList;
	}

	private static Multimap<ResourceKey<Enchantment>, ItemStack> getAdditionalStacks(HolderLookup.Provider ra) {
		if (additionalStacks == null) {
			additionalStacks = computeAdditionalStacks(ra);
		}
		return additionalStacks;
	}

	public static List<ItemStack> getTestItems() {
		if (testItems == null) {
			testItems = computeTestItems();
		}
		return testItems;
	}

	private static List<ItemStack> computeTestItems() {
		return ImprovedTooltipsModule.enchantingStacks.stream()
				.map(ResourceLocation::parse)
				.map(BuiltInRegistries.ITEM::get)
				.filter(i -> i != Items.AIR)
				.map(ItemStack::new)
				.toList();
	}

	private static Multimap<ResourceKey<Enchantment>, ItemStack> computeAdditionalStacks(HolderLookup.Provider ra) {
		Multimap<ResourceKey<Enchantment>, ItemStack> additionalStacks = HashMultimap.create();
		var enchantments = ra.lookupOrThrow(Registries.ENCHANTMENT);

		for(Holder<Item> item : BuiltInRegistries.ITEM.getTagOrEmpty(ImprovedTooltipsModule.ENCHANTING_TOOLTIP_ITEMS)) {
			if(getTestItems().stream().anyMatch(s -> s.is(item)))
				continue;

			ItemStack stack = item.value().getDefaultInstance();
			enchantments.listElements()
					.filter(e -> stack.supportsEnchantment(e) && stack.isPrimaryItemFor(e))
					.forEach(
							ench -> additionalStacks.put(ench.key(), stack));

		}

		for(String s : ImprovedTooltipsModule.enchantingAdditionalStacks) {
			if(!s.contains("="))
				continue;

			String[] tokens = s.split("=");
			String left = tokens[0];
			String right = tokens[1];

			enchantments.get(ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse(left)))
					.ifPresent(ench -> {
						for(String itemId : right.split(",")) {
							BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(itemId)).ifPresent(item ->
									additionalStacks.put(ench.key(), item.getDefaultInstance()));
						}
					});
		}
		return additionalStacks;
	}

	public record EnchantedBookComponent(int width, int height,
			Holder<Enchantment> enchantment, boolean tableOnly) implements ClientTooltipComponent, TooltipComponent {

		@Override
		public void renderImage(@NotNull Font font, int tooltipX, int tooltipY, @NotNull GuiGraphics guiGraphics) {
			PoseStack pose = guiGraphics.pose();

			pose.pushPose();
			pose.translate(tooltipX, tooltipY, 0);
			pose.scale(0.5f, 0.5f, 1.0f);
			List<ItemStack> items = getItemsForEnchantment(enchantment, tableOnly, Minecraft.getInstance().level.registryAccess());
			int drawn = 0;
			for(ItemStack testStack : items) {
				guiGraphics.renderItem(testStack, 6 + (drawn % 10) * 18, (drawn / 10) * 20);
				drawn++;
			}

			pose.popPose();
			RenderSystem.applyModelViewMatrix();
		}

		@Override
		public int getHeight() {
			return height;
		}

		@Override
		public int getWidth(@NotNull Font font) {
			return width;
		}

	}
}
