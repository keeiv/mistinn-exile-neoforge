"""Brings the mod's code and resources over from the Fabric repository, ready for NeoForge.

    python scripts/sync_from_fabric.py [path to the Fabric checkout]   (default: ../MistinnExile)

The two versions share every line of the mod itself. What differs is only where the loader's API comes from: the
Fabric version imports Fabric API, and this one imports the platform layer kept here (life.shizune.mistinn.platform and
life.shizune.mistinn.client.platform), which offers the same shapes on NeoForge. So the sync copies the Fabric
version's main and client sources into src/main/java, rewriting each Fabric import (and each fully written Fabric
name) to the platform's, and copies its resources into src/main/resources. What is this repository's own is never
touched: the platform layer, the NeoForge glue (life.shizune.mistinn.neoforge), and the resources listed in OWN.

It also lists the classes that register something as they load (data kept on things, messages, registry entries), so
the NeoForge side can load them while registries are open: Fabric lets a registration come late, NeoForge does not.
A copied file is listed in .synced, so a file the Fabric side deletes is deleted here on the next sync. The Fabric commit
the sync was made from is kept in fabric.ref: CI syncs from that same commit, so the check gives the same answer every
time, and a scheduled check says when the Fabric side has moved on.
"""

import json
import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FABRIC = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "..", "MistinnExile"))
JAVA = os.path.join(HERE, "src", "main", "java")
RESOURCES = os.path.join(HERE, "src", "main", "resources")
MANIFEST = os.path.join(HERE, ".synced")
PACKAGE = os.path.join("life", "shizune", "mistinn")

# this repository's own: never copied over or deleted
OWN_JAVA = [os.path.join(PACKAGE, "platform"), os.path.join(PACKAGE, "client", "platform"), os.path.join(PACKAGE, "neoforge")]
OWN = ["META-INF", "mistinn.neoforge.mixins.json", "mistinn-neoforge", os.path.join("data", "neoforge"), os.path.join("data", "mistinn", "neoforge"),
    os.path.join("data", "mistinn", "loot_modifiers")]
# the Fabric side's own: never copied here
SKIP = ["fabric.mod.json"]

FABRIC_NAME = re.compile(r"\bnet\.fabricmc\.(?:fabric\.api\.|loader\.api\.|api\.)((?:[a-z0-9_]+\.)*)([A-Z]\w*)")
# the game's own methods that Fabric API's access wideners open to mods, and the platform's stand-ins for them
VANILLA = [("net.minecraft.client.gui.screens.MenuScreens.register(", "life.shizune.mistinn.client.platform.MenuScreens.register("),
    ("net.minecraft.client.renderer.entity.EntityRenderers.register(", "life.shizune.mistinn.client.platform.EntityRendererRegistry.register(")]
