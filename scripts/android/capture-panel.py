"""Capture the real tool panel ("nanoMuse Computer") of an installed debug APK, both languages.

A screen run needs a model, and the emulator has none. The debug build carries a capture
hook instead: the `nm_debug_panel` intent extra opens the real ToolDetailSheet with one
synthetic hands_run block (live or done), so the panel itself is the shipping composable and
only the step data is synthetic. The mirrored screen is a real screenshot of the app.
"""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PKG = "io.github.nanomuse.app"
OUT = Path("panel-device-output")
DUMP = "/sdcard/panel-inspect.xml"
PREVIEW = "/data/user/0/io.github.nanomuse.app/files/panel-preview.png"
OUT.mkdir(exist_ok=True)

STEPS = {
    "en": "Opening WhatsApp and reading the last messages",
    "ar": "فتح واتساب وقراءة آخر الرسائل",
}
# The panel's own chrome is localized now: title, the state word, and the chip that opens it.
TITLES = {"en": "nanoMuse Computer", "ar": "كمبيوتر nanoMuse"}
LIVE = {"en": "Live", "ar": "مباشر"}
DONE = {"en": "Done", "ar": "تم"}
CHIP = {"en": "nanoMuse used Screen", "ar": "استخدم nanoMuse الشاشة"}


def adb(*args, data=None):
    return subprocess.run(["adb", *args], input=data, stdout=subprocess.PIPE, check=True, timeout=40).stdout


def hierarchy():
    last = b""
    for _ in range(8):
        adb("shell", "uiautomator", "dump", DUMP)
        last = adb("exec-out", "cat", DUMP)
        if last.strip().startswith(b"<"):
            return last
        time.sleep(2)
    raise RuntimeError("uiautomator never returned a hierarchy: " + last[:300].decode(errors="replace"))


def nodes(xml):
    try:
        return list(ET.fromstring(xml).iter("node"))
    except ET.ParseError:
        return []


def prefs(name, body):
    adb("shell", "run-as", PKG, "mkdir", "-p", "shared_prefs")
    adb("shell", "run-as", PKG, "tee", f"shared_prefs/{name}", data=body.encode())


