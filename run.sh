rm -rf bin/
mkdir bin/

javac -parameters -cp "lib/*" -d bin/classes $(find . -name "*.java")

if [ $? -ne 0 ]; then
    echo "On a un probleme"
    exit 1
fi

jar cf FRAMEWORK_CHIU.jar -C bin/classes .