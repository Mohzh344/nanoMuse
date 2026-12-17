"""Capture the real Settings destination of an installed nanoMuse debug APK."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PKG = "io.github.nanomuse.app"
OUT = Path("settings-device-output")
RES = Path("android/src/android/app/src/main/res")
DUMP = "/sdcard/settings-inspect.xml"
OUT.mkdir(exist_ok=True)


def adb(*args, data=None):
    return subprocess.run(["adb", *args], input=data, stdout=subprocess.PIPE, check=True, timeout=35).stdout


def hierarchy():
    # uiautomator returns "null root node" while the window is still coming up after a
    # cold start; retry rather than parsing an empty file.
    last = b""
    for _ in range(8):
        adb("shell", "uiautomator", "dump", DUMP)
        last = adb("exec-out", "cat", DUMP)
        if last.strip().startswith(b"<"):
            return last
        time.sleep(2)
    raise RuntimeError("uiautomator never returned a hierarchy: " + last[:300].decode(errors="replace"))


def center_of(node):
    x0, y0, x1, y1 = map(int, re.findall(r"\d+", node.get("bounds")))
    return (x0 + x1) // 2, (y0 + y1) // 2


def open_settings(title, lang):
    # On a clean install the welcome view can consume the initial deep link.
    # Follow its actual Settings button rather than bypassing first-run routing.
    for _ in range(12):
        xml = hierarchy()
        nodes = list(ET.fromstring(xml).iter("node"))
        if any(n.get("package") == "android" and n.get("text", "").startswith("Pixel Launcher") for n in nodes):
            close = next((n for n in nodes if n.get("resource-id") == "android:id/aerr_close"), None)
            if close is not None:
                x, y = center_of(close)
                adb("shell", "input", "tap", str(x), str(y))
                time.sleep(1)
                continue
        for node in nodes:
            if node.get("content-desc") == title and node.get("package") == PKG:
                x, y = center_of(node)
                adb("shell", "input", "tap", str(x), str(y))
                return
        (OUT / f"settings-{lang}-entry.xml").write_bytes(xml)
        time.sleep(2)
    (OUT / f"settings-{lang}-entry-failed.png").write_bytes(adb("exec-out", "screencap", "-p"))
    raise RuntimeError(f"No Settings button on the live welcome screen: {lang}")


def confirm(title, back, lang, state):
    for _ in range(8):
        xml = hierarchy()
        (OUT / f"settings-{lang}-{state}.xml").write_bytes(xml)
        nodes = list(ET.fromstring(xml).iter("node"))
        matches = [n for n in nodes if n.get("text") == title and n.get("package") == PKG]
        discs = [n for n in nodes if n.get("content-desc") == back and n.get("package") == PKG]
        if matches and discs:
            center = center_of(discs[0])
            assert center[1] < 250 and (center[0] > 540) == (lang == "ar"), center
            return center
        time.sleep(2)
    (OUT / f"settings-{lang}-{state}-failed.png").write_bytes(adb("exec-out", "screencap", "-p"))
    raise RuntimeError(f"Missing real Settings title or back control: {lang} {state}")


def capture_back_press(center, lang):
    x, y = map(str, center)
    # A stationary swipe holds the genuine Android pointer down. Take the
    # screenshot during the gesture, then let the resulting click go back.
    with subprocess.Popen(
        ["adb", "shell", "input", "swipe", x, y, x, y, "5200"],
        stdout=subprocess.PIPE, stderr=subprocess.PIPE,
    ) as press:
        started = time.monotonic()
        time.sleep(0.42)
        png = adb("exec-out", "screencap", "-p")
        (OUT / f"settings-{lang}-pressed.png").write_bytes(png)
        elapsed = time.monotonic() - started
        if press.poll() is not None:
            raise RuntimeError(f"Back press ended before capture: {lang} ({elapsed:.2f}s)")
        print(f"Captured {lang} back press after {elapsed:.2f}s, pointer still down", flush=True)
        _, stderr = press.communicate(timeout=8)
        if press.returncode:
            raise RuntimeError(f"Press input failed: {lang}: {stderr.decode(errors='replace')}")


for lang in ("en", "ar"):
    folder = "values-ar" if lang == "ar" else "values"
    strings = ET.parse(RES / folder / "strings.xml").getroot()
    title = strings.find("string[@name='settings_title']").text
    back = strings.find("string[@name='settings_back']").text
    # The APK's MainActivity applies its own stored locale. Set the same
    # preference the UI writes, only in this clean test installation.
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "run-as", PKG, "mkdir", "-p", "shared_prefs")
    prefs = f'''<?xml version="1.0" encoding="utf-8" standalone="yes" ?>
<map><int name="theme_mode" value="2"/><boolean name="nm.theme_amoled" value="true"/><string name="app_language">{lang}</string></map>'''
    adb("shell", "run-as", PKG, "tee", "shared_prefs/appearance_prefs.xml", data=prefs.encode())
    adb("shell", "cmd", "locale", "set-app-locales", PKG, "--user", "0", "--locales", lang)
    launch = adb("shell", "am", "start", "-W", "-n", f"{PKG}/com.openminis.app.MainActivity")
    print(launch.decode(errors="replace"), flush=True)
    open_settings(title, lang)
    top = confirm(title, back, lang, "top")
    (OUT / f"settings-{lang}-top.png").write_bytes(adb("exec-out", "screencap", "-p"))
    adb("shell", "input", "swipe", "540", "1520", "540", "900", "650")
    time.sleep(1)
    scrolled = confirm(title, back, lang, "scrolled")
    assert scrolled == top, f"Back control shifted: {top} to {scrolled}"
    (OUT / f"settings-{lang}-scrolled.png").write_bytes(adb("exec-out", "screencap", "-p"))
    # Deeper scroll: the first card runs under the band, which is where the mask's bottom
    # edge and the disc's shadow show on an AMOLED page.
    adb("shell", "input", "swipe", "540", "1600", "540", "700", "500")
    time.sleep(1)
    (OUT / f"settings-{lang}-deep.png").write_bytes(adb("exec-out", "screencap", "-p"))
    capture_back_press(scrolled, lang)
    # One frame in the grey palette for comparison: the palette most phones run, and the one
    # every Settings frame before today was captured in.
    adb("shell", "am", "force-stop", PKG)
    grey = f'''<?xml version="1.0" encoding="utf-8" standalone="yes" ?>
<map><int name="theme_mode" value="2"/><boolean name="nm.theme_amoled" value="false"/><string name="app_language">{lang}</string></map>'''
    adb("shell", "run-as", PKG, "tee", "shared_prefs/appearance_prefs.xml", data=grey.encode())
    adb("shell", "am", "start", "-W", "-n", f"{PKG}/com.openminis.app.MainActivity")
    open_settings(title, lang)
    confirm(title, back, lang, "grey-top")
    (OUT / f"settings-{lang}-grey-top.png").write_bytes(adb("exec-out", "screencap", "-p"))
    adb("shell", "input", "swipe", "540", "1600", "540", "700", "500")
    time.sleep(1)
    (OUT / f"settings-{lang}-grey-deep.png").write_bytes(adb("exec-out", "screencap", "-p"))
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(1)
    assert not any(n.get("text") == title for n in ET.fromstring(hierarchy()).iter("node")), f"Back did not exit Settings: {lang}"
