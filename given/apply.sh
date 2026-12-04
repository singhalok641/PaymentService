#!/usr/bin/env bash
# Puts the given pieces FROM to TO in the right places of the project.
# Run it in the project folder (the one with pom.xml):   bash given/apply.sh 1 8
# A piece that is a whole file replaces that file. A piece that ends in .add.txt is added to the end of
# application.properties (a line that is already there is not added again).
set -e
FROM=$((10#${1:?usage: bash given/apply.sh FROM TO}))
TO=$((10#${2:-$1}))
HERE="$(cd "$(dirname "$0")" && pwd)"
[ -f pom.xml ] || { echo "Run this in the project folder (the one with pom.xml)."; exit 1; }
while IFS=$'\t' read -r n mode file dest; do
  num=$((10#$n))
  if [ "$num" -lt "$FROM" ] || [ "$num" -gt "$TO" ]; then continue; fi
  mkdir -p "$(dirname "$dest")"
  if [ "$mode" = "append" ]; then
    touch "$dest"
    [ -z "$(tail -c1 "$dest")" ] || echo >> "$dest"
    while IFS= read -r line || [ -n "$line" ]; do
      [ -z "$line" ] && continue
      grep -qxF -- "$line" "$dest" || echo "$line" >> "$dest"
    done < "$HERE/pieces/$file"
  else
    cp "$HERE/pieces/$file" "$dest"
  fi
  echo "ok $n  $dest"
done < "$HERE/pieces/MANIFEST.tsv"
