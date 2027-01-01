package com.github.elenterius.biomancy.integration.nerb;

public sealed interface NerbHelper permits NerbCompat.NerbHelperImpl, NerbHelper.EmptyNerbHelper {

	NerbHelper EMPTY = new EmptyNerbHelper();

	boolean isClientRecipeBookDisabled();

	boolean isServerRecipeBookDisabled();

	final class EmptyNerbHelper implements NerbHelper {
		@Override
		public boolean isClientRecipeBookDisabled() {
			return false;
		}

		@Override
		public boolean isServerRecipeBookDisabled() {
			return false;
		}
	}

}