# where NeoForge's patched game differs from the one Fabric runs, the few lines of the mod that must differ with it:
# (file, what the Fabric side has, what it becomes here, why). A line the Fabric side no longer has stops the sync,
# so a patch never silently stops applying.
PATCHES = [
    ("life/shizune/mistinn/fix/VanillaFixes.java", "SOUND_LIMIT, ATOMIC_SAVE, TOTEM_TICK);", "SOUND_LIMIT, TOTEM_TICK);",
     "MC-312008 is dropped here (DROP), so its switch is not offered"),
    ("life/shizune/mistinn/mixin/SkeletonDrawMixin.java", "import net.minecraft.world.entity.monster.Monster;", "import net.minecraft.world.entity.Mob;",
     "NeoForge widens RangedBowAttackGoal's mob from a Monster to any Mob"),
    ("life/shizune/mistinn/mixin/SkeletonDrawMixin.java", "private Monster mob;", "private Mob mob;", "the same"),
    ("life/shizune/mistinn/client/mixin/AcousticsMixin.java", "@Inject(method = \"play\", at = @At(value = \"INVOKE\",",
     "@Inject(method = \"playWithoutEvent\", at = @At(value = \"INVOKE\",", "NeoForge moves SoundEngine.play's body into playWithoutEvent, after its sound event"),
    ("life/shizune/mistinn/mixin/ItemWearMixin.java",
     "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
     "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
     "NeoForge widens hurtAndBreak to any holder, and wear from a hand or slot goes that way, past the player's one"),
    ("life/shizune/mistinn/mixin/ItemWearMixin.java", "final @Nullable ServerPlayer player) {", "final @Nullable LivingEntity holder) {", "the same"),
    ("life/shizune/mistinn/mixin/ItemWearMixin.java", "if (player == null) {",
     "if (!(holder instanceof ServerPlayer player)) {", "the same"),
    ("life/shizune/mistinn/mixin/ItemWearMixin.java", "import net.minecraft.server.level.ServerPlayer;\n",
     "import net.minecraft.server.level.ServerPlayer;\nimport net.minecraft.world.entity.LivingEntity;\n", "the same"),
    ("life/shizune/mistinn/client/mixin/HeldNameMixin.java", "import net.minecraft.client.gui.GuiGraphicsExtractor;\n", "",
     "the quiet hook no longer takes the graphics it never used"),
    ("life/shizune/mistinn/client/mixin/HeldNameMixin.java", "@Inject(method = \"extractSelectedItemName\", at = @At(\"HEAD\"), cancellable = true)",
     "@Inject(method = \"extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;I)V\", at = @At(\"HEAD\"), cancellable = true)",
     "NeoForge draws the held item's name in an overload that takes how high it sits"),
    ("life/shizune/mistinn/client/mixin/HeldNameMixin.java", "mistinn$quietDuringUse(final GuiGraphicsExtractor graphics, final CallbackInfo ci)",
     "mistinn$quietDuringUse(final CallbackInfo ci)", "the same"),
    ("life/shizune/mistinn/client/mixin/HeldNameMixin.java", "@ModifyVariable(method = \"extractSelectedItemName\", at = @At(\"STORE\"), ordinal = 0)",
     "@ModifyVariable(method = \"extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;I)V\", at = @At(\"STORE\"), ordinal = 0)", "the same"),
]
# the Gilded edition's own mends for faults NeoForge has already mended: (mixin class, mixin list, why). The class is not
# copied and its name is taken out of the list, so it never looks for a call NeoForge has changed. A name the list no
# longer has stops the sync, as a patch does.
DROP = [
    ("life/shizune/mistinn/mixin/AtomicSaveMixin.java", "mistinn.mixins.json",
     "MC-312008: NeoForge already writes saved data beside its file and moves it into place (IOUtilities.writeNbtCompressed)"),
]
REGISTERS = re.compile(r"\b(AttachmentRegistry\.|Registry\.register(?:ForHolder)?\(|PayloadTypeRegistry\.)")


def rewrite(text):
    """Points every Fabric name at the platform layer's class of the same name."""
    def to_platform(match):
        # a client package can sit deeper too, as in event.client.player
        client = ".client." in "." + match.group(1) or match.group(2) == "ClientModInitializer"
        return ("life.shizune.mistinn.client.platform." if client else "life.shizune.mistinn.platform.") + match.group(2)
    text = FABRIC_NAME.sub(to_platform, text)
    for vanilla, stand_in in VANILLA:
        text = text.replace(vanilla, stand_in)
    return text


def own(relative, roots):
    return any(relative == root or relative.startswith(root + os.sep) for root in roots)


DROPPED = {mixin for mixin, _, _ in DROP}


def copy_tree(source, target, roots, rename):
    copied = []
    for folder, _, files in os.walk(source):
        for name in files:
            if name in SKIP:
                continue
            path = os.path.join(folder, name)
            relative = os.path.relpath(path, source)
            if own(relative, roots) or relative.replace(os.sep, "/") in DROPPED:
                continue
            destination = os.path.join(target, relative)
            os.makedirs(os.path.dirname(destination), exist_ok=True)
            if rename and name.endswith(".java"):
                with open(path, encoding="utf-8") as read:
                    text = rewrite(read.read())
                with open(destination, "w", encoding="utf-8", newline="\n") as write:
                    write.write(text)
            else:
                shutil.copyfile(path, destination)
            # the list is the same on every system: forward slashes
            copied.append(os.path.relpath(destination, HERE).replace(os.sep, "/"))
    return copied


