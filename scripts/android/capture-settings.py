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
    adb("shell", "uiautomator", "dump", DUMP)
    return adb("exec-out", "cat", DUMP)


def confirm(title, back, lang, state):
    for _ in range(8):
        xml = hierarchy()
        (OUT / f"settings-{lang}-{state}.xml").write_bytes(xml)
        nodes = list(ET.fromstring(xml).iter("node"))
        matches = [n for n in nodes if n.get("text") == title and n.get("package") == PKG]
        discs = [n for n in nodes if n.get("content-desc") == back and n.get("package") == PKG]
        if matches and discs:
            x0, y0, x1, y1 = map(int, re.findall(r"\d+", discs[0].get("bounds")))
            center = ((x0 + x1) // 2, (y0 + y1) // 2)
            assert center[1] < 250 and (center[0] > 540) == (lang == "ar"), center
            return center
        time.sleep(2)
    raise RuntimeError(f"Missing real Settings title or back control: {lang} {state}")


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
<map><int name="theme_mode" value="2"/><string name="app_language">{lang}</string></map>'''
    adb("shell", "run-as", PKG, "tee", "shared_prefs/appearance_prefs.xml", data=prefs.encode())
    adb("shell", "cmd", "locale", "set-app-locales", PKG, "--user", "0", "--locales", lang)
    adb("shell", "am", "start", "-W", "-a", "android.intent.action.VIEW", "-d", "nanomuse://settings", PKG)
    top = confirm(title, back, lang, "top")
    (OUT / f"settings-{lang}-top.png").write_bytes(adb("exec-out", "screencap", "-p"))
    adb("shell", "input", "swipe", "540", "1520", "540", "900", "650")
    time.sleep(1)
    scrolled = confirm(title, back, lang, "scrolled")
    assert scrolled == top, f"Back control shifted: {top} to {scrolled}"
    (OUT / f"settings-{lang}-scrolled.png").write_bytes(adb("exec-out", "screencap", "-p"))
    adb("shell", "input", "tap", str(scrolled[0]), str(scrolled[1]))
    time.sleep(1)
    assert not any(n.get("text") == title for n in ET.fromstring(hierarchy()).iter("node")), f"Back did not exit Settings: {lang}"
