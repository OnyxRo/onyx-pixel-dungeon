"""copyrules.py, the two rules every copier shares (2026-11-16).

Both `port-copier.py` and `shimbench.py` used to decide what to copy from a mod by simple class
name alone. That cost 250 compile errors across nine mods, measured in
`build/pipeline/shim-results.md`:

  * a mod class whose simple name our tree already owns was skipped, which left every reference
    to it dangling (`Terrain` in souls, 46 errors, `MagicBook` in teller, 32)
  * the mod's own Game subclass came along for the ride (`PixelDungeonOfTeller`,
    `UNISTPixelDungeon`), 172 errors for a file no port ever wants

Java keys a class by package plus name, not by name, so `levels/terrain/Terrain.java` and our
`levels/Terrain.java` live together happily. Only the same relative path is a true clash.
"""
import os, re

# the mod's application class: a Game subclass, or a platform launcher. Never wanted in a port.
_APP = re.compile(r'class\s+\w+\s+extends\s+(?:[\w.]*\.)?(?:ShatteredPixelDungeon|PixelDungeon|Game)\b')
_LAUNCHER = ('AndroidLauncher', 'DesktopLauncher', 'IOSLauncher', 'AndroidGame', 'GdxDefine')


def is_app_class(cls, text):
    """True for the mod's own entry point, the file that owns Preferences and the asset loading."""
    if cls in _LAUNCHER:
        return True
    if not _APP.search(text):
        return False
    # a Game subclass that also sets up preferences or calls super(..) with a scene is the app class
    return ('Preferences' in text or 'instance' in text or 'SceneChangeCallback' in text
            or 'getPreferences' in text or 'launch' in text or 'super(' in text)


def tree_paths(root_java):
    """Every java file our tree already has, as a set of paths relative to the package root."""
    have = set()
    for r, ds, fs in os.walk(root_java):
        for f in fs:
            if f.endswith('.java'):
                have.add(os.path.relpath(os.path.join(r, f), root_java).replace(os.sep, '/'))
    return have


def clash(have_paths, rel):
    """True only when our tree owns the same package and name, the one case Java cannot hold both."""
    return rel.replace(os.sep, '/') in have_paths