def main():
    sys.stdout.reconfigure(encoding="utf-8")
    if not os.path.isdir(os.path.join(FABRIC, "src", "main", "java")):
        sys.exit("No Fabric checkout at %s. Pass its path: python scripts/sync_from_fabric.py <path>" % FABRIC)
    before = []
    if os.path.exists(MANIFEST):
        with open(MANIFEST, encoding="utf-8") as read:
            before = [line.strip() for line in read if line.strip()]
    copied = []
    for side in ("main", "client"):
        copied += copy_tree(os.path.join(FABRIC, "src", side, "java"), JAVA, OWN_JAVA, True)
        copied += copy_tree(os.path.join(FABRIC, "src", side, "resources"), RESOURCES, OWN, False)
    for relative, old, new, why in PATCHES:
        path = os.path.join(JAVA, *relative.split("/"))
        with open(path, encoding="utf-8") as read:
            text = read.read()
        if old not in text:
            sys.exit("The NeoForge patch for %s (%s) no longer applies: %r is not there. Look at the Fabric side's change." % (relative, why, old))
        with open(path, "w", encoding="utf-8", newline="\n") as write:
            write.write(text.replace(old, new))
    for mixin, listed, why in DROP:
        path = os.path.join(RESOURCES, listed)
        with open(path, encoding="utf-8") as read:
            text = read.read()
        name = '"%s"' % os.path.basename(mixin)[:-len(".java")]
        kept = re.sub(r'\s*' + re.escape(name) + r'\s*,|,\s*' + re.escape(name), "", text, count=1)
        if kept == text:
            sys.exit("The drop of %s from %s (%s) no longer applies: %s is not listed. Look at the Fabric side's change." % (mixin, listed, why, name))
        with open(path, "w", encoding="utf-8", newline="\n") as write:
            write.write(kept)
    gone = sorted(set(before) - set(copied))
    if before and len(gone) > len(before) // 2:
        sys.exit("The sync would delete %d of the %d files it brought last time. That is a wrong path or a broken list, not a change on "
            "the Fabric side; nothing was deleted. Check the path, or delete .synced to start the list again." % (len(gone), len(before)))
    for relative in gone:
        path = os.path.join(HERE, *relative.split("/"))
        if os.path.exists(path):
            os.remove(path)
    with open(MANIFEST, "w", encoding="utf-8", newline="\n") as write:
        write.write("\n".join(sorted(copied)) + "\n")

    # the classes that register as they load, for each side
    preload = {"common": [], "client": []}
    for relative in sorted(copied):
        if not relative.endswith(".java"):
            continue
        with open(os.path.join(HERE, *relative.split("/")), encoding="utf-8") as read:
            if not REGISTERS.search(read.read()):
                continue
        name = os.path.relpath(os.path.join(HERE, *relative.split("/")), JAVA)[:-len(".java")].replace(os.sep, ".")
        preload["client" if ".client." in name else "common"].append(name)
    target = os.path.join(RESOURCES, "mistinn-neoforge")
    os.makedirs(target, exist_ok=True)
    with open(os.path.join(target, "preload.json"), "w", encoding="utf-8", newline="\n") as write:
        json.dump(preload, write, indent=2)
        write.write("\n")

    # the mod's version follows the Fabric side's
    version = None
    with open(os.path.join(FABRIC, "gradle.properties"), encoding="utf-8") as read:
        for line in read:
            if line.startswith("version="):
                version = line.strip().split("=", 1)[1]
    properties = os.path.join(HERE, "gradle.properties")
    with open(properties, encoding="utf-8") as read:
        lines = read.read().splitlines()
    lines = ["version=" + version if line.startswith("version=") and version else line for line in lines]
    with open(properties, "w", encoding="utf-8", newline="\n") as write:
        write.write("\n".join(lines) + "\n")

    # the licence, the notice and the credits follow the Fabric side's, word for word: the assets are the same
    for name in ("LICENSE", "NOTICE", "CREDITS.md"):
        shutil.copyfile(os.path.join(FABRIC, name), os.path.join(HERE, name))

    # and the READMEs, from the Gilded ones with this edition's own parts in place (scripts/readme_from_fabric.py)
    readme = subprocess.run([sys.executable, os.path.join(HERE, "scripts", "readme_from_fabric.py"), FABRIC])
    if readme.returncode != 0:
        sys.exit(readme.returncode)

    # the Fabric commit this came from, for CI to sync from the same one
    head = subprocess.run(["git", "-C", FABRIC, "rev-parse", "HEAD"], capture_output=True, text=True)
    dirty = subprocess.run(["git", "-C", FABRIC, "status", "--porcelain", "--untracked-files=no"], capture_output=True, text=True)
    if head.returncode == 0:
        with open(os.path.join(HERE, "fabric.ref"), "w", encoding="utf-8", newline="\n") as write:
            write.write(head.stdout.strip() + "\n")
        if dirty.stdout.strip():
            print("note: the Fabric checkout has uncommitted changes; fabric.ref names its last commit, which CI will sync from without them")

    print("synced %d files from %s (version %s); %d removed; %d common and %d client classes register as they load"
        % (len(copied), FABRIC, version, len(gone), len(preload["common"]), len(preload["client"])))


if __name__ == "__main__":
    main()
