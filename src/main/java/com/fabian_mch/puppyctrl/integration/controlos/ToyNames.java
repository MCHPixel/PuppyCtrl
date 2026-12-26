package com.fabian_mch.puppyctrl.integration.controlos;

public final class ToyNames {
    private ToyNames() {} // Prevents instantiating the class because usually Java makes a public ToyNames() {} so you could do new ToyNames()

    public static final String CLICKER_TOY = "clicker.trigger";
    public static final String AUDIO_TOY = "audio.play";
    public static final String OVERLAY_TOY = "overlay.send";
    public static final String OVERLAY_UPDATE = "overlay.update";
    public static final String TEXT_TOY = "text.send";
    public static final String TEXT_COUNTDOWN = "text.countdown";
    public static final String POLL_TOY = "group.poll";
    public static final String IMAGE_TOY = "image.send";
    public static final String KEYBOARD_TOY = "keyboard.gag";
    public static final String KEYBOARD_KILL = "keyboard.gag.kill";
    public static final String KEYBOARD_FORBIDDEN = "keyboard.forbidden";
    public static final String KEYBOARD_FORBIDDEN_KILL = "keyboard.forbidden.kill";
    public static final String KEYBOARD_REPEAT = "keyboard.repeat";
    public static final String SHOCKER_SHOCK = "shocker.shock";
    public static final String SHOCKER_VIBRATE = "shocker.vibrate";
    public static final String SHOCKER_SOUND = "shocker.sound";
    public static final String TOY_USE = "toy.use";
}