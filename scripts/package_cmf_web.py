#!/usr/bin/env python3
"""Package the pinned upstream CMF browser UI and QEMU-WASM runtime for Android assets.

No stock firmware or extracted flash images are redistributed. The emulator asks
the user to provide compatible local boot files or select a published firmware.
"""
import argparse
import hashlib
from pathlib import Path
import shutil
from zipfile import ZIP_DEFLATED, ZipFile

SCRIPTS = (
    "boot-image.mjs", "simulation-controls.mjs", "watch.js", "style.css",
    "frame.mjs", "face.mjs", "catalog.mjs", "firmware-worker.js",
    "speaker.mjs", "fixtures.mjs", "persistence.mjs", "storage-controls.mjs",
    "preload.mjs", "app-picker.mjs", "app-storage.mjs", "boot-controls.mjs",
    "download.mjs",
)
RUNTIME = (
    ("qemu-system-arm", "qemu-system-arm.js"),
    ("qemu-system-arm.wasm", "qemu-system-arm.wasm"),
    ("qemu-system-arm.worker.js", "qemu-system-arm.worker.js"),
)
TOOLS = (
    ("src", ("cmf_watch_utils/emu/image.py", "cmf_watch_utils/emu/profiles.py")),
    ("tooling/src", ("fwkit/aota.py", "fwkit/sdfs.py")),
)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--upstream-root", type=Path, required=True)
    parser.add_argument("--runtime", type=Path, required=True)
    parser.add_argument("--qemu-root", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()

    root = args.upstream_root.resolve()
    web = root / "emulator/web"
    target = args.output / "emulator/watch-pro-3"
    assets = target / "assets"
    runtime_dir = assets / "runtime"
    runtime_dir.mkdir(parents=True, exist_ok=True)

    digest = hashlib.sha256()
    sources = [web / name for name in SCRIPTS]
    sources += [args.runtime / source for source, _ in RUNTIME]
    sources += [root / base / name for base, files in TOOLS for name in files]
    for path in sources:
        if not path.is_file():
            raise FileNotFoundError(path)
        digest.update(path.read_bytes())
    asset_path = f"assets/{digest.hexdigest()[:16]}"
    assets = target / asset_path
    runtime_dir = assets / "runtime"
    runtime_dir.mkdir(parents=True, exist_ok=True)

    for name in SCRIPTS:
        shutil.copyfile(web / name, assets / name)
    for source, destination in RUNTIME:
        shutil.copyfile(args.runtime / source, runtime_dir / destination)
    for name in ("isolation-worker.js", "favicon.svg"):
        shutil.copyfile(web / name, target / name)
    shutil.copyfile(web / "og-watch-3-pro.png", target / "og-watch-3-pro.png")

    # The firmware validator runs locally in Pyodide. Only open-source parser
    # code is bundled; proprietary CMF firmware and flash fixtures are not.
    with ZipFile(assets / "firmware-tools.zip", "w", compression=ZIP_DEFLATED) as archive:
        for package in ("cmf_watch_utils", "cmf_watch_utils/emu", "fwkit"):
            archive.writestr(f"{package}/__init__.py", "")
        for base, files in TOOLS:
            for name in files:
                archive.write(root / base / name, name)

    # Build the stock-profile UI without bundling any stock firmware fixtures.
    # data-hosted enables the built-in local-file selection controls.
    import sys
    sys.path.insert(0, str(web))
    from page import render_page
    html = render_page("wp3-stock", ["data-hosted"])
    html = html.replace('"./watch.js"', f'"./{asset_path}/watch.js"', 1)
    html = html.replace('"./style.css"', f'"./{asset_path}/style.css"', 1)
    (target / "index.html").write_text(html, encoding="utf-8")

    # Preserve required upstream license and source revision notices.
    for candidate, destination in (
        (root / "LICENSE", args.output / "LICENSE-AGPL-3.0"),
        (args.qemu_root / "COPYING", args.output / "QEMU-COPYING"),
        (args.qemu_root / "COPYING.LIB", args.output / "QEMU-COPYING.LIB"),
        (args.qemu_root / "LICENSE", args.output / "QEMU-LICENSE"),
        (root / "NOTICE", args.output / "UPSTREAM-NOTICE"),
    ):
        if candidate.is_file():
            shutil.copyfile(candidate, destination)
    (args.output / "BUILD-INFO.txt").write_text(
        "CMF Watch Utils: d64b763f226ff96d052d0ef83112d7234d69f875\n"
        "QEMU-WASM: 0ef7b4e2814b231705d8371dd7997f5b72e70baf\n"
        "Sources: https://github.com/fmctools/cmf-watch-utils/tree/d64b763f226ff96d052d0ef83112d7234d69f875\n"
        "         https://github.com/ktock/qemu-wasm/tree/0ef7b4e2814b231705d8371dd7997f5b72e70baf\n"
        "Profile: wp3-stock (runtime only; no stock firmware/flash fixtures bundled)\n",
        encoding="utf-8",
    )
    print(f"Packaged offline runtime and UI: {target}")


if __name__ == "__main__":
    main()
