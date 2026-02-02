package com.renderoptimizer.config;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class EntityLodOverridesScreen extends Screen {
	private final Screen parent;
	private final RenderConfig config;
	private final List<OverrideEntry> entries = new ArrayList<>();
	private int scrollOffset = 0;
	private TextFieldWidget selectedEntityField;
	private TextFieldWidget selectedMinSizeField;
	private TextFieldWidget selectedDistMultField;

	public EntityLodOverridesScreen(Screen parent, RenderConfig config) {
		super(Text.literal("Entity LOD Overrides"));
		this.parent = parent;
		this.config = config;
		
		// Load existing overrides
		config.entityLodMinSizeOverrides.forEach((entity, minSize) -> {
			Double distMult = config.entityLodDistanceMultiplierOverrides.getOrDefault(entity, 1.0);
			entries.add(new OverrideEntry(entity, minSize, distMult));
		});
	}

	@Override
	protected void init() {
		super.init();

		int y = 30;
		int entryHeight = 24;
		int maxVisible = (this.height - 100) / entryHeight;

		// Draw header
		addDrawableChild(ButtonWidget.builder(Text.literal("Entity Type"), button -> {})
			.dimensions(10, y, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Min Size"), button -> {})
			.dimensions(120, y, 80, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("LOD Distance"), button -> {})
			.dimensions(210, y, 80, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Action"), button -> {})
			.dimensions(300, y, 80, 20).build());

		y += entryHeight;

		// Draw entries
		for (int i = scrollOffset; i < Math.min(scrollOffset + maxVisible, entries.size()); i++) {
			OverrideEntry entry = entries.get(i);
			final int index = i;

			addDrawableChild(ButtonWidget.builder(Text.literal(entry.entityType), button -> {})
				.dimensions(10, y, 100, 20).build());
			addDrawableChild(ButtonWidget.builder(Text.literal(String.format("%.2f", entry.minSize)), button -> {})
				.dimensions(120, y, 80, 20).build());
			addDrawableChild(ButtonWidget.builder(Text.literal(String.format("%.2f", entry.distMultiplier)), button -> {})
				.dimensions(210, y, 80, 20).build());
			addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), button -> {
				entries.remove(index);
				rebuild();
			}).dimensions(300, y, 80, 20).build());

			y += entryHeight;
		}

		// Add new entry section
		y += 10;
		addDrawableChild(ButtonWidget.builder(Text.literal("+ Add New Override"), button -> {
			entries.add(new OverrideEntry("minecraft:pig", 0.6, 0.7));
			rebuild();
		}).dimensions(10, y, 150, 20).build());

		// Save button
		addDrawableChild(ButtonWidget.builder(Text.literal("Save"), button -> {
			saveOverrides();
			if (this.client != null) {
				this.client.setScreen(parent);
			}
		}).dimensions(this.width / 2 - 40, this.height - 30, 80, 20).build());

		// Back button
		addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> {
			if (this.client != null) {
				this.client.setScreen(parent);
			}
		}).dimensions(this.width - 90, this.height - 30, 80, 20).build());
	}

	private void rebuild() {
		this.clearChildren();
		this.init();
	}

	private void saveOverrides() {
		config.entityLodMinSizeOverrides.clear();
		config.entityLodDistanceMultiplierOverrides.clear();
		for (OverrideEntry entry : entries) {
			config.entityLodMinSizeOverrides.put(entry.entityType, entry.minSize);
			config.entityLodDistanceMultiplierOverrides.put(entry.entityType, entry.distMultiplier);
		}
		config.save();
	}

	private static class OverrideEntry {
		String entityType;
		double minSize;
		double distMultiplier;

		OverrideEntry(String entityType, double minSize, double distMultiplier) {
			this.entityType = entityType;
			this.minSize = minSize;
			this.distMultiplier = distMultiplier;
		}
	}
}
