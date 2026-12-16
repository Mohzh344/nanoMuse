"""Capture the real chats drawer of an installed nanoMuse debug APK, in both languages.

The drawer is only reachable from the home shell, and a clean install boots into the
first-run setup instead. Rather than tapping through the provider form, this seeds the
same preferences the app writes itself: the setup is marked answered and one enabled
local OpenAI-compatible provider is written to the provider mirror (which the repository
imports on first launch). The home then shows exactly what a phone with its own key and
no model group shows.
"""
import json
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path
from xml.sax.saxutils import escape

PKG = "io.github.nanomuse.app"
OUT = Path("drawer-device-output")
RES = Path("android/src/android/app/src/main/res")
DUMP = "/sdcard/drawer-inspect.xml"
OUT.mkdir(exist_ok=True)

# One enabled OpenAI-compatible provider pointing at a closed local port: it carries a
# valid (empty) credential, so the app counts it as a provider and leaves the setup.
PROVIDER = json.dumps({
    "instances": [{
        "id": "capture-local",
        "label": "Local",
        "providerType": "openAI",
        "credentialType": "apiKey",
        "isEnabled": True,
        "customBaseURL": "http://127.0.0.1:9",
        "appendV1Suffix": True,
    }],
    "modelEntries": [],
    "modelGroups": [],
})


def adb(*args, data=None):
    return subprocess.run(["adb", *args], input=data, stdout=subprocess.PIPE, check=True, timeout=40).stdout


def hierarchy():
    # uiautomator returns "null root node" while a window is still coming up; retry
    # instead of parsing an empty file.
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


def center_of(node):
    x0, y0, x1, y1 = map(int, re.findall(r"\d+", node.get("bounds")))
    return (x0 + x1) // 2, (y0 + y1) // 2


def bounds(node):
    return tuple(map(int, re.findall(r"\d+", node.get("bounds"))))


def wait_node(pred, lang, what, tries=24):
    for _ in range(tries):
        xml = hierarchy()
        found = [n for n in nodes(xml) if n.get("package") == PKG and pred(n)]
        if found:
            return found[0]
        (OUT / f"drawer-{lang}-wait-{what}.xml").write_bytes(xml)
        time.sleep(2)
    (OUT / f"drawer-{lang}-wait-{what}-failed.png").write_bytes(adb("exec-out", "screencap", "-p"))
    raise RuntimeError(f"Never saw {what} on the live app: {lang}")


def prefs(name, body):
    adb("shell", "run-as", PKG, "mkdir", "-p", "shared_prefs")
    adb("shell", "run-as", PKG, "tee", f"shared_prefs/{name}", data=body.encode())


def seed(lang):
    adb("shell", "am", "force-stop", PKG)
    # The same preference files the app writes itself: dark theme, AMOLED black like his
    # phone, the chosen language, the setup answered, and the provider mirror.
    prefs("appearance_prefs.xml", f'''<?xml version="1.0" encoding="utf-8" standalone="yes" ?>
<map><int name="theme_mode" value="2"/><boolean name="nm.theme_amoled" value="true"/><string name="app_language">{lang}</string></map>''')
    prefs("nanomuse.xml", '''<?xml version="1.0" encoding="utf-8" standalone="yes" ?>
<map><boolean name="setup.done" value="true"/><boolean name="setup.source_chosen" value="true"/><boolean name="setup.hands_seen" value="true"/></map>''')
    prefs("provider_config.xml", f'''<?xml version="1.0" encoding="utf-8" standalone="yes" ?>
<map><string name="config">{escape(PROVIDER)}</string></map>''')
    adb("shell", "cmd", "locale", "set-app-locales", PKG, "--user", "0", "--locales", lang)
    launch = adb("shell", "am", "start", "-W", "-n", f"{PKG}/com.openminis.app.MainActivity")
    print(launch.decode(errors="replace"), flush=True)
    time.sleep(3)
    # Leave a trace of what the app actually opened on, so a failed capture says
    # whether the seeded provider reached the home shell or the setup came back.
    first = hierarchy()
    (OUT / f"drawer-{lang}-first.xml").write_bytes(first)
    print(f"{lang} first screen:", [n.get("text") for n in nodes(first) if n.get("text")][:12], flush=True)


def density():
    out = adb("shell", "wm", "density").decode()
    return int(re.search(r"(\d+)", out.split(":")[-1]).group(1)) / 160.0


def screen_px():
    out = adb("shell", "wm", "size").decode()
    w, h = re.search(r"(\d+)x(\d+)", out).groups()
    return int(w), int(h)


def strings(folder, *names):
    """nanoMuse's own strings live in nm_strings.xml; the rest in strings.xml."""
    out = {}
    for fname in ("strings.xml", "nm_strings.xml"):
        path = RES / folder / fname
        if not path.exists():
            continue
        root = ET.parse(path).getroot()
        for name in names:
            if out.get(name):
                continue
            node = root.find(f"string[@name='{name}']")
            if node is not None and node.text:
                out[name] = node.text
    missing = [n for n in names if not out.get(n)]
    assert not missing, f"Missing strings in {folder}: {missing}"
    return out


