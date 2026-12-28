package dev.u0addons.feature.container;

import java.util.HashSet;
import java.util.Set;

/** Owned by the container screen, so resizing can rebuild widgets without losing releases. */
public final class ContainerClicks {
    public interface Host {
        ContainerClicks u0addons$clicks();
    }

    private boolean overlayClicked;
    private final Set<Integer> gardenButtons = new HashSet<>();

    public void overlayClick() { overlayClicked = true; }

    public boolean slotDoubleClick(boolean doubled) {
        boolean result = doubled && !overlayClicked;
        overlayClicked = false;
        return result;
    }

    public void gardenClick(int button) {
        gardenButtons.add(button);
        overlayClick();
    }

    public boolean gardenPressed() { return !gardenButtons.isEmpty(); }
    public boolean gardenHeld(int button) { return gardenButtons.contains(button); }
    public boolean releaseGarden(int button) { return gardenButtons.remove(button); }

    public void clear() {
        overlayClicked = false;
        gardenButtons.clear();
    }
}
