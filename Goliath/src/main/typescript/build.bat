cd goliath

CALL .\node_modules\.bin\ng build --aot=true
cd ../goliath-login
CALL .\node_modules\.bin\ng build --aot=true
cd ..

xcopy .\goliath\dist\goliath ..\web /s /y
xcopy ..\web\index.html ..\web\WEB-INF\main.html /y
del ..\web\index.html

xcopy .\goliath-login\dist\goliath-login ..\web\login /s /y
xcopy ..\web\login\index.html ..\web\WEB-INF\login.html /y
del ..\web\login\index.html