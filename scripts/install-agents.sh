#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat <<'EOF'
Install the shared bgg-platform agents into a service repository.

Usage:
  install-agents.sh [--copy] [--force] [target-dir]

Options:
  --copy    Copy agent files instead of creating relative symlinks.
  --force   Replace existing agent files.
  -h, --help

The target defaults to the current directory. Agents are installed under
<target>/.opencode/agent/, where opencode discovers subagents.
EOF
}

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PLATFORM_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
SOURCE_DIR="$PLATFORM_DIR/.opencode/agent"

MODE="link"
FORCE=0
TARGET=""

while [ $# -gt 0 ]; do
  case "$1" in
    --copy)
      MODE="copy"
      shift
      ;;
    --force)
      FORCE=1
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    -*)
      echo "Unknown option: $1" >&2
      usage >&2
      exit 2
      ;;
    *)
      TARGET="$1"
      shift
      ;;
  esac
done

if [ ! -d "$SOURCE_DIR" ]; then
  echo "No agents found at $SOURCE_DIR" >&2
  exit 1
fi

TARGET="${TARGET:-$PWD}"
TARGET="$(cd "$TARGET" && pwd)"

if [ "$TARGET" = "$PLATFORM_DIR" ]; then
  echo "Agents already live in $SOURCE_DIR; nothing to install."
  exit 0
fi

TARGET_AGENT_DIR="$TARGET/.opencode/agent"
mkdir -p "$TARGET_AGENT_DIR"

for src in "$SOURCE_DIR"/*.md; do
  [ -e "$src" ] || continue
  name="$(basename "$src")"
  dst="$TARGET_AGENT_DIR/$name"

  if [ -e "$dst" ] && [ ! -L "$dst" ] && [ "$FORCE" -eq 0 ]; then
    echo "skip $dst (exists; use --force to replace)"
    continue
  fi

  rm -f "$dst"

  if [ "$MODE" = "copy" ]; then
    cp "$src" "$dst"
  else
    if command -v realpath >/dev/null 2>&1; then
      link_target="$(realpath --relative-to="$TARGET_AGENT_DIR" "$src")"
    else
      link_target="$src"
    fi
    ln -s "$link_target" "$dst"
  fi

  echo "$MODE $dst"
done