for lang in ("en", "ar"):
    folder = "values-ar" if lang == "ar" else "values"
    s = strings(
        folder,
        "nm_open_drawer", "nm_drawer_main_chat", "nm_drawer_search",
        "nm_drawer_settings", "nm_drawer_new_chat", "nm_drawer_side_chats",
        "nm_devices_title", "nm_tab_feed", "nm_tab_ideas", "nm_tab_goals", "nm_tab_library",
        "nm_setup_start",
    )
    seed(lang)

    # A fresh install can still land on the last setup page (the provider mirror does not
    # always count), so take its Start button first; the home then shows the hamburger.
    def drawer_button(n):
        return n.get("content-desc") == s["nm_open_drawer"]

    first = hierarchy()
    if not [n for n in nodes(first) if n.get("package") == PKG and drawer_button(n)]:
        start = [n for n in nodes(first) if n.get("package") == PKG and (n.get("text") or "") == s["nm_setup_start"]]
        if start:
            x, y = center_of(start[0])
            adb("shell", "input", "tap", str(x), str(y))
            time.sleep(3)

    # Home: the round hamburger labelled with the drawer's name.
    button = wait_node(drawer_button, lang, "drawer-button")
    (OUT / f"drawer-{lang}-home.png").write_bytes(adb("exec-out", "screencap", "-p"))
    x, y = center_of(button)
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(1.6)

    xml = hierarchy()
    (OUT / f"drawer-{lang}-open.xml").write_bytes(xml)
    (OUT / f"drawer-{lang}-open.png").write_bytes(adb("exec-out", "screencap", "-p"))
    all_nodes = nodes(xml)

    def node_with_text(text):
        found = [n for n in all_nodes if n.get("package") == PKG and (n.get("text") or "") == text]
        assert found, f"Missing {text!r} in the drawer: {lang}"
        return found[0]

    d = density()
    w, h = screen_px()

    # 1. The panel is narrow. The scrim's own bounds start where the panel ends, so it is
    #    the exact edge, in either direction.
    tabs = [
        node_with_text(s["nm_drawer_main_chat"]),
        node_with_text(s["nm_tab_feed"]),
        node_with_text(s["nm_tab_ideas"]),
        node_with_text(s["nm_tab_goals"]),
        node_with_text(s["nm_tab_library"]),
    ]
    # The scrim is the full-height, narrower-than-screen node that carries the "close the
    # navigation menu" label — in whichever language the app is running.
    scrim = next(
        (
            n for n in all_nodes
            if (n.get("content-desc") or "")
            and (bounds(n)[3] - bounds(n)[1]) >= h - 2
            and (bounds(n)[2] - bounds(n)[0]) < w
        ),
        None,
    )
    assert scrim is not None, f"No scrim node to measure the panel against: {lang}"
    sx0, _, sx1, _ = bounds(scrim)
    # English: panel on the left, scrim from the panel's right edge to the screen's right.
    # Arabic: mirrored, so the scrim runs from the screen's left edge to the panel's left edge.
    panel = sx0 if lang != "ar" else w - sx1
    assert abs(panel - 0.80 * w) <= 20, f"Panel width {panel:.0f}px, expected {0.80 * w:.0f}px: {lang}"
    if lang == "ar":
        assert sx1 <= 0.35 * w, f"Drawer is not on the right in Arabic: scrim ends at {sx1}"
    else:
        assert sx0 >= 0.65 * w, f"Drawer is not on the left in English: scrim starts at {sx0}"

    # 2. The five destinations are listed in Muse's order, between the device row and
    #    the side-chats section.
    centres = [(bounds(n)[1] + bounds(n)[3]) // 2 for n in tabs]
    assert centres == sorted(centres), f"Tab rows are out of order: {lang} {centres}"
    devices = node_with_text(s["nm_devices_title"])
    header = [n for n in all_nodes if n.get("package") == PKG and (n.get("text") or "").upper() == s["nm_drawer_side_chats"].upper()]
    assert header, f"Missing the side-chats header: {lang}"
    assert bounds(devices)[3] < centres[0], f"Tabs are not below the device row: {lang}"
    assert centres[-1] < bounds(header[0])[1], f"Tabs are not above the side chats: {lang}"

    # 3. The bottom strip is untouched: settings, search and new are still down there,
    #    outside the tab list.
    by_desc = {}
    for n in all_nodes:
        desc = n.get("content-desc") or ""
        if desc in (s["nm_drawer_settings"], s["nm_drawer_new_chat"]):
            by_desc[desc] = bounds(n)
    # The search field carries no text or label of its own (its placeholder is a sibling
    # Text the accessibility tree drops), so it is found by its class.
    search = next(
        (n for n in all_nodes if "EditText" in (n.get("class") or "")),
        None,
    )
    assert search is not None, f"No search field in the drawer: {lang}"
    assert s["nm_drawer_settings"] in by_desc and s["nm_drawer_new_chat"] in by_desc, f"Missing bottom controls: {lang}"
    strip = [
        (by_desc[s["nm_drawer_settings"]][1] + by_desc[s["nm_drawer_settings"]][3]) // 2,
        (bounds(search)[1] + bounds(search)[3]) // 2,
        (by_desc[s["nm_drawer_new_chat"]][1] + by_desc[s["nm_drawer_new_chat"]][3]) // 2,
    ]
    assert max(strip) - min(strip) <= 10, f"Bottom controls are not on one row: {lang} {strip}"
    assert min(strip) > centres[-1], f"Bottom controls moved up into the tab list: {lang}"

    print(f"{lang}: panel {panel:.0f}px of {w}px, tab centres {centres}, strip {strip}", flush=True)
