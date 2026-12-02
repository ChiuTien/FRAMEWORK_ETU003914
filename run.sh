rm -rf bin/
mkdir bin/

javac -parameters -cp "lib/*" -d bin/classes $(find . -name "*.java")

if [ $? -ne 0 ]; then
    echo "On a un probleme"
    exit 1
fi

jar cf FRAMEWORK_CHIU.jar -C bin/classes .

cp FRAMEWORK_CHIU.jar /home/chiu/Documents/ITU/L3/S5/Mr_Naina/SPRINT/Perso/TestFramework_ETU003914/webapp/WEB-INF/lib/

echo "Copie reussi"

mv FRAMEWORK_CHIU.jar /home/chiu/Documents/ITU/L3/S5/Mr_Naina/SPRINT/Perso/TestFramework_ETU003914/lib/

echo "Deplacement reussi"

cp lib/* /home/chiu/Documents/ITU/L3/S5/Mr_Naina/SPRINT/Perso/TestFramework_ETU003914/lib/
cp lib/* /home/chiu/Documents/ITU/L3/S5/Mr_Naina/SPRINT/Perso/TestFramework_ETU003914/webapp/WEB-INF/lib/

cd /home/chiu/Documents/ITU/L3/S5/Mr_Naina/SPRINT/Perso/TestFramework_ETU003914/

./deploy.sh 