#!/bin/bash
# Starts a released jar on a real Forge server, the way players get it: tools/start_check.sh JAR [OTHER_MODS...]
# The Minecraft version comes from the jar's name. Passes if the server gets to "Done", has the mod loaded, logs no error
# about it and stops cleanly. Installs the Forge server on first use. Needs Java 8 (1.7.10) and 17 (1.19.2), and running
# it accepts the Minecraft EULA (https://aka.ms/MinecraftEULA).
set -eu

jar=$(realpath "$1")
name=$(basename "$jar" .jar)
modid=${name%%-*}
case $name in
    *-1.7.10) mc=1.7.10 forge=1.7.10-10.13.4.1614-1.7.10 java=${JAVA8:-$(ls -d /usr/lib/jvm/java-8-*/bin/java /usr/lib/jvm/java-1.8*/bin/java 2> /dev/null | head -1)} ;;
    *-1.19.2) mc=1.19.2 forge=1.19.2-43.3.0 java=${JAVA17:-$(ls -d /usr/lib/jvm/java-17-*/bin/java 2> /dev/null | head -1)} ;;
    *) echo "No Minecraft version in the name: $name"; exit 2 ;;
esac

server=${FORGE_SERVERS:-$HOME/.cache/forge-servers}/$mc
if [ ! -d "$server/libraries" ]; then
    mkdir -p "$server"
    curl -sSfLo "$server/installer.jar" "https://maven.minecraftforge.net/net/minecraftforge/forge/$forge/forge-$forge-installer.jar"
    (cd "$server" && "$java" -jar installer.jar --installServer > install.log 2>&1) || { echo "Forge $mc didn't install, see $server/install.log"; rm -rf "$server/libraries"; exit 2; }
fi

run=$(mktemp -d)
mkdir "$run/mods"
cp "$@" "$run/mods/"
cd "$run"
ln -s "$server/libraries" libraries
echo 'eula=true' > eula.txt
printf 'server-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nsnooper-enabled=false\n' > server.properties
if [ $mc = 1.7.10 ]; then
    cp "$server"/*universal.jar "$server/minecraft_server.$mc.jar" .
    start=(-jar forge-*-universal.jar)
else
    start=("@libraries/net/minecraftforge/forge/$forge/unix_args.txt")
fi

trap '' PIPE # the server may be gone before it gets its "stop"
mkfifo console
timeout 300 "$java" -Xmx3G "${start[@]}" nogui < console > server.log 2>&1 &
server_pid=$!
exec 3> console
until grep -qE 'Done \(|[Cc]rash report|Failed to start' server.log || ! kill -0 $server_pid 2> /dev/null; do sleep 1; done
sleep 2
{ echo stop >&3; } 2> /dev/null || true
exec 3>&-
wait $server_pid && exit=0 || exit=$?

errors=$(grep -iE 'net\.guerkhd|minecraftrequiem|gastrolithicguerk' server.log | grep -E 'ERROR|FATAL|Exception|^\s+at ' || true)
result=PASS
grep -q 'Done (' server.log || { result=FAIL; errors="The server didn't start. $errors"; }
grep -q "$modid" server.log || { result=FAIL; errors="$modid wasn't loaded. $errors"; }
[ $exit = 0 ] && [ -z "$errors" ] || result=FAIL
echo "$result $name with $(($# - 1)) other jars, $(grep -oE 'Done \([^)]*\)' server.log | head -1), exit $exit"
if [ $result = PASS ]; then rm -rf "$run"; else echo "$errors" | head -20; echo "See $run/server.log"; exit 1; fi
