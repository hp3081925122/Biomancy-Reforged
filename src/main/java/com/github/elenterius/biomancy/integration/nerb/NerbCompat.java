package com.github.elenterius.biomancy.integration.nerb;

import com.github.elenterius.biomancy.BiomancyMod;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.function.Consumer;

public final class NerbCompat {

	private static final Marker LOG_MARKER = MarkerManager.getMarker(NerbCompat.class.getSimpleName());
	private static final String NERB_API_CLASS = "it.hurts.shatterbyte.nerb.api.NERBApi";

	private NerbCompat() {}

	public static void init(Consumer<NerbHelper> helperSetter) {
		Method clientDisabled = null;
		Method serverDisabled = null;
		try {
			Class<?> apiClass = Class.forName(NERB_API_CLASS, false, NerbCompat.class.getClassLoader());
			clientDisabled = apiClass.getMethod("isClientRecipeBookDisabled");
			serverDisabled = apiClass.getMethod("isServerRecipeBookDisabled");
		}
		catch (ReflectiveOperationException e) {
			BiomancyMod.LOGGER.warn(LOG_MARKER, "Failed to resolve NERBApi; bypassing recipe book progression for Bio-Forge.", e);
		}
		helperSetter.accept(new NerbHelperImpl(clientDisabled, serverDisabled));
	}

	static final class NerbHelperImpl implements NerbHelper {

		private final @Nullable Method clientDisabled;
		private final @Nullable Method serverDisabled;

		NerbHelperImpl(@Nullable Method clientDisabled, @Nullable Method serverDisabled) {
			this.clientDisabled = clientDisabled;
			this.serverDisabled = serverDisabled;
		}

		@Override
		public boolean isClientRecipeBookDisabled() {
			return invokeBoolean(clientDisabled);
		}

		@Override
		public boolean isServerRecipeBookDisabled() {
			return invokeBoolean(serverDisabled);
		}

		private static boolean invokeBoolean(@Nullable Method method) {
			// 已确认加载 nerb 但无法反射读取 API 时，默认视为对应端配方书已禁用
			if (method == null) return true;
			try {
				return Boolean.TRUE.equals(method.invoke(null));
			}
			catch (ReflectiveOperationException e) {
				return true;
			}
		}

	}

}
