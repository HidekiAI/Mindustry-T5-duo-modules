#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SCHEMATIC_DIR="${ROOT_DIR}/schematics"
OUT_DIR="${ROOT_DIR}/build"

mkdir -p "${OUT_DIR}"

echo "==> Checking Schemacode source files in ${SCHEMATIC_DIR}..."
shopt -s nullglob
sc_files=("${SCHEMATIC_DIR}"/*.msch.sc)
if [ "${#sc_files[@]}" -eq 0 ]; then
    echo "ERROR: No *.msch.sc files found in ${SCHEMATIC_DIR}" >&2
    exit 1
fi

# Detect Mindustry schematics directory on Linux (native or Flatpak)
MINDUSTRY_SCH_DIR=""
if [ -d "${HOME}/.local/share/Mindustry/schematics" ]; then
    MINDUSTRY_SCH_DIR="${HOME}/.local/share/Mindustry/schematics"
elif [ -d "${HOME}/.var/app/com.anuke.Mindustry/data/Mindustry/schematics" ]; then
    MINDUSTRY_SCH_DIR="${HOME}/.var/app/com.anuke.Mindustry/data/Mindustry/schematics"
fi

# Check if a local `mindcode` CLI binary or jar wrapper exists
if command -v mindcode >/dev/null 2>&1; then
    echo "==> Found mindcode CLI: $(command -v mindcode)"
    for src in "${sc_files[@]}"; do
        base="$(basename "${src}" .msch.sc)"
        out_msch="${OUT_DIR}/${base}.msch"
        echo "Compiling ${src} -> ${out_msch}"
        # Pass flags supported by your installed mindcode build (run `mindcode --help` to inspect options)
        mindcode "${src}" -o "${out_msch}" || {
            echo "Note: adjust mindcode CLI flags for your version; see README.md for Mindcode Schematics Builder instructions." >&2
        }
        if [ -n "${MINDUSTRY_SCH_DIR}" ] && [ -f "${out_msch}" ]; then
            cp -f "${out_msch}" "${MINDUSTRY_SCH_DIR}/"
            echo "Installed ${base}.msch -> ${MINDUSTRY_SCH_DIR}/"
        fi
    done
else
    echo "==> No local 'mindcode' CLI found in PATH."
    echo "To compile Schemacode into Mindustry schematic text (bXNjaAB...) or .msch:"
    echo "  1. Open Mindcode Schematics Builder: https://mindcode.herokuapp.com/schematics"
    echo "  2. Paste each *.msch.sc file from ${SCHEMATIC_DIR}/ and click Build."
    echo "  3. Copy the generated schematic string and import it in Mindustry via:"
    echo "     Schematics -> Import schematic -> Import from clipboard."
    if [ -n "${MINDUSTRY_SCH_DIR}" ]; then
        echo "Detected Mindustry schematics folder: ${MINDUSTRY_SCH_DIR}"
    fi
fi

echo "==> Done. Output directory: ${OUT_DIR}"
