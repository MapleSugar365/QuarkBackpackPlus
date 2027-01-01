package com.maplesugar365.quark_backpack_plus.mixin;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.neoforged.fml.loading.LoadingModList;

public class TaczMixinPlugin implements IMixinConfigPlugin {
    private static final String TACZ_MOD_ID = "tacz";
    private static final Logger LOGGER = LoggerFactory.getLogger("QuarkBackpackPlus");
    private boolean enabled;

    @Override
    public void onLoad(String mixinPackage) {
        LoadingModList modList = LoadingModList.get();
        String version = modList == null ? null : modList.getMods().stream()
                .filter(info -> TACZ_MOD_ID.equals(info.getModId()))
                .findFirst()
                .map(info -> info.getVersion().toString())
                .orElse(null);
        enabled = isSupportedVersion(version);
        if (version != null && !enabled) {
            LOGGER.warn("Skipping TACZ compatibility: unsupported version {}", version);
        }
    }

    private static boolean isSupportedVersion(String version) {
        if (version == null) {
            return false;
        }
        String[] parts = version.split("[.-]", 3);
        return parts.length >= 2 && "1".equals(parts[0]) && "2".equals(parts[1]);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return enabled;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
