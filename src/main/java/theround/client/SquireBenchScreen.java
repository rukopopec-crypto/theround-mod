package theround.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import theround.ItemConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Верстак оруженосца. Настраивает предмет в главной руке:
 * кулдаун, точный урон, "только по киллеру", эффект (скорость/замедление/огонь),
 * длительность/сила/урон огня, полная защита брони, след ботинок, эффект левой руки,
 * длительность лужи, скорость спидхака.
 */
public class SquireBenchScreen extends Screen {
    private static final String[] EFFECT_NAMES = {"Нет", "Скорость", "Замедление", "Огонь (чёрный)"};

    private final String itemName;
    private final ItemConfig initial;

    private TextFieldWidget fCooldown, fDamage, fDuration, fAmplifier, fFireDps, fSpeed, fPuddle;
    private boolean killerOnly, fullProtection, trail, leftHand;
    private int effectType;
    private final List<Label> labels = new ArrayList<>();

    private record Label(String text, int x, int y, int color) {}

    public SquireBenchScreen(ItemStack target, ItemConfig initial) {
        super(Text.literal("Верстак оруженосца"));
        this.initial = initial;
        this.itemName = target.getName().getString();
        this.killerOnly = initial.killerOnly();
        this.fullProtection = initial.fullProtection();
        this.trail = initial.trail();
        this.leftHand = initial.leftHandEffect();
        this.effectType = initial.effectType();
    }

    private TextFieldWidget addField(int x, int y, String value) {
        TextFieldWidget w = new TextFieldWidget(this.textRenderer, x, y, 70, 18, Text.literal(""));
        w.setText(value);
        w.setMaxLength(16);
        addDrawableChild(w);
        return w;
    }

    private void addToggle(int x, int y, String label, boolean val, Runnable flip) {
        ButtonWidget b = ButtonWidget.builder(Text.literal(label + ": " + (val ? "ДА" : "нет")),
                btn -> {
                    flip.run();
                    btn.setMessage(Text.literal(label + ": " + (val2State(label) ? "ДА" : "нет")));
                }).dimensions(x, y, 148, 18).build();
        addDrawableChild(b);
    }

    private boolean val2State(String label) {
        return switch (label) {
            case "Только по киллеру" -> killerOnly;
            case "Полная защита" -> fullProtection;
            case "Хакнутый след" -> trail;
            case "Эффект левой руки" -> leftHand;
            default -> false;
        };
    }

    @Override
    protected void init() {
        int x0 = this.width / 2 - 155;
        int y = 44;
        labels.clear();

        // строка 1: кулдаун (сек) и точный урон
        labels.add(new Label("Кулдаун, с:", x0, y + 5, 0xFFFFFF));
        fCooldown = addField(x0 + 75, y, String.valueOf(Math.max(initial.cooldownTicks(), 0) / 20));
        labels.add(new Label("Точный урон:", x0 + 160, y + 5, 0xFFFFFF));
        fDamage = addField(x0 + 235, y, trimF(initial.damage()));

        y += 26;
        // строка 2: тип эффекта, длительность, сила
        addDrawableChild(ButtonWidget.builder(Text.literal("Эффект: " + EFFECT_NAMES[effectType]), b -> {
            effectType = (effectType + 1) % 4;
            b.setMessage(Text.literal("Эффект: " + EFFECT_NAMES[effectType]));
        }).dimensions(x0, y, 145, 18).build());
        labels.add(new Label("Сек:", x0 + 150, y + 5, 0xFFFFFF));
        fDuration = addField(x0 + 178, y, String.valueOf(initial.effectDurationSec()));
        labels.add(new Label("Сила:", x0 + 252, y + 5, 0xFFFFFF));
        fAmplifier = addField(x0 + 285, y, String.valueOf(initial.effectAmplifier()));

        y += 26;
        // строка 3: урон огня/с и скорость спидхака
        labels.add(new Label("Огонь, урон/с:", x0, y + 5, 0xFFFFFF));
        fFireDps = addField(x0 + 90, y, trimF(initial.fireDps()));
        labels.add(new Label("Скорость:", x0 + 175, y + 5, 0xFFFFFF));
        fSpeed = addField(x0 + 235, y, trimF(initial.speedhackSpeed()));

        y += 26;
        // строка 4: галочки (1 колонка)
        addToggle(x0, y, "Только по киллеру", killerOnly, () -> killerOnly = !killerOnly);
        addToggle(x0 + 160, y, "Полная защита", fullProtection, () -> fullProtection = !fullProtection);

        y += 24;
        addToggle(x0, y, "Хакнутый след", trail, () -> trail = !trail);
        addToggle(x0 + 160, y, "Эффект левой руки", leftHand, () -> leftHand = !leftHand);

        y += 26;
        // строка 5: длительность лужи
        labels.add(new Label("Лужа, сек:", x0, y + 5, 0xFFFFFF));
        fPuddle = addField(x0 + 75, y, String.valueOf(Math.max(1, initial.puddleDurationSec())));

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> saveAndClose())
                .dimensions(this.width / 2 - 60, this.height - 28, 120, 20).build());
    }

    private String trimF(float f) {
        return f == Math.floor(f) ? String.valueOf((int) f) : String.valueOf(f);
    }

    private int parseInt(TextFieldWidget w, int def) {
        try { return Integer.parseInt(w.getText().trim()); } catch (Exception e) { return def; }
    }

    private float parseFloat(TextFieldWidget w, float def) {
        try { return Float.parseFloat(w.getText().trim().replace(',', '.')); } catch (Exception e) { return def; }
    }

    private void saveAndClose() {
        ItemConfig cfg = new ItemConfig(
                Math.max(0, parseInt(fCooldown, 0)) * 20,
                Math.max(0, parseFloat(fDamage, 0)),
                killerOnly,
                effectType,
                Math.max(0, parseInt(fDuration, 0)),
                Math.max(0, parseInt(fAmplifier, 0)),
                Math.max(0, parseFloat(fFireDps, 1)),
                Math.max(0.1f, parseFloat(fSpeed, 2)),
                fullProtection,
                trail,
                leftHand,
                Math.max(1, parseInt(fPuddle, 10)));
        TheRoundClient.sendConfig(cfg);
        this.close();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Настраивается предмет в главной руке: " + itemName),
                this.width / 2, 28, 0xAAAAAA);
        for (Label l : labels) ctx.drawTextWithShadow(this.textRenderer, l.text(), l.x(), l.y(), l.color());
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
