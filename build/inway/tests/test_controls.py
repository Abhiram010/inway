"""Run with python3 test_controls.py and JDK 17+. No Android device required."""
from pathlib import Path
from tempfile import TemporaryDirectory
import re
import subprocess

# Compile the exact pure Java methods shipped in the patches, without Android dependencies.
root = Path(__file__).resolve().parent.parent / "patches"
source = "\n".join(line[1:] for path in sorted(root.glob("*.patch"))
                   for line in path.read_text().splitlines() if line.startswith("+"))
methods = []
for name in ("tabLabel", "isVerticalPull", "inwayCardScale", "inwayStackOffset"):
    match = re.search(r"    static \w+ " + name + r"\(.*?\n    }", source, re.S)
    if not match:
        raise RuntimeError(f"Missing method {name}")
    methods.append(match.group())
tests = """
    private static int count;
    private static void check(boolean test, String label) {
        if (!test) throw new AssertionError(label);
        count++;
    }
    public static void main(String[] args) {
        check(tabLabel(0, false).equals("Tabs  0"), "empty");
        check(tabLabel(1, true).equals("Private  1"), "private");
        check(tabLabel(99, false).equals("Tabs  99"), "two digits");
        check(tabLabel(100, true).equals("Private  99+"), "overflow");
        check(isVerticalPull(7, 28, 20), "pull down");
        check(isVerticalPull(7, -28, 20), "pull up");
        check(!isVerticalPull(27, -22, 20), "horizontal gesture");
        check(!isVerticalPull(0, 20, 20), "dead zone");
        check(!isVerticalPull(0, 0, 20), "tap");
        check(inwayCardScale(0) == 1 && inwayStackOffset(0) == 0, "center");
        check(inwayStackOffset(1) < 0.5f, "overlap");
        for (int i = 1; i <= 300; i++) {
            float x = i / 100f;
            check(inwayStackOffset(x) > inwayStackOffset(x - .01f), "card order");
            check(inwayStackOffset(x) == -inwayStackOffset(-x), "symmetry");
            check(inwayCardScale(x) >= .82f && inwayCardScale(x) <= 1, "scale bounds");
            check(inwayCardScale(x) <= inwayCardScale(x - .01f), "depth");
        }
        System.out.println(count + " assertions passed");
    }
"""
with TemporaryDirectory() as folder:
    java = Path(folder, "ControlsTest.java")
    java.write_text("class ControlsTest {\n" + "\n".join(methods) + tests + "}\n")
    subprocess.run(["javac", str(java)], check=True)
    subprocess.run(["java", "-cp", folder, "ControlsTest"], check=True)
