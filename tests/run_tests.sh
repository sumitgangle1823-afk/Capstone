#!/bin/sh
cd "$(dirname "$0")/.." || exit 1
mkdir -p out
javac -d out *.java 2>/dev/null || { echo "compile failed"; exit 1; }
pass=0
fail=0
for expected in tests/*_expected.txt; do
    name=$(basename "$expected" _expected.txt)
    java -cp out Main < "tests/$name.txt" > "tests/$name.out" 2>/dev/null
    if diff "tests/$name.out" "$expected" > /dev/null; then
        echo "PASS $name"
        pass=$((pass + 1))
    else
        echo "FAIL $name"
        diff "tests/$name.out" "$expected"
        fail=$((fail + 1))
    fi
done
echo "$pass passed, $fail failed"
[ "$fail" -eq 0 ]
