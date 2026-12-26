package dev.anvilcraft.festivals.features;

import dev.anvilcraft.festivals.ChineseFestivals;
import dev.anvilcraft.festivals.festivals.*;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public interface IFeature {
    Map<Identifier, Identifier> ITEM_MODEL_REGISTER = Collections.synchronizedMap(new HashMap<>());
    Map<Identifier, Identifier> BLOCK_MODEL_LOCATIONS = Collections.synchronizedMap(new HashMap<>());
    Map<Identifier, StandaloneModelKey<BlockStateModel>> BLOCK_MODEL_REGISTER = Collections.synchronizedMap(new HashMap<>());
    Map<Identifier, Supplier<Item>> ITEM_REGISTER = new HashMap<>();
    Map<Identifier, Supplier<PaintingVariant>> PAINTING_REGISTER = new HashMap<>();

    String getId();

    boolean isNow();

    default void registerItemModel(Identifier location) {
        IFeature.ITEM_MODEL_REGISTER.put(location, location);
    }

    default void registerBlockModel(Identifier location) {
        Identifier modelId = location.withPrefix("block/");
        IFeature.BLOCK_MODEL_LOCATIONS.put(location, modelId);
        IFeature.BLOCK_MODEL_REGISTER.putIfAbsent(location, new StandaloneModelKey<>(modelId::toString));
    }

    default Map<Item, Supplier<Identifier>> getItemReplace() {
        return Collections.emptyMap();
    }

    default Map<Item, Supplier<Item>> get3DFoodReplaceOld() {
        return Collections.emptyMap();
    }

    default Map<Item, Supplier<Identifier>> get3DFoodReplace() {
        return Collections.emptyMap();
    }

    default @Nullable Identifier getBlockReplace(BlockState blockState) {
        return null;
    }

    default Map<String, Supplier<String>> getTranslationReplace() {
        return Collections.emptyMap();
    }

    default @Nullable String getBlockTranslateReplace(Block block) {
        return null;
    }

    default @Nullable Identifier getItemFrameReplace(ItemFrame itemFrame, ItemStack innerItem) {
        return null;
    }

    default @Nullable Component getItemFrameTypeReplace(ItemFrame itemFrame) {
        return null;
    }

    default @Nullable PaintingVariant getPaintingReplace(Painting painting) {
        return null;
    }

    default @Nullable double[][] getFireworkParticle() {
        return null;
    }

    static Supplier<Item> createItem(String id, Item.Properties properties, ItemFactory.ItemCreator<Item> creator) {
        ItemFactory<Item> itemFactory = new ItemFactory<>(properties, creator);
        ITEM_REGISTER.put(ChineseFestivals.of(id), itemFactory);
        return itemFactory;
    }

    static PaintingVariant registerPainting(String id, int widthBlocks, int heightBlocks) {
        Identifier location = ChineseFestivals.of(id);
        PaintingVariant variant = new PaintingVariant(
            widthBlocks,
            heightBlocks,
            location,
            Optional.of(Component.translatable("painting." + ChineseFestivals.MOD_ID + "." + id + ".title")),
            Optional.of(Component.translatable("painting." + ChineseFestivals.MOD_ID + "." + id + ".author"))
        );
        IFeature.PAINTING_REGISTER.put(location, () -> variant);
        return variant;
    }

    static <T> @Nullable T execute(Function<IFeature, T> supplier) {
        for (Supplier<IFeature> feature : Features.FEATURES) {
            if (feature.get().isNow()) {
                T data = supplier.apply(feature.get());
                if (data == null) continue;
                return data;
            }
        }
        return null;
    }
}
