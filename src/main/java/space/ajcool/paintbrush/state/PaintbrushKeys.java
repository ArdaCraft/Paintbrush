package space.ajcool.paintbrush.state;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import space.ajcool.paintbrush.Paintbrush;
import space.ajcool.paintbrush.config.PaintbrushConfig;

/**
 * Manages keybindings for the Paintbrush mod.
 * Registers the filter foliage toggle key (default: N) and its event handler,
 * plus the Paint Knife height modifier (default: X) and shape/variant modifier (default: Y).
 */
@Environment(EnvType.CLIENT)
public final class PaintbrushKeys {

    /** Keybinding for toggling foliage filtering. */
    private static KeyMapping filterFoliage;

    /** Rebindable modifier for stepping block height while clicking with the Paint Knife. */
    private static KeyMapping editHeight;

    /** Rebindable modifier for stepping block shape/random while clicking with the Paint Knife. */
    private static KeyMapping editShape;

    /**
     * Private constructor to prevent instantiation.
     */
    private PaintbrushKeys() {
    }

    /**
     * Registers all paintbrush keybindings and their event handlers.
     * The filter foliage key defaults to N and toggles FILTER_FOLIAGE config.
     */
    public static void register() {
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Paintbrush.ModID, "paintbrush"));

        filterFoliage = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.paintbrush.filter_foliage",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                category
        ));

        editHeight = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.paintbrush.edit_height",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                category
        ));

        editShape = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.paintbrush.edit_shape",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_Y,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(_ ->
        {
            while (filterFoliage.consumeClick()) {
                PaintbrushConfig.FILTER_FOLIAGE = !PaintbrushConfig.FILTER_FOLIAGE;
                PaintbrushConfig.save();
            }
        });
    }

    /** Returns whether the player is holding the Paint Knife height modifier. */
    public static boolean isEditHeightHeld() {
        return editHeight != null && editHeight.isDown();
    }

    /** Returns whether the player is holding the Paint Knife shape/variant modifier. */
    public static boolean isEditShapeHeld() {
        return editShape != null && editShape.isDown();
    }
}
