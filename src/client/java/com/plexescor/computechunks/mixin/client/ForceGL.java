package com.plexescor.computechunks.mixin.client;

import com.mojang.blaze3d.opengl.GlBackend;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(GlBackend.class)
public class ForceGL
{
    /**
     * @author Plexescor
     * @reason so that MC uses OGL 4.6
     */
    @Overwrite
    public void setWindowHints() {
        GLFW.glfwWindowHint(139265, 196609);
        GLFW.glfwWindowHint(139275, 221185);
        GLFW.glfwWindowHint(139266, 4); //Major
        GLFW.glfwWindowHint(139267, 6); //Minor
        GLFW.glfwWindowHint(139272, 204801);
        GLFW.glfwWindowHint(139270, 1);
    }
}
