@echo off
set JAVA_HOME=C:\Users\nikit\.jdks\openjdk-26.0.2.1
set CLASSES=target\classes
set JAVAFX_LIB=C:\Users\nikit\.m2\repository\org\openjfx

"%JAVA_HOME%\bin\java.exe" ^
  --module-path "%JAVAFX_LIB%\javafx-controls\17.0.2\javafx-controls-17.0.2-win.jar";"%JAVAFX_LIB%\javafx-graphics\17.0.2\javafx-graphics-17.0.2-win.jar";"%JAVAFX_LIB%\javafx-base\17.0.2\javafx-base-17.0.2-win.jar";"%JAVAFX_LIB%\javafx-fxml\17.0.2\javafx-fxml-17.0.2-win.jar" ^
  --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base ^
  --enable-native-access=javafx.graphics ^
  -cp "%CLASSES%" ^
  sample.Main
