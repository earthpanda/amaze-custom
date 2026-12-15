"""Run with an ADB serial and the name of a focused, nonempty folder in list view."""

import subprocess
import sys
import time
import xml.etree.ElementTree as ET


def shell(*args):
    return subprocess.check_output(["adb", "-s", sys.argv[1], "shell", *args])


def focused(item, title=None):
    path = "/data/local/tmp/amaze-focus-test.xml"
    shell("uiautomator", "dump", path)
    try:
        root = ET.fromstring(shell("cat", path))
    finally:
        shell("rm", "-f", path)
    node = root.find(".//node[@focused='true']")
    assert node is not None, "No focused view"
    assert node.get("resource-id") == "com.amaze.filemanager:id/" + item, node.get("resource-id")
    if title:
        assert any(n.get("text") == title for n in node.iter()), "Wrong folder"


def press(key):
    shell("input", "keyevent", "KEYCODE_" + key)
    time.sleep(0.6)


if __name__ == "__main__":
    folder = sys.argv[2]
    focused("second", folder)
    press("DPAD_RIGHT")
    focused("properties")
    press("DPAD_LEFT")
    focused("second", folder)
    press("DPAD_CENTER")
    focused("second")
    press("BACK")
    focused("second", folder)
    print("Folder focus restored")
