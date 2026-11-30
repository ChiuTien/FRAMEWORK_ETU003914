rm -rf bin/
mkdir bin/

javac -parameters -cp "lib/*" -d bin/classes $(find . -name "*.java")

if [ $? -ne 0 ]; then
    echo "On a un probleme"
    exit 1
fi

jar cf FRAMEWORK_CHIU.jar -C bin/classes .

mv FRAMEWORK_CHIU.jar /home/chiu/Documents/ITU/L3/S5/Mr_Naina/SPRINT/Perso/TestFramework_ETU003914/webapp/WEB-INF/lib/

cd /home/chiu/Documents/ITU/L3/S5/Mr_Naina/SPRINT/Perso/TestFramework_ETU003914/

./deploy.sh