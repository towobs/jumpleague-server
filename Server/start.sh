python3 does_screen_session_exist.py Minecraft
status=$?
if [ $status = 1 ]
then
    echo Start Server
    screen -dmS Minecraft java -Xms5G -Xmx5G -jar spigot.jar
fi