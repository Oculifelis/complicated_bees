#!/bin/bash
# port.6: build 26.1.2 + 26.2 and boot a headless dedicated server on each until "Done". Heavy-job slot, medium.
H=../_handoff; R=../ComplicatedBees-fork; E=$R/evidence/port6
LINE="coord-bees | bees | CBU port.6 build+boot | $(date -Iseconds)"
echo "$LINE" > $H/heavy-job-queue/coord-bees.wait
while :; do
  if [ ! -f $H/HEAVY-PAUSED ]; then
    LOCK=$(python ../_handoff/tools/slotctl.py claim --slot any --kind medium --wait coord-bees.wait --line "$LINE" 2>/dev/null) && break
  fi
  sleep 60
done
echo "lock $LOCK" > $E/result.txt
cd $R
for T in 26.1.2 26.2; do
  ./gradlew build -PmcTarget=$T --project-cache-dir "$R/.gradle/$T" --console=plain --no-daemon --max-workers=4 "-Dorg.gradle.jvmargs=-Xmx4g" > $E/build-$T.log 2>&1
  echo "build $T exit $?" >> $E/result.txt
  mkdir -p run/$T/server; echo "eula=true" > run/$T/server/eula.txt
  rm -f run/$T/server/logs/latest.log
  ./gradlew runServer -PmcTarget=$T --project-cache-dir "$R/.gradle/$T" --console=plain --no-daemon --max-workers=4 "-Dorg.gradle.jvmargs=-Xmx4g" > $E/server-$T.log 2>&1 &
  P=$!; WP=$(cat /proc/$P/winpid 2>/dev/null)
  ok=no
  for i in $(seq 1 120); do
    if grep -q 'Done (' $E/server-$T.log 2>/dev/null; then ok=yes; break; fi
    kill -0 $P 2>/dev/null || break
    sleep 5
  done
  echo "boot $T done=$ok" >> $E/result.txt
  grep -E 'ERROR|Exception' $E/server-$T.log | grep -v -i 'perf\|counter' | head -20 > $E/server-$T.errors.txt
  [ -n "$WP" ] && taskkill //T //F //PID $WP > /dev/null 2>&1
  kill $P 2>/dev/null; wait $P 2>/dev/null
done
python ../_handoff/tools/slotctl.py release --lock "$LOCK" >> $E/result.txt 2>&1
echo FINISHED >> $E/result.txt
