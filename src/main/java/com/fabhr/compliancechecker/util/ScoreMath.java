package com.fabhr.compliancechecker.util;

public final class ScoreMath {

	private ScoreMath() {
	}

	public static double round1(double value) {
		return Math.round(value * 10.0) / 10.0;
	}
}
