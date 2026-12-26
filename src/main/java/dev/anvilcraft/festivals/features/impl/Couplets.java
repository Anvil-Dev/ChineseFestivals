package dev.anvilcraft.festivals.features.impl;

import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.features.Feature;
import dev.anvilcraft.festivals.features.IFeature;
import dev.anvilcraft.festivals.festivals.Festivals;
import dev.anvilcraft.festivals.festivals.IFestival;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.decoration.painting.PaintingVariants;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public class Couplets extends Feature {
    private static final PaintingVariant COUPLET_LEFT = IFeature.registerPainting("couplet_left", 1, 2);
    private static final PaintingVariant COUPLET_RIGHT = IFeature.registerPainting("couplet_right", 1, 2);
    private static final PaintingVariant COUPLET_TOP = IFeature.registerPainting("couplet_top", 2, 1);
    private static final PaintingVariant COUPLET_FU = IFeature.registerPainting("couplet_fu", 2, 2);

    public Couplets(String id, IFestival... enableTimes) {
        super(id, Festivals.CHINESE_SPRING_FESTIVAL);
        if (enableTimes.length > 0) {
            super.enableTimes.clear();
            super.enableTimes.addAll(List.of(enableTimes));
        }
    }

    public static boolean isCouplet(@Nullable PaintingVariant variant) {
        return variant != null && ChineseFestivals.MOD_ID.equals(variant.assetId().getNamespace());
    }

    @Override
    public @Nullable PaintingVariant getPaintingReplace(Painting painting) {
        Identifier location = painting.getVariant().unwrapKey().orElse(PaintingVariants.KEBAB).identifier();
        if ("minecraft".equals(location.getNamespace())) {
            switch (location.getPath()) {
                case "graham":
                    return COUPLET_LEFT;
                case "wanderer":
                    return COUPLET_RIGHT;
                case "creebet":
                    return COUPLET_TOP;
                case "bust":
                    return COUPLET_FU;
            }
        }
        return null;
    }

    @Override
    public Map<String, Supplier<String>> getTranslationReplace() {
        Map<String, Supplier<String>> map = new HashMap<>();
        map.put("painting.minecraft.graham.title", () -> "painting.chinese_festivals.couplet_left.title");
        map.put("painting.minecraft.graham.author", () -> "painting.chinese_festivals.couplet_left.author");
        map.put("painting.minecraft.wanderer.title", () -> "painting.chinese_festivals.couplet_right.title");
        map.put("painting.minecraft.wanderer.author", () -> "painting.chinese_festivals.couplet_right.author");
        map.put("painting.minecraft.creebet.title", () -> "painting.chinese_festivals.couplet_top.title");
        map.put("painting.minecraft.creebet.author", () -> "painting.chinese_festivals.couplet_top.author");
        map.put("painting.minecraft.bust.title", () -> "painting.chinese_festivals.couplet_fu.title");
        map.put("painting.minecraft.bust.author", () -> "painting.chinese_festivals.couplet_fu.author");
        return map;
    }
}
