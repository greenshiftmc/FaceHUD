package com.greenshiftmc.facehud;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.Deadmau5EarsLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class FaceHudContext {
    private static final Set<AvatarRenderState> PORTRAIT_STATES =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static PlayerModel lastIsolatedModel;
    private static int renderingPortraitDepth = 0;

    public static void beginPortraitRender() {
        renderingPortraitDepth++;
    }

    public static void endPortraitRender() {
        if (renderingPortraitDepth > 0) {
            renderingPortraitDepth--;
        }
    }

    public static boolean isRenderingPortrait() {
        return renderingPortraitDepth > 0;
    }

    private static boolean punchyLookedUp = false;
    private static Method punchyEnterGuiDoll;
    private static Method punchyLeaveGuiDoll;

    private static boolean spatialLookedUp = false;
    private static Field spatialExtractingScreenField;

    private static boolean etfEmfLookedUp = false;
    private static Field emfIsInGuiField;
    private static Class<?> holdsEtfStateClass;
    private static Method holdsEtfGetStateMethod;
    private static Method etfMountMethod;
    private static Method etfMountNoneMethod;
    private static Method etfUnMountMethod;

    private FaceHudContext() {}

    public static void markPortrait(AvatarRenderState state) {
        if (state != null) {
            PORTRAIT_STATES.add(state);
        }
    }

    public static boolean isPortraitState(EntityRenderState state) {
        return state instanceof AvatarRenderState avatarState && PORTRAIT_STATES.contains(avatarState);
    }

    public static void trackIsolatedModel(PlayerModel model) {
        lastIsolatedModel = model;
    }

    public static void restoreIsolatedModel() {
        PlayerModel model = lastIsolatedModel;
        if (model == null) {
            return;
        }
        lastIsolatedModel = null;
        restoreModelVisibility(model);
    }

    public static void restoreModelVisibility(PlayerModel model) {
        if (model == null) {
            return;
        }
        model.root().visible = true;
        model.head.visible = true;
        model.hat.visible = true;
        model.body.visible = true;
        model.rightArm.visible = true;
        model.leftArm.visible = true;
        model.rightLeg.visible = true;
        model.leftLeg.visible = true;
        model.jacket.visible = true;
        model.leftSleeve.visible = true;
        model.rightSleeve.visible = true;
        model.leftPants.visible = true;
        model.rightPants.visible = true;
    }

    public static boolean shouldRenderLayer(RenderLayer<?, ?> layer) {
        if (layer == null) {
            return false;
        }
        String className = layer.getClass().getName();
        if (className.endsWith(".FaceLayer")) {
            return true;
        }
        FaceHudConfig cfg = FaceHudConfig.get();
        if (!cfg.hideArmor) {
            if (layer instanceof HumanoidArmorLayer<?, ?, ?> || layer instanceof CustomHeadLayer<?, ?>) {
                return true;
            }
        }
        if (cfg.showHat) {
            if (layer instanceof Deadmau5EarsLayer) {
                return true;
            }
            if (className.contains("skinlayers") && className.contains("Head")) {
                return true;
            }
        }
        return false;
    }

    private static void initPunchyBridge() {
        if (punchyLookedUp) {
            return;
        }
        punchyLookedUp = true;
        try {
            Class<?> tracker = Class.forName("punchymoves.client.render.AvatarRenderStateTracker");
            punchyEnterGuiDoll = tracker.getMethod("enterGuiDoll");
            punchyLeaveGuiDoll = tracker.getMethod("leaveGuiDoll");
        } catch (Throwable ignored) {
            punchyEnterGuiDoll = null;
            punchyLeaveGuiDoll = null;
        }
    }

    public static void enterExternalGuiDoll() {
        initPunchyBridge();
        if (punchyEnterGuiDoll != null) {
            try {
                punchyEnterGuiDoll.invoke(null);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void leaveExternalGuiDoll() {
        if (punchyLeaveGuiDoll != null) {
            try {
                punchyLeaveGuiDoll.invoke(null);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void initSpatialGuiBridge() {
        if (spatialLookedUp) {
            return;
        }
        spatialLookedUp = true;
        try {
            Class<?> rendererClass = Class.forName("org.tastytrash.spatialGUI.render.SpatialGUIRenderer");
            Field field = rendererClass.getDeclaredField("isExtractingScreen");
            field.setAccessible(true);
            spatialExtractingScreenField = field;
        } catch (Throwable ignored) {
            spatialExtractingScreenField = null;
        }
    }

    public static boolean enterSpatialGuiExtract() {
        initSpatialGuiBridge();
        if (spatialExtractingScreenField == null) {
            return false;
        }
        try {
            boolean prev = spatialExtractingScreenField.getBoolean(null);
            spatialExtractingScreenField.setBoolean(null, true);
            return prev;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void leaveSpatialGuiExtract(boolean prev) {
        if (spatialExtractingScreenField == null) {
            return;
        }
        try {
            spatialExtractingScreenField.setBoolean(null, prev);
        } catch (Throwable ignored) {
        }
    }

    private static void initEtfEmfBridge() {
        if (etfEmfLookedUp) {
            return;
        }
        etfEmfLookedUp = true;
        try {
            Class<?> emfState = Class.forName("traben.entity_model_features.models.animation.state.EMFState");
            emfIsInGuiField = emfState.getField("isInGui");
        } catch (Throwable ignored) {
            emfIsInGuiField = null;
        }
        try {
            holdsEtfStateClass = Class.forName("traben.entity_texture_features.features.state.HoldsETFRenderState");
            holdsEtfGetStateMethod = holdsEtfStateClass.getMethod("etf$getState");
            Class<?> etfStateClass = Class.forName("traben.entity_texture_features.features.state.ETFState");
            Class<?> etfEntityRenderStateClass = Class.forName("traben.entity_texture_features.features.state.ETFEntityRenderState");
            etfMountMethod = etfStateClass.getMethod("mount", etfEntityRenderStateClass);
            etfMountNoneMethod = etfStateClass.getMethod("mountNone");
            etfUnMountMethod = etfStateClass.getMethod("unMount");
        } catch (Throwable ignored) {
            holdsEtfStateClass = null;
            holdsEtfGetStateMethod = null;
            etfMountMethod = null;
            etfMountNoneMethod = null;
            etfUnMountMethod = null;
        }
    }

    public static boolean enterEtfEmfGui(EntityRenderState state) {
        initEtfEmfBridge();
        boolean prevInGui = false;
        if (emfIsInGuiField != null) {
            try {
                prevInGui = emfIsInGuiField.getBoolean(null);
                emfIsInGuiField.setBoolean(null, true);
            } catch (Throwable ignored) {
            }
        }
        if (etfMountMethod != null && etfMountNoneMethod != null) {
            try {
                Object etfState = null;
                if (state != null && holdsEtfStateClass != null && holdsEtfStateClass.isInstance(state)) {
                    etfState = holdsEtfGetStateMethod.invoke(state);
                }
                if (etfState != null) {
                    etfMountMethod.invoke(null, etfState);
                } else {
                    etfMountNoneMethod.invoke(null);
                }
            } catch (Throwable ignored) {
            }
        }
        return prevInGui;
    }

    public static void leaveEtfEmfGui(boolean prevInGui) {
        if (etfUnMountMethod != null) {
            try {
                etfUnMountMethod.invoke(null);
            } catch (Throwable ignored) {
            }
        }
        if (emfIsInGuiField != null) {
            try {
                emfIsInGuiField.setBoolean(null, prevInGui);
            } catch (Throwable ignored) {
            }
        }
    }
}