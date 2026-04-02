package com.plexescor.computechunks;

import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.*;

//Java shit
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ComputeChunksClient implements ClientModInitializer {

	public static int computeProgram = -1;
	public static int cpuCount;

	public static List<Long> windows = new ArrayList<>();
	public static AtomicLong currentWindow = new AtomicLong(0);

	//Maps thread ID to its own specific window.
	public static ConcurrentHashMap<Long, Long> threadAndWindowId = new ConcurrentHashMap<>();

	public static ConcurrentHashMap<Long, Object> windowLocks = new ConcurrentHashMap<>();

	public boolean hasInitialisedWindows = false;
	@Override
	public void onInitializeClient() {

		LevelRenderEvents.END_MAIN.register(context -> {
			//This code runs on MC's render thread after context is creating and window is init'ed

			if(!hasInitialisedWindows)
			{
				cpuCount = Runtime.getRuntime().availableProcessors();
//				System.out.println(cpuCount);

				long mainContext = GLFW.glfwGetCurrentContext();

				GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
				for (int i = 0; i < cpuCount; i++)
				{
					//Not 0x0 because GLFW gives error of invalid window size
					long win = GLFW.glfwCreateWindow(1, 1, "", 0, mainContext);
					windows.add(win);
					windowLocks.put(win, new Object());
				}
				System.out.println(windows.size());

				hasInitialisedWindows = true;
			}


			if (computeProgram != -1) return;
			String shaderSource;
			try {
				shaderSource = new String(
						ComputeChunksClient.class.getResourceAsStream("/test.glsl").readAllBytes()
				);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}

			int shader = GL43.glCreateShader(GL43.GL_COMPUTE_SHADER);
			GL43.glShaderSource(shader, shaderSource);
			GL43.glCompileShader(shader);

			computeProgram = GL43.glCreateProgram();
			GL43.glAttachShader(computeProgram, shader);
			GL43.glLinkProgram(computeProgram);
			GL43.glDeleteShader(shader);
		});
	}
}