def targets(xml):
    """Centres of clickable nodes, biggest first: the chat screen has one control."""
    out = []
    for n in nodes(xml):
        if n.get("clickable") != "true":
            continue
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n.get("bounds") or "")
        if not m:
            continue
        x1, y1, x2, y2 = (int(v) for v in m.groups())
        if x2 - x1 < 40 or y2 - y1 < 40:
            continue
        out.append((((x2 - x1) * (y2 - y1)), ((x1 + x2) // 2, (y1 + y2) // 2)))
    return [c for _, c in sorted(out, reverse=True)[:4]]


def seed(lang):
    adb("shell", "am", "force-stop", PKG)
    prefs("appearance_prefs.xml", f'''<?xml version="1.0" encoding="utf-8" standalone="yes" ?>
<map><int name="theme_mode" value="2"/><boolean name="nm.theme_amoled" value="true"/><string name="app_language">{lang}</string></map>''')
    adb("shell", "cmd", "locale", "set-app-locales", PKG, "--user", "0", "--locales", lang)


def show(mode, step):
    adb("shell", "am", "force-stop", PKG)
    # One command string: `adb shell` joins separate arguments with spaces, which used to
    # split the step text into words. Quoting survives when the shell parses the whole line.
    cmd = (
        f"am start -W -n {PKG}/com.openminis.app.MainActivity"
        f' --es nm_debug_panel "{mode}"'
        f' --es nm_debug_step "{step}"'
        f' --es nm_debug_preview "{PREVIEW}"'
    )
    out = adb("shell", cmd)
    print(out.decode(errors="replace").strip().splitlines()[-1:], flush=True)
    time.sleep(3.0)


for lang in ("en", "ar"):
    seed(lang)
    # A real screen to stand in for the mirrored device: the system settings page, photographed
    # the way the hands run photographs whatever app it is driving.
    adb("shell", "am", "start", "-W", "-a", "android.settings.SETTINGS")
    time.sleep(3)
    png = adb("exec-out", "screencap", "-p")
    # Into the app's own files dir, where a debuggable app can read it without storage
    # permissions: the panel decodes this as the mirrored screen.
    # A PNG has to cross adb untouched: `adb shell` rewrites newlines, so the picture would
    # arrive corrupt and the panel would fall back to its placeholder. exec-in is the binary
    # side, and the redirect runs inside run-as (the app's own uid) where it is allowed.
    app_files = f"/data/data/{PKG}/files"
    adb("shell", "run-as", PKG, "mkdir", "-p", app_files)
    subprocess.run(
        ["adb", "exec-in", f"run-as {PKG} sh -c 'cat > {app_files}/panel-preview.png'"],
        input=png,
        check=True,
        timeout=40,
    )
    size = adb("shell", "run-as", PKG, "ls", "-l", f"{app_files}/panel-preview.png")
    print(f"{lang}: preview {len(png)} bytes, on device {size.decode(errors='replace').strip()}", flush=True)
    preview = f"{app_files}/panel-preview.png"
    print(f"{lang}: preview {len(png)} bytes written to {preview}", flush=True)

    for mode in ("live", "done"):
        show(mode, STEPS[lang])
        xml = hierarchy()
        (OUT / f"panel-{lang}-{mode}.xml").write_bytes(xml)
        (OUT / f"panel-{lang}-{mode}.png").write_bytes(adb("exec-out", "screencap", "-p"))
        found = nodes(xml)
        texts = [n.get("text") or "" for n in found]
        descs = [n.get("content-desc") or "" for n in found]
        assert any(TITLES[lang] in t for t in texts), f"Panel title missing: {lang} {mode} {texts[:6]}"
        assert any(STEPS[lang] in t for t in texts), f"Step line missing: {lang} {mode}"
        live_words = [t for t in texts if t.strip() == LIVE[lang]]
        if mode == "live":
            assert live_words, f"No live state: {lang} {texts[:8]}"
        else:
            assert not live_words, f"Still live after the run ended: {lang}"
            assert any(t.strip() == DONE[lang] for t in texts), f"No done state: {lang} {texts[:8]}"
        # The chrome has to be in the app's language, not English inside an Arabic panel.
        if lang == "ar":
            assert not any(t.strip() == "Done" for t in texts), "English 'Done' left in the Arabic panel"
            if mode == "done":
                # The duration unit is part of the chrome too: "٢٣ ث", never "٢٣s".
                assert any(t.strip().endswith("ث") for t in texts), f"No Arabic duration unit: {texts[:8]}"
                assert not any(re.fullmatch(r"[0-9٠-٩]+s", t.strip()) for t in texts), (
                    f"Latin duration unit left in the Arabic panel: {texts[:8]}"
                )
        print(f"{lang} {mode}: title, step line and state ok", flush=True)

    # The shipped entry point, driven the way a person drives it: tap the finished run's chip in
    # the transcript and the panel opens. The block's data is synthetic (the emulator has no
    # model); the chip, the sheet and the wiring are the shipping ones.
    show("chat", STEPS[lang])
    xml = hierarchy()
    (OUT / f"chat-{lang}-chip.xml").write_bytes(xml)
    (OUT / f"chat-{lang}-chip.png").write_bytes(adb("exec-out", "screencap", "-p"))
    opened = False
    for cx, cy in targets(xml):
        adb("shell", "input", "tap", str(cx), str(cy))
        time.sleep(2.5)
        after = hierarchy()
        if any(TITLES[lang] in (n.get("text") or "") for n in nodes(after)):
            opened = True
            (OUT / f"chat-{lang}-panel.xml").write_bytes(after)
            (OUT / f"chat-{lang}-panel.png").write_bytes(adb("exec-out", "screencap", "-p"))
            break
    assert opened, f"Tapping the tool chip did not open the panel: {lang}"
    assert any(CHIP[lang] in (n.get("text") or "") for n in nodes(xml)), (
        f"Wrong chip label: {lang} {[n.get('text') for n in nodes(xml)][:4]}"
    )
    print(f"{lang}: the transcript chip opened the panel", flush=True)

    # With the steps switch off the strip disappears, but a screen run must keep its chip or the
    # panel has no way in. This runs the shipping row builder with showSteps = false.
    show("steps-off", STEPS[lang])
    xml = hierarchy()
    (OUT / f"chat-{lang}-steps-off.xml").write_bytes(xml)
    (OUT / f"chat-{lang}-steps-off.png").write_bytes(adb("exec-out", "screencap", "-p"))
    texts = [n.get("text") or "" for n in nodes(xml)]
    assert any(CHIP[lang] in t for t in texts), f"Chip gone with steps off: {lang} {texts[:4]}"
    opened = False
    for cx, cy in targets(xml):
        adb("shell", "input", "tap", str(cx), str(cy))
        time.sleep(2.5)
        after = hierarchy()
        if any(TITLES[lang] in (n.get("text") or "") for n in nodes(after)):
            opened = True
            (OUT / f"chat-{lang}-steps-off-panel.xml").write_bytes(after)
            (OUT / f"chat-{lang}-steps-off-panel.png").write_bytes(adb("exec-out", "screencap", "-p"))
            break
    assert opened, f"Chip with steps off did not open the panel: {lang}"
    print(f"{lang}: chip survives steps off and opens the panel", flush=True)
