package dev.aurora.client.util;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.util.Util;

/** Counts mouse clicks within the last second. Fed by MouseHandlerMixin. */
public final class CpsTracker {
	private static final Deque<Long> LEFT = new ArrayDeque<>();
	private static final Deque<Long> RIGHT = new ArrayDeque<>();

	private CpsTracker() {
	}

	public static synchronized void onLeftClick() {
		LEFT.addLast(Util.getMillis());
	}

	public static synchronized void onRightClick() {
		RIGHT.addLast(Util.getMillis());
	}

	public static synchronized int left() {
		return count(LEFT);
	}

	public static synchronized int right() {
		return count(RIGHT);
	}

	private static int count(Deque<Long> clicks) {
		long cutoff = Util.getMillis() - 1000L;
		while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) clicks.removeFirst();
		return clicks.size();
	}
}
