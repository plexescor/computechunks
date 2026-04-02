package com.plexescor.computechunks.mixin.client;

import com.plexescor.computechunks.ComputeChunksClient;

import com.mojang.authlib.minecraft.client.MinecraftClient;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.RemoteSlot;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.lwjgl.BufferUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.FloatBuffer;

@Mixin(NoiseBasedChunkGenerator.class)
public class ChunkGenerator {

    @Inject(at = @At("HEAD"), method = "doFill")
    private void doFill(final Blender blender,
                        final StructureManager structureManager,
                        final RandomState randomState,
                        final ChunkAccess centerChunk,
                        final int cellMinY,
                        final int cellCountY,
                        CallbackInfoReturnable<ChunkAccess> cir)
    {
        if(ComputeChunksClient.computeProgram == -1) return;

        long threadId = Thread.currentThread().threadId();
        long win;
        if(ComputeChunksClient.threadAndWindowId.containsKey(threadId))
        {
            win = ComputeChunksClient.threadAndWindowId.get(threadId);
            GLFW.glfwMakeContextCurrent(win);
            GL.createCapabilities();
        }

        else
        {
            long idx = ComputeChunksClient.currentWindow.getAndIncrement();
            long windowHandle = ComputeChunksClient.windows.get((int) idx % ComputeChunksClient.cpuCount);

            ComputeChunksClient.threadAndWindowId.put(threadId, windowHandle);

            win = ComputeChunksClient.threadAndWindowId.get(threadId);
            GLFW.glfwMakeContextCurrent(win);
            GL.createCapabilities();

        }
        FloatBuffer input = BufferUtils.createFloatBuffer(2);
        System.out.println("X: " + centerChunk.getPos().x() + " Z: " + centerChunk.getPos().z());

        input.put(centerChunk.getPos().x());
        input.put(centerChunk.getPos().z());
        input.flip();


        synchronized(ComputeChunksClient.windowLocks.get(win))
        {
            GL43.glUseProgram(ComputeChunksClient.computeProgram);
            int inputBuffer = GL15.glGenBuffers();
            GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER, inputBuffer);
            GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER, 14, inputBuffer);
            GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER, input, GL20.GL_DYNAMIC_DRAW);

            int outputBuffer = GL15.glGenBuffers();
            GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER, outputBuffer);
            GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER, 15, outputBuffer);
            GL15.glBufferData(GL43.GL_SHADER_STORAGE_BUFFER, 4, GL20.GL_DYNAMIC_READ);


            GL43.glDispatchCompute(1, 1, 1);
            GL43.glMemoryBarrier(GL43.GL_SHADER_STORAGE_BARRIER_BIT);


            FloatBuffer output = BufferUtils.createFloatBuffer(1);
            GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER, outputBuffer);
            GL15.glGetBufferSubData(GL43.GL_SHADER_STORAGE_BUFFER, 0, output);

            System.out.println("RESULT: " + output.get(0));

            GL15.glDeleteBuffers(inputBuffer);
            GL15.glDeleteBuffers(outputBuffer);

            GLFW.glfwMakeContextCurrent(0);
        }

    }

}

