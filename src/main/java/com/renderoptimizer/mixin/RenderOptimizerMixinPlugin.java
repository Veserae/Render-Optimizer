package com.renderoptimizer.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

public class RenderOptimizerMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("RenderOptimizer");

    @Override
    public void onLoad(String mixinPackage) {
        LOGGER.info("Loading Render Optimizer Mixin Plugin");
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String mixinName = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        
        // Log loaded optimization mods for debugging
        if (mixinName.equals("CameraAccessor")) {
            LOGGER.info("=== Render Optimizer Mixin Detection ===");
            LOGGER.info("BadOptimizations: {}", isModLoaded("badoptimizations"));
            LOGGER.info("EntityCulling: {}", isModLoaded("entityculling"));
            LOGGER.info("MoreCulling: {}", isModLoaded("moreculling"));
            LOGGER.info("ImmediatelyFast: {}", isModLoaded("immediatelyfast"));
            LOGGER.info("Iris: {}", isModLoaded("iris"));
            LOGGER.info("========================================");
        }
        
        LOGGER.info("Attempting to apply mixin: {} to {}", mixinName, targetClassName);
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    private boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }
}
