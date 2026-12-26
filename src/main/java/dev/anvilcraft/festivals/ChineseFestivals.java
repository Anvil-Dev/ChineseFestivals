package dev.anvilcraft.festivals;

import com.mojang.logging.LogUtils;
import dev.anvilcraft.festivals.client.model.LoongBoatModel;
import dev.anvilcraft.festivals.commands.DebugCommands;
import dev.anvilcraft.festivals.features.Features;
import dev.anvilcraft.festivals.features.IFeature;
import dev.anvilcraft.festivals.festivals.Festivals;
import dev.anvilcraft.festivals.festivals.IFestival;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

@Mod(value = ChineseFestivals.MOD_ID, dist = Dist.CLIENT)
public class ChineseFestivals {
    public static final String MOD_ID = "chinese_festivals";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static ChineseFestivalsContext context = new ChineseFestivalsContext();
    public static final String FEATURES_CONFIG = "features";
    public static @Nullable IFestival debugFestival = null;

    public ChineseFestivals(IEventBus modEventBus, ModContainer modContainer) {
        ChineseFestivals.ChineseFestivalsContext context = new ChineseFestivals.ChineseFestivalsContext();
        context.configPath = FMLPaths.CONFIGDIR.get();
        ChineseFestivals.init(context);
        modEventBus.addListener(this::onRegisterStandaloneModels);
        modEventBus.addListener(this::onRegisterLayerDefinitions);
        NeoForge.EVENT_BUS.register(this);
    }

    public static void init(ChineseFestivalsContext context) {
        ChineseFestivals.context = context;
        Festivals.refresh();
        LOGGER.info("ChineseFestivals initialized");
    }

    private void onRegisterStandaloneModels(ModelEvent.RegisterStandalone event) {
        for (Supplier<IFeature> featureSupplier : Features.FEATURES) {
            featureSupplier.get();
        }
        for (Map.Entry<Identifier, StandaloneModelKey<BlockStateModel>> entry : IFeature.BLOCK_MODEL_REGISTER.entrySet()) {
            event.register(entry.getValue(), SimpleUnbakedStandaloneModel.blockStateModel(entry.getKey().withPrefix("block/")));
        }
    }

    private void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LoongBoatModel.LAYER_LOCATION, LoongBoatModel::createBodyModel);
        event.registerLayerDefinition(LoongBoatModel.WATER_PATCH_LAYER_LOCATION, LoongBoatModel::createWaterPatch);
    }

    @SubscribeEvent
    public void registerCommand(RegisterClientCommandsEvent event) {
        DebugCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        if (minecraft.level.getGameTime() % 600 == 0) {
            new Thread(Festivals::refresh).start();
        }
        if (Festivals.hasChanged) {
            Festivals.hasChanged = false;
            minecraft.levelExtractor.allChanged();
        }
    }

    public static Identifier of(String id) {
        return Identifier.fromNamespaceAndPath(ChineseFestivals.MOD_ID, id);
    }

    public static IFeature getOrCreateFeature(String id, BiFunction<String, IFestival[], IFeature> featureGenerator) {
        File featureFile = getFeatureFile(id);
        if (!featureFile.isFile()) {
            IFeature feature = featureGenerator.apply(id, new IFestival[]{});
            try {
                if (!featureFile.createNewFile()) {
                    throw new IOException();
                }
                try (FileWriter writer = new FileWriter(featureFile)) {
                    Features.GSON.toJson(feature, IFeature.class, writer);
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to create feature file", e);
            }
            return feature;
        }
        try (FileReader reader = new FileReader(featureFile)) {
            return Features.GSON.fromJson(reader, IFeature.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read feature file", e);
        }
    }

    private static File getFeatureFile(String id) {
        if (ChineseFestivals.context.configPath == null) {
            throw new RuntimeException("ChineseFestivals context not initialized");
        }
        Path featurePath = ChineseFestivals.context.configPath.resolve(MOD_ID).resolve(ChineseFestivals.FEATURES_CONFIG);
        File featurePathFile = featurePath.toFile();
        if (!featurePathFile.isDirectory() && !featurePath.toFile().mkdirs()) {
            throw new RuntimeException("Failed to create feature directory");
        }
        return featurePath.resolve("%s.json".formatted(id)).toFile();
    }

    public static class ChineseFestivalsContext {
        public @Nullable Path configPath = new File(".").toPath().resolve("config");
    }
}